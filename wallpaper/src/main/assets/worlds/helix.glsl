// HELIX: leaning over the rail of a ramp that winds down a shaft to a pool of light.
const float PI_=3.62; // rise per turn
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  ro=vec3(.9,2.,1.5); ta=vec3(-.55,-22.,-1.1); foc=1.02; up=vec3(0,0,-1);
  gL=normalize(vec3(.25,1.,.2)); gKey=0.; gAmb=.22; gFogA=0.; gFar=70.; gEao=.7; }
float map(vec3 p){
  p.xz=rot(gTime*.011)*p.xz;
  float r=length(p.xz),a=atan(p.z,p.x);
  float y=p.y-PI_*a/TAU; y-=PI_*floor((y-.43)/PI_+.5);   // wrap midway between a rail and the slab above it
  float slab=box2(vec2(r-6.4,y),vec2(2.35,.16))-.03;
  float rail=box2(vec2(r-4.12,y-.42),vec2(.10,.60))-.03;
  float d=min(slab,rail); 
  return min(d*.93,8.2-r); }
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.6)*uGlow*2.; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.6+.55*tri(p,n,.13);
  float dep=max(2.-p.y,0.);
  vec3 q=p; q.xz=rot(gTime*.011)*q.xz; float an=atan(q.z,q.x);
  float r=length(p.xz);
  // light climbs the shaft from the pool, wrapping the inner faces
  float up_=exp(-(46.-dep)*.055);
  float inward=max(dot(n,normalize(vec3(-p.x,-3.2,-p.z))),0.);
  vec3 lc=mix(uLight,uSmog,.25);
  vec3 e=uStone*a*lc*uGlow*up_*(inward*3.4+.35);
  // a warm line under each rail lights the ramp below
  float y=q.y-PI_*an/TAU; y-=PI_*floor(y/PI_+.5);
  float lamp=exp(-abs(r-4.35)*2.6)*step(y,1.2);
  e+=uStone*a*mix(uSmog,uLight,.55)*uGlow*uHaze*max(n.y,0.)*exp(-(r-4.2)*.75)*.75;
  // galleries glow from inside, so the gaps between turns read as lines of light
  e+=uStone*a*mix(uSmog,uLight,.6)*uGlow*uHaze*smoothstep(7.6,8.1,r)*1.2;
  float sm=seam(an*r,1.55,.012,t)*step(.5,abs(n.y)<.5?1.:0.);
  return vec4(a*(1.-.35*sm),e*(1.-.3*sm)); }
vec3 air(vec3 ro,vec3 rd,float t){
  float dep=t*max(-rd.y,0.); float k=1.-exp(-dep*.018*uHaze*2.);
  vec3 far=mix(uSmog,uLight,.5)*uGlow*uHaze;
  float core=pow(max(-rd.y,0.),40.);
  return far*k*k*1.5+uLight*uGlow*core*k*k*1.6; }
