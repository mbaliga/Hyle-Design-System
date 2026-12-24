// PILLARS: a drowned hall. Columns, vaults, black water, and a lamp a long way off.
#define WATER 0.
#define WATERK .82
const float C=4.4;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.014); ro=vec3(d*.45,1.35,13.); ta=vec3(-d*.2,2.35,-10.); foc=1.12; up=vec3(0,1,0);
  gL=normalize(vec3(0.,.3,-1.)); gKey=0.; gAmb=.12; gFogA=.020; gFogB=0.; gFar=70.; gEao=.85; }
float map(vec3 p){
  vec2 c=mod(p.xz+vec2(C*.5,0.),C)-C*.5;        // vault centres sit on the cell centres, columns on the corners
  vec2 k=C*.5-abs(c);
  float col=length(k)-.44+.03*smoothstep(0.,4.,p.y);
  float fl=clamp((p.y-3.9)*1.1,0.,1.); 
  float cap=box(vec3(k.x,p.y-4.35,k.y),vec3(.50+.16*fl,.42,.50+.16*fl))-.03;
  float base=box(vec3(k.x,p.y-.05,k.y),vec3(.60,.30,.60))-.04;
  // groined vault: open space is two crossed barrels
  float R=C*.5-.34; float y=max(p.y-4.75,0.);
  float bx=R-length(vec2(c.x,y)),bz=R-length(vec2(c.y,y));
  float v=max(bx,bz); if(p.y<4.75) v=length(vec2(4.75-p.y,max(-v,0.)))*step(0.,-v)+ (v>0.?length(vec2(4.75-p.y,v)):0.);
  return min(min(min(col,cap),base)*.93,max(v,p.y<4.75?0.:-1.)*.9); }
const vec3 LP=vec3(0.,2.6,-31.);
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.4)*uGlow*.5; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.5+.55*tri(p,n,.16)+.35*(tris(p,n,.18)-.5);
  a*=1.-.3*max(seam(p.y,.72,.016,t)*step(abs(n.y),.6),0.);
  a*=mix(.45,1.,smoothstep(.05,.9,p.y+.35*texture(uNoise,p.xz*.2).r));
  vec3 q=LP-p; float d2=dot(q,q); vec3 l=q/sqrt(d2);
  // the aisle is open, so light travels down it and spills sideways between columns
  float ais=exp(-pow(max(abs(p.x)-1.4,0.)*.22,2.));
  float k=max(dot(n,l),0.)*.9+max(dot(n,normalize(vec3(-sign(p.x)*1.,.1,-.55))),0.)*.55;
  vec3 e=uStone*a*mix(uSmog,uLight,.55)*uGlow*k*ais*520./(d2+150.);
  // lamps under every third vault along the aisle
  float z=mod(p.z+6.,C*3.)-C*1.5; vec3 lq=vec3(0.-p.x,4.9-p.y,-z); float ld=dot(lq,lq);
  e+=uStone*a*uLight*uGlow*max(dot(n,normalize(lq)),0.)*2.6/(ld*.55+.6);
  return vec4(a,e); }
vec3 air(vec3 ro,vec3 rd,float t){
  vec3 q=LP-ro; float s=max(dot(q,rd),0.); float m=dot(q,q)-s*s; float v=min(t/30.,1.);
  vec3 c=mix(uSmog,uLight,.4)*uGlow*uHaze*(exp(-m*.045)*1.1+exp(-m*.006)*.16)*v*v;
  for(int i=0;i<3;i++){ vec3 l=vec3(0.,4.95,7.2-float(i)*C*3.-6.)-ro; float ss=dot(l,rd); if(ss>0.&&ss<t+.4){ float d2=dot(l,l)-ss*ss; c+=uLight*uGlow*(exp(-d2*240.)*2.2+exp(-d2*5.)*.10); } }
  return c; }
