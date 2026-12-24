// HELIX: leaning over the rail of a shaft. A cell hangs in the middle of it, and something is lit far below.
#define MIST 8
const float PI_=3.62; // rise per turn
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  ro=vec3(1.2,2.,2.2); ta=vec3(-.75,-22.,-1.3); foc=1.0; up=vec3(0,0,-1);
  gL=normalize(vec3(.25,1.,.2)); gKey=0.; gAmb=.10; gFogA=0.; gFar=70.; gEao=.7; gMist=48.; gMl=vec3(0.,-1.6,0.); gMs=9.; }
const float CY=-14.5;
vec3 cell_(vec3 p){ float s=.02*sin(gTime*.09); p-=vec3(s*8.-.1,CY,s*5.); p.xz=rot(gTime*.02+.6)*p.xz; return p; }
float map(vec3 p){
  // a cage hung on a cable: a grating above, a grating below, and whoever is inside
  vec3 q=cell_(p); float cb=box(q,vec3(1.25,1.6,1.25))+.12;
  if(cb<.5){ vec2 g=(.5-abs(fract(q.xz/.44)-.5))*.44; float gr=.055-min(g.x,g.y);
    cb=max(box(vec3(q.x,abs(q.y)-1.5,q.z),vec3(1.22,.05,1.22)),-gr);
    cb=min(cb,box(vec3(abs(q.x)-1.16,q.y,abs(q.z)-1.16),vec3(.085,1.5,.085)));
    cb=min(cb,(length(vec3(q.x-.25,max(abs(q.y+.75)-.55,0.),(q.z-.1)*1.5))-.24)*.66); }
  cb=min(cb,max(length(q.xz)-.022,1.5-q.y));
  p.xz=rot(gTime*.011)*p.xz;
  float r=length(p.xz),a=atan(p.z,p.x);
  float y=p.y-PI_*a/TAU; y-=PI_*floor((y-.43)/PI_+.5);   // wrap midway between a rail and the slab above it
  float slab=box2(vec2(r-6.4,y),vec2(2.35,.16))-.03;
  float rail=box2(vec2(r-4.12,y-.42),vec2(.10,.60))-.03;
  float d=min(slab,rail); 
  return min(min(d*.93,8.2-r),cb); }
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.6)*uGlow*1.6; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.6+.55*tri(p,n,.13);
  if(length(p.xz)<2.6) return vec4(a*.5,uStone*a*mix(uSmog,uLight,.5)*uGlow*max(-n.y,0.)*.25);
  float dep=max(2.-p.y,0.);
  vec3 q=p; q.xz=rot(gTime*.011)*q.xz; float an=atan(q.z,q.x);
  float r=length(p.xz);
  float up_=exp(-(46.-dep)*.075);
  float inward=max(dot(n,normalize(vec3(-p.x,-3.2,-p.z))),0.);
  vec3 lc=mix(uLight,uSmog,.35);
  vec3 e=uStone*a*lc*uGlow*up_*(inward*3.4+.35);
  // most of the galleries are dark now; a few still burn
  float y=q.y-PI_*an/TAU; float lv=floor((y-.43)/PI_+.5);
  float on=step(.80,h21(vec2(lv,floor(an*1.6)))); float w=smoothstep(.5,.2,abs(fract(an*1.6)-.5));
  e+=uStone*a*mix(uSmog,uLight,.6)*uGlow*uHaze*smoothstep(6.4,8.1,r)*2.0*on*w;
  float sm=seam(an*r,1.55,.012,t)*step(abs(n.y),.5);
  return vec4(a*(1.-.35*sm),e*(1.-.3*sm)); }
float mden(vec3 p){ float d=max(-p.y,0.); vec3 q=vec3(p.x,p.y*.35+gTime*.05,p.z); float b=bank(q,.050,.43,.60); return .002+(.006+.13*b)*smoothstep(2.,20.,d); }
vec3 mlit(vec3 p,vec3 rd){ float d=clamp((-p.y-4.)/40.,0.,1.); float r=length(p.xz); return uSmog*(.10+.85*d)+mix(uSmog,uLight,.5)*uGlow*d*d*(.35+1.5*exp(-r*r*.05)); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
