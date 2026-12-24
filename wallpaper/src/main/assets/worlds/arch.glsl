// ARCH: a broken gate in black water, and tall things standing in the mist on the other side.
#define WATER 0.
#define WATERK .95
#define MIST 8
const vec3 S=vec3(1.5,1.,-74.);
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=sin(gTime*.014)*.09; ro=vec3(sin(a)*31.,1.7,cos(a)*31.); ta=vec3(0.,2.5,0.); foc=1.5; up=vec3(0,1,0);
  gL=normalize(vec3(.12,.22,-1.)); gKey=.35; gAmb=.32; gFogA=.012; gFogB=.12; gFogY=0.; gFar=120.; gShMax=16.; gMist=105.; gMl=vec3(0.,.9,-1.6); gMs=16.; }
float map(vec3 p){
  float r=length(p.xy),an=atan(p.y,p.x); float d=box2(vec2(r-7.0,p.z),vec2(.95,1.5))-.04;
  d=max(d,-box2(vec2(r-7.0,abs(p.z)-1.5),vec2(.34,.16)));
  // the piece that fell out, and the ragged ends it left
  float g=(abs(an-.86)-.17-.035*sin(r*5.+p.z*2.)-.02*sin(r*13.-p.z*5.))*r; d=max(d,-g*.8);
  vec3 q=p-vec3(8.6,-.1,3.6); q.xy=rot(.5)*q.xy; q.xz=rot(.7)*q.xz; d=min(d,box(q,vec3(.95,1.1,1.4))-.04);
  // beyond: they are the height of a building, and they are not evenly spaced
  if(p.z<-20.){ float b=box(p-vec3(-8.6,4.,-52.),vec3(.75,6.3,.6)); b=min(b,box(p-vec3(-3.9,5.,-58.),vec3(.85,8.6,.6)));
    b=min(b,box(p-vec3(2.7,4.,-46.),vec3(.7,7.6,.6))); b=min(b,box(p-vec3(10.6,5.,-60.),vec3(.9,9.3,.6))); d=min(d,b-.1); }
  else d=min(d,p.z+22.);
  return d; }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.20,uGround*.7+uSmog*.018,1.-exp(-h*4.2))*uHaze*2.;
  float s=dot(rd,normalize(S-gRo)); return c+mix(uSmog,uLight,.4)*uGlow*(pow(max(s,0.),26.)*.10+pow(max(s,0.),160.)*.10); }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.55+.55*tri(p,n,.09)+.35*(tris(p,n,.12)-.5); float an=atan(p.y,p.x); float r=length(p.xy);
  float sm=max(seam(an*7.,.916,.02,t),seam(r,.95,.012,t)*step(.5,abs(n.z)));
  a*=(1.-.5*smoothstep(1.1,.0,p.y))*(1.-.35*sm);
  // the light beyond catches the inner faces
  vec3 q=normalize(S+vec3(0.,5.,30.)-p); return vec4(a,uStone*a*mix(uSmog,uLight,.4)*uGlow*max(dot(n,q),0.)*.30*step(-20.,p.z)); }
float mden(vec3 p){ return .004+.10*sheet(p,.017,2.9)+bankw(.05*exp(-max(p.y-3.,0.)*.08)*smoothstep(6.,-16.,p.z),p+31.,.012,.45,.58); }
vec3 mlit(vec3 p,vec3 rd){
  float g=near(p,S+vec3(0.,4.,24.),17.), f=pow(max(dot(rd,normalize(S+vec3(0.,4.,0.)-gRo)),0.),18.);
  return uSmog*(.035+.30*g)+mix(uSmog,uLight,.42)*uGlow*g*(f*3.4+.12); }
vec3 air(vec3 ro,vec3 rd,float t){
  // someone is rowing toward it
  vec3 lp=vec3(1.1+sin(gTime*.013)*1.2,.2,5.4); return mix(uSmog,uLight,.85)*uGlow*lamp(ro,rd,t+1.,lp,1.6); }
