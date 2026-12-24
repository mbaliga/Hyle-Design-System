// SPIRAL: walls wound around a pit, and a light down in the pit.
#define MIST 8
const float SP=1.9;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=gTime*.009; ro=vec3(sin(a)*14.5,11.6,cos(a)*14.5); ta=vec3(-sin(a)*.6,.6,-cos(a)*.6); foc=1.22; up=vec3(0,1,0);
  gL=normalize(vec3(-.7,.45,-.35)); gKey=.05; gAmb=.20; gFogA=.012; gFogB=.35; gFogY=0.; gFar=70.; gShMax=6.; gShK=9.; gEao=.6; gMist=40.; gMl=vec3(0.,.4,0.); gMs=3.5; }
float ringd(vec2 q,out float k){ float r=length(q),a=atan(q.y,q.x); float t=r/SP-a/TAU; k=floor(t+.5); return (t-k)*SP; }
float top_(float r){ return .30+1.55*exp(-pow(max(r-2.6,0.)*.105,2.)); }
float map(vec3 p){
  float k; float x=ringd(p.xz,k); float r=length(p.xz);
  float h=top_(r)*smoothstep(9.6*SP,8.2*SP,r)*smoothstep(2.2,3.6,r)-.1;
  h-=.30*step(.72,h11(k*3.1+floor(atan(p.z,p.x)*3.)))*h;              // courses have come down here and there
  float w=max(box2(vec2(x,p.y-h*.5+.3),vec2(.27,h*.5+.3))-.03,2.75-r);
  float f=max(p.y+.02,2.35-r);
  return min(w*.62,f*.9); }
vec3 sky(vec3 rd){ float h=max(rd.y,0.); return mix(uSmog*.10,uGround*.7,1.-exp(-h*5.))*uHaze*2.; }
vec4 surf(vec3 p,vec3 n,float t){
  float r=length(p.xz); float a=.55+.5*tri(p,n,.15)+.4*(tris(p,n,.2)-.5);
  a*=1.-.3*seam(p.y,.42,.012,t)*step(abs(n.y),.5);
  vec3 toC=normalize(vec3(-p.x,.6-p.y,-p.z)); float fc=max(dot(n,toC),0.);
  vec3 lc=mix(uSmog,uLight,smoothstep(9.,1.,r)*.8); float dep=smoothstep(-9.,0.,p.y);
  // the light gets out over the walls: tops and inner faces, less with every turn
  vec3 e=uStone*a*lc*uGlow*(fc*exp(-max(r-2.3,0.)*.26)*1.25+exp(-max(r-2.3,0.)*.30)*.16);
  if(p.y<-.05) e=uStone*a*mix(uSmog,uLight,.7)*uGlow*mix(2.4,.9,smoothstep(-6.,0.,p.y))*(1.-.4*seam(p.y,.9,.02,t));  // the shaft itself
  return vec4(a,e); }
float mden(vec3 p){ float r=length(p.xz); return .004+(r>2.?.55*smoothstep(2.,7.,r)*sheet(p,.034,1.25):0.)+bankw(.11*exp(-pow(r/(2.2+.20*max(p.y,0.)),2.))*exp(-max(p.y,0.)*.11),p*vec3(1.,.6,1.),.05,.22,.62); }
vec3 mlit(vec3 p,vec3 rd){ float r=length(p.xz); float up_=exp(-pow(r/(2.3+.22*max(p.y,0.)),2.))*exp(-max(p.y,0.)*.17);
  float g=near(p,vec3(0.,1.,0.),4.2); return uSmog*(.055+.50*g)+mix(uSmog,uLight,.5)*uGlow*(up_*.95+g*g*.42); }
vec3 air(vec3 ro,vec3 rd,float t){ // someone on the path, still a long way out
  float a=2.55+gTime*.004; float r=(4.5+a/TAU)*SP; vec3 l=vec3(cos(a)*r,1.05,sin(a)*r);
  return mix(uSmog,uLight,.9)*uGlow*lamp(ro,rd,t,l,.8); }
