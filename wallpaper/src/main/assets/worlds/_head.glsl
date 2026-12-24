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
