// RIDGE: knife-edged dunes at night, a moon, and one lantern crossing.
float cr(float x){ float s=abs(sin(x)); return 1.-sqrt(s*s+.0009); }
float dn(vec2 p){
  float w=sin(p.y*.09+.7)*1.1+sin(p.y*.21)*.25;
  float a=cr(p.x*.10+w*.55+p.y*.055+.9); a=a*a*(1.6-.6*a);
  float b=cr(p.x*.16-p.y*.10+sin(p.x*.05)*1.3+2.1); 
  return a*4.6+b*b*1.7+p.y*-.085; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.026); ro=vec3(-2.+d*.7,6.2,17.); ta=vec3(.4+d*.2,6.9,-14.); foc=1.35; up=vec3(0,1,0);
  gL=normalize(vec3(.62,.40,-.52)); gKey=.85; gAmb=.45; gFogA=.012; gFogB=.12; gFogY=1.; gFar=100.; gShMax=16.; gShK=20.; }
float map(vec3 p){ return (p.y-dn(p.xz))*.62; }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.46,uGround*.8+uSmog*.03,1.-exp(-h*5.))*uHaze*2.;
  vec3 sd=normalize(vec3(.17,.46,-1.)); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.6)*uGlow*(pow(max(s,0.),50.)*.07+pow(max(s,0.),900.)*.35);
  float m=smoothstep(.99925,.99938,s); vec3 u=normalize(cross(sd,vec3(0,1,0))); vec3 v=cross(u,sd); vec2 mq=vec2(dot(rd,u),dot(rd,v));
  c=mix(c,uLight*uGlow*(.7+1.1*texture(uNoise,mq*8.+.2).r),m);
  vec2 st=vec2(atan(rd.x,-rd.z),rd.y)*70.; vec2 id=floor(st),f=fract(st)-.5; float hs=h21(id+5.); vec2 o=(vec2(h11(hs*91.),h11(hs*57.))-.5)*.7;
  c+=vec3(.75)*step(.92,hs)*exp(-dot(f-o,f-o)*300.)*(.15+.85*h11(hs*33.))*smoothstep(.12,.45,rd.y)*(1.-m); return c; }
vec3 lantern(){ float s=gTime*.02; vec2 p=vec2(-1.2+sin(s)*2.2,3.2+cos(s*.7)*1.2); return vec3(p.x,dn(p)+.32,p.y); }
vec4 surf(vec3 p,vec3 n,float t){
  float r=sin(dot(p.xz,vec2(5.2,2.3))+9.*texture(uNoise,p.xz*.035).r)*exp(-t*.05);
  float a=.62+.10*r+.3*texture(uNoise,p.xz*.06).r;
  vec3 q=lantern()-p; float d2=dot(q,q);
  return vec4(a,uStone*a*uLight*uGlow*max(dot(n,normalize(q)),0.)*.9/(d2*1.4+.10)); }
vec3 air(vec3 ro,vec3 rd,float t){ vec3 q=lantern()-ro; float s=dot(q,rd); if(s<0.||s>t+.3) return vec3(0.);
  float d2=dot(q,q)-s*s; return uLight*uGlow*(exp(-d2*500.)*4.+exp(-d2*14.)*.14); }
