// APERTURE: frame behind frame, each turned a little further, toward a cold opening.
const float SP=2.3;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  ro=vec3(.18*sin(gTime*.02),-.1+.12*sin(gTime*.027),1.15); ta=vec3(0.,.35,-30.); foc=.92; up=vec3(0,1,0);
  gL=vec3(0,0,1); gKey=0.; gAmb=.30; gFogA=0.; gFar=60.; gEao=.8; }
float turn(float k){ return k*.040+sin(gTime*.018)*.02*k; }
float hole(vec2 p,float k){ p=rot(turn(k))*p; return box2(p,vec2(1.5,2.9)-.5)-.5; }
float map(vec3 p){
  float k=clamp(floor(-p.z/SP+.5),0.,16.); float d=1e9;
  for(int i=-1;i<=1;i++){ float j=clamp(k+float(i),0.,16.); float z=p.z+j*SP; float h=hole(p.xy,j);
    d=min(d,length(max(vec2(-h,abs(z)-.42),0.))+min(max(-h,abs(z)-.42),0.)-.03); }
  return d; }
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.7)*uGlow*1.6; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.55+.5*tri(p,n,.17)+.3*(tris(p,n,.2)-.5); float k=clamp(floor(-p.z/SP+.5),0.,16.);
  // light comes only from the far end, so every frame is lit by the ones behind it
  float far=exp(-(37.-(-p.z))*.062); 
  float rev=1.-abs(n.z); float back=max(-n.z,0.);
  float spill=exp(hole(p.xy,k)*1.1)*exp(-(37.+p.z)*.045);
  vec3 lc=mix(uSmog,uLight,.35+.5*far);
  vec3 e=uStone*a*lc*uGlow*(rev*(.16+2.4*far)+back*far+max(n.z,0.)*spill*.75);
  return vec4(a,e); }
vec3 air(vec3 ro,vec3 rd,float t){
  float z=min(t,60.); float k=1.-exp(-max(z-3.,0.)*.045*uHaze*2.); vec3 c=mix(uSmog,uLight,.35)*uGlow*uHaze*k*k*.85;
  float s=max(-rd.z,0.); return c+uLight*uGlow*pow(s,60.)*k*k*.5; }
