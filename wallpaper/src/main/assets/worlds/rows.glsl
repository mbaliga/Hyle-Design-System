// ROWS: long walls laid side by side to the horizon, embers burning between them.
const float SP=2.7;
float hz(float k){ return 1.35+.5*sin(k*1.7)+.28*sin(k*.61+2.); }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.012); ro=vec3(d*.6,8.2,13.5); ta=vec3(-1.,-.6,-9.); foc=1.3; up=vec3(0,1,0);
  gL=normalize(vec3(-.35,.55,-.60)); gKey=.32; gAmb=.65; gFogA=.012; gFogB=.12; gFogY=0.; gFar=110.; gShMax=7.; gShK=10.; }
vec2 uvw(vec2 p){ return rot(.62)*p; }
float map(vec3 p){
  if(p.y>3.2) return p.y-2.4;
  vec2 q=uvw(p.xz); float k=floor(q.y/SP+.5); float z=q.y-k*SP; float h=hz(k)+.12*sin(q.x*.06+k);
  float w=box2(vec2(z,p.y-h*.5+1.),vec2(.66-.20*clamp(p.y/2.,0.,1.),h*.5+1.))-.03;
  float e=SP*.5-abs(z)+.35;
  return min(min(w*.9,max(e,.12)),p.y+.55); }
vec3 sky(vec3 rd){ float h=rd.y; vec3 c=mix(uSmog*.62,uGround*.8+uSmog*.02,1.-exp(-max(h,0.)*6.))*uHaze*2.;
  return c+mix(uSmog,uLight,.25)*uGlow*exp(-abs(h-.01)*26.)*.35; }
float ember(vec2 q,float k){ float n=texture(uNoise,vec2(q.x*.018+gTime*.0007,k*.171)).r; float n2=texture(uNoise,vec2(q.x*.11-gTime*.0011,k*.31)).r; return smoothstep(.34,.62,n)*(.6+.8*n2); }
vec4 surf(vec3 p,vec3 n,float t){
  vec2 q=uvw(p.xz); float a=.55+.5*tri(p,n,.13)+.3*(tris(p,n,.2)-.5);
  float kg=floor(q.y/SP); float g=ember(q,kg); float dep=exp(-max(p.y+.55,0.)*1.35);
  float inw=1.-smoothstep(.5,.95,n.y)*step(.2,p.y);
  vec3 lc=mix(uSmog,uLight,.22*dep);
  g*=mix(.45,1.,smoothstep(9.,22.,t));
  vec3 e=uStone*a*lc*uGlow*g*dep*inw*6.;
  if(p.y<-.4) e+=mix(uSmog,uLight,.3)*uGlow*g*1.1*smoothstep(13.,26.,t);
  a*=1.-.3*seam(q.x,2.2,.014,t);
  return vec4(a,e); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
