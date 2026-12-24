// SPIRAL: a walled path wound across a dark plain, light pooled at its centre.
const float SP=1.9;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=gTime*.009; ro=vec3(sin(a)*12.6,12.2,cos(a)*12.6); ta=vec3(-sin(a)*1.4,-1.2,-cos(a)*1.4); foc=1.33; up=vec3(0,1,0);
  gL=normalize(vec3(-.7,.45,-.35)); gKey=.28; gAmb=.55; gFogA=.010; gFogB=.35; gFogY=0.; gFar=70.; gShMax=6.; gShK=9.; gEao=.6; }
float ringd(vec2 q,out float k){ float r=length(q),a=atan(q.y,q.x); float t=r/SP-a/TAU; k=floor(t+.5); return (t-k)*SP; }
float top_(float r){ return .25+1.5*exp(-pow(max(r-1.,0.)*.115,2.)); }
float map(vec3 p){
  float k; float x=ringd(p.xz,k); float r=length(p.xz);
  float h=top_(r)*smoothstep(8.6*SP,7.6*SP,r)*smoothstep(1.15,3.4,r)-.1;
  float w=box2(vec2(x,p.y-h*.5+.3),vec2(.27,h*.5+.3))-.03;
  float f=p.y+.02;
  float nd=max(length(p.xz)-.07*(1.-smoothstep(3.,8.6,p.y)*.8),p.y-8.6);
  return min(min(w*.72,f),nd); }
vec3 sky(vec3 rd){ float h=max(rd.y,0.); return mix(uSmog*.3,uGround,1.-exp(-h*5.))*uHaze*2.; }
float pool(float r){ return exp(-r*.33)+1.8*exp(-r*r*.35); }
vec4 surf(vec3 p,vec3 n,float t){
  float r=length(p.xz); float a=.55+.5*tri(p,n,.15)+.4*(tris(p,n,.2)-.5);
  vec3 toC=normalize(vec3(-p.x,.9-p.y,-p.z));
  float fc=max(dot(n,toC),0.);
  // light runs along the path floor, dying with each turn
  float fl=n.y>.7&&p.y<.05?1.:0.;
  vec3 lc=mix(uSmog,uLight,smoothstep(7.,1.,r));
  float path=exp(-r*.17);
  vec3 e=uStone*a*lc*uGlow*(fc*pool(r)*1.6+fl*path*1.1+(1.-abs(n.y))*path*.55*smoothstep(1.4,0.,p.y));
  if(r<.12) e+=mix(uSmog,uLight,.8)*uGlow*1.5*smoothstep(9.,2.,p.y);
  return vec4(a*(fl>.5?.5:1.),e); }
vec3 air(vec3 ro,vec3 rd,float t){
  // needle of light, exact line glow
  float A=dot(rd.xz,rd.xz); float s=clamp(-dot(ro.xz,rd.xz)/A,0.,t); vec3 p=ro+rd*s; float d2=dot(p.xz,p.xz);
  float y=smoothstep(-.2,.6,p.y)*smoothstep(9.,1.,p.y);
  vec3 c=mix(uSmog,uLight,.5)*uGlow*y*(exp(-d2*70.)*.5+exp(-d2*3.)*.10);
  float s2=dot(-ro,rd); if(s2>0.){ float m=dot(ro,ro)-s2*s2; c+=mix(uSmog,uLight,.3)*uGlow*uHaze*(exp(-m*.18)*.34+exp(-m*.02)*.07); }
  return c; }
