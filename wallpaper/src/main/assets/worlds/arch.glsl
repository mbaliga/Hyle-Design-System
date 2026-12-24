// ARCH: a half ring standing in still water. The reflection closes the circle.
#define WATER 0.
#define WATERK .95
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=sin(gTime*.014)*.10; ro=vec3(sin(a)*31.,2.1,cos(a)*31.); ta=vec3(0.,1.6,0.); foc=1.5; up=vec3(0,1,0);
  gL=normalize(vec3(-.75,.42,.30)); gKey=.85; gAmb=.9; gFogA=.012; gFogB=.22; gFogY=0.; gFar=120.; gShMax=16.; }
float map(vec3 p){
  float r=length(p.xy); float d=box2(vec2(r-7.0,p.z),vec2(.95,1.5))-.04;
  d=max(d,-box2(vec2(r-7.0,abs(p.z)-1.5),vec2(.34,.16)));
  return d; }
vec3 sky(vec3 rd){
  float h=rd.y; vec3 c=mix(uSmog*.95,uSmog*.10+uGround,1.-exp(-max(h,0.)*3.4))*uHaze*2.;
  vec3 sd=normalize(vec3(.0,.075,-1.)); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.55)*uGlow*(pow(max(s,0.),30.)*.22+pow(max(s,0.),400.)*.35);
  c+=uLight*uGlow*smoothstep(.99895,.99915,s)*1.7;
  return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.55+.55*tri(p,n,.09)+.35*(tris(p,n,.12)-.5); float an=atan(p.y,p.x); float r=length(p.xy);
  float sm=max(seam(an*7.,.916,.02,t),seam(r,.95,.012,t)*step(.5,abs(n.z)));
  float wet=smoothstep(.55,.0,p.y); a*=1.-.45*wet;
  return vec4(a*(1.-.35*sm),vec3(0.)); }
vec3 air(vec3 ro,vec3 rd,float t){
  // one small boat with a lamp
  vec3 lp=vec3(1.7+sin(gTime*.013)*1.6,.22,3.4); vec3 q=lp-ro; float s=dot(q,rd); if(s<0.||s>t+1.) return vec3(0.);
  float d2=dot(q,q)-s*s; return uLight*uGlow*(exp(-d2*420.)*3.+exp(-d2*22.)*.16); }
