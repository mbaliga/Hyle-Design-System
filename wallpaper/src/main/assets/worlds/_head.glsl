#version 300 es
// Hyle Worlds: shared head. Each world is its own program: _head + <world> + _tail.
// Units: one unit is roughly four metres, so a person is about 0.45 tall.
precision highp float;
precision highp int;
precision highp sampler2D;
uniform vec2 uRes, uJit;      // render size; sub-pixel jitter in pixels
uniform float uT, uYaw, uPitch;   // world clock (eased, never jumps); look offsets
uniform float uHaze, uGlow;   // palette: air thickness, light strength
uniform vec3 uStone, uSmog, uLight, uGround;  // linear RGB
uniform sampler2D uNoise;     // tiling noise with mips: r fbm, g fine, b streak, a white
uniform int uSteps, uShade;   // march budget; 0 = no shadow/AO, 1 = full
uniform float uSeed;          // per-frame dither phase
out vec4 oCol;

const float PI = 3.14159265, TAU = 6.2831853;
vec3 gL = vec3(0.,1.,0.);     // key light direction
float gKey = 1., gAmb = 1.;   // key and ambient strength
float gFogA = .02, gFogB = .15, gFogY = 0.;  // height fog: density, falloff, base
float gFar = 120., gShMax = 14., gShK = 10.; // reach; shadow reach and hardness
float gEps = .0011;           // hit cone
float gEao = 0.;                // how far occlusion also dims light set in surf()
float gTime;
vec3 gRo;                      // the eye
float gMist = 60.;             // how far the mist is worth drawing
vec3 gMl = vec3(0.,1.4,0.); float gMs = 9.;   // toward the mist's light, and how much it shades itself

float h11(float p){ p=fract(p*.1031); p*=p+33.33; p*=p+p; return fract(p); }
float h21(vec2 p){ vec3 q=fract(vec3(p.xyx)*.1031); q+=dot(q,q.yzx+33.33); return fract((q.x+q.y)*q.z); }
mat2 rot(float a){ float c=cos(a),s=sin(a); return mat2(c,-s,s,c); }
float smin(float a,float b,float k){ float h=max(k-abs(a-b),0.)/k; return min(a,b)-h*h*k*.25; }
float smax(float a,float b,float k){ return -smin(-a,-b,k); }
float box(vec3 p,vec3 b){ vec3 d=abs(p)-b; return length(max(d,0.))+min(max(d.x,max(d.y,d.z)),0.); }
float box2(vec2 p,vec2 b){ vec2 d=abs(p)-b; return length(max(d,0.))+min(max(d.x,d.y),0.); }
float ndith(){ return fract(52.9829189*fract(dot(gl_FragCoord.xy+uSeed*vec2(5.588,3.17),vec2(.06711056,.00583715)))); }
vec3 mixc(vec3 a,vec3 b,float t){ return mix(a,b,clamp(t,0.,1.)); }

// Triplanar noise on a surface: cheap, mip-filtered, so it never sparkles.
float tri(vec3 p,vec3 n,float s){
  vec3 w=abs(n); w=w*w; w/=w.x+w.y+w.z; p*=s;
  return texture(uNoise,p.zy).r*w.x+texture(uNoise,p.xz).r*w.y+texture(uNoise,p.xy).r*w.z; }
float tris(vec3 p,vec3 n,float s){
  vec3 w=abs(n); w=w*w; w/=w.x+w.y+w.z; p*=s;
  return texture(uNoise,p.zy).b*w.x+texture(uNoise,p.xz).g*w.y+texture(uNoise,p.xy).b*w.z; }
// Board-marked seams at spacing s, faded with distance so they stay calm.
float seam(float x,float s,float w,float t){
  float f=abs(fract(x/s)-.5)*s; float aa=w+t*.0014; return 1.-(1.-smoothstep(aa*.4,aa,f))*w/aa; }

// ---- each world supplies these ----
float map(vec3 p);
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up);
vec3 sky(vec3 rd);
// albedo multiplier in rgb-less x, emission in yzw
vec4 surf(vec3 p,vec3 n,float t);
vec3 air(vec3 ro,vec3 rd,float t);   // light hanging in the haze, in front of depth t

// Billows for the mist: two sheets of noise sliding over each other, sheared with height so they lean.
float bank(vec3 p,float s,float lo,float hi){
  vec2 w=vec2(gTime*.0032,-gTime*.0021);
  float a=texture(uNoise,p.xz*s+p.y*s*vec2(.7,-.4)+w).r, b=texture(uNoise,p.zx*s*2.3-p.y*s*vec2(1.1,.9)-w*1.7).r;
  return smoothstep(lo,hi,a*.62+b*.38); }
// Mist that lies on something: a floor of it whose top rises and tears, up to H above the ground.
float sheet(vec3 p,float s,float H){
  if(p.y>H+.05) return 0.;
  float a=dot(texture(uNoise,p.xz*s+p.y*s*.6+gTime*vec2(.0030,.0017)).rg,vec2(.6,.4));
  float h=H*smoothstep(.41,.64,a); return smoothstep(h+.05,h*.25-.1,p.y)*smoothstep(.40,.50,a); }
// The same billows, only looked up where they would show.
float bankw(float w,vec3 p,float s,float lo,float hi){ return w<.0008?0.:w*bank(p,s,lo,hi); }
// Light falling off from a source, softened by the air.
float near(vec3 p,vec3 s,float r){ vec3 q=p-s; return r*r/(r*r+dot(q,q)); }
// A beam of light from o along d, seen from outside: exact, so it never shows grain.
float shaft(vec3 ro,vec3 rd,float t,vec3 o,vec3 d,float w0,float w1,float len){
  vec3 q=ro-o; float b=dot(rd,d),e=dot(q,d),f=dot(q,rd),k=max(1.-b*b,.004); float s=clamp((b*f-e)/-k,0.,len);
  float u=clamp(dot(o+d*s-ro,rd),0.,t); vec3 p=ro+rd*u; s=clamp(dot(p-o,d),0.,len); float w=w0+w1*s, m=length(p-o-d*s)/w;
  return exp(-m*m*1.6)*w0/w*smoothstep(len,len*.2,s); }
// A small lamp seen through the air: a hard point and a soft bloom. Hidden by anything nearer than it.
float lamp(vec3 ro,vec3 rd,float t,vec3 l,float k){
  vec3 q=l-ro; float s=dot(q,rd); if(s<0.||s>t+.25) return 0.;
  float d2=dot(q,q)-s*s, w=.0000022*s*s; return exp(-d2/(.0016*k+w))*2.6+exp(-d2/(.05*k+w*9.))*.12; }
