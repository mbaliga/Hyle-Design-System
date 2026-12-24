// TOWERS: a curfew city. Slabs with their feet and tops gone, and something parked across the sky.
#define MIST 8
const float C=9.;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.034); ro=vec3(d*.7,1.9+.2*cos(gTime*.023),14.); ta=vec3(.25-d*.35,11.6,-18.); foc=1.2; up=vec3(0,1,0);
  gL=normalize(vec3(-.10,.16,-1.)); gKey=.22; gAmb=.30; gFogA=.020; gFogB=.03; gFogY=0.; gFar=110.; gShMax=30.; gShK=14.; gMist=85.; gMl=vec3(0.,.45,-1.); gMs=6.; }
vec4 cell(vec2 id){ float a=h21(id+3.1),b=h21(id+17.7),c=h21(id+41.3); return vec4(mix(13.,33.,a),mix(1.7,3.1,b),mix(1.6,2.8,c),(h21(id+8.8)-.5)*1.4); }
float hulk(vec3 p){ p-=vec3(2.,25.,-24.); p.xy=rot(.05)*p.xy; float d=box(p,vec3(30.,1.5,6.2)); d=min(d,box(p-vec3(-1.,-2.1,0.),vec3(3.2,1.,3.6)));
  return max(d,-box(vec3(abs(fract(p.x/3.)-.5)*3.,p.y+1.6,p.z),vec3(.5,.5,5.4))); }
float map(vec3 p){
  float hu=hulk(p); if(p.y>34.) return min(p.y-31.,max(hu,.5));
  vec2 q=p.xz; q.x=abs(q.x)-C*.62; float sx=sign(p.x);
  float ix=max(floor(q.x/C+.5),0.); float iz=floor(q.y/C+.5);
  float d=1e9;
  vec2 id=vec2(ix*sx+sx*.5,iz); vec4 c=cell(id);
  vec3 l=vec3(q.x-ix*C-c.w,p.y,q.y-iz*C);
  d=box(l-vec3(0.,c.x*.5-3.,0.),vec3(c.y,c.x*.5+3.,c.z));
  d=max(d,-box(l-vec3(0.,c.x*.5+2.,c.z),vec3(.16,c.x*.5,.55)));
  vec2 e=C*.5-abs(vec2(q.x-ix*C,q.y-iz*C)); float edge=min(e.x+1.2,e.y+1.4); 
  if(p.y>c.x+2.) d=min(d,max(edge,.4)); else d=min(d,max(edge,.35));
  return min(min(d,p.y+.4),hu*.95); }
vec3 sky(vec3 rd){ float h=max(rd.y,0.); return mix(uSmog*.24,uSmog*.03+uGround,1.-exp(-h*2.8))*uHaze*2.; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.6+.4*tri(p,n,.045)+.5*(tris(p,n,.05)-.5);
  if(p.y<-.3) return vec4(a*.5,vec3(0.));
  if(hulk(p)<.03){ // a few running lights underneath, so it is not a cloud
    vec3 q=p-vec3(2.,25.,-24.); float x=(fract(q.x/3.+.5)-.5)*3.; float on=step(.62,h11(floor(q.x/3.+.5)+7.))*step(n.y,-.5);
    return vec4(a*.5,uLight*uGlow*on*exp(-(x*x+(abs(q.z)-3.)*(abs(q.z)-3.))*60.)*4.); }
  float al=abs(n.x)>.5?p.z:p.x;
  float sm=max(seam(p.y,1.5,.02,t),seam(al,1.1,.014,t)*.7);
  vec3 e=vec3(0.);
  if(abs(n.y)<.5){ // a very few rooms still lit
    float side=p.x<0.?53.:7.; vec2 g=vec2(al/.26,p.y/.30); vec2 id=floor(g); vec2 f=abs(fract(g)-.5);
    float fl=step(.86,h21(vec2(floor(p.y/1.5),side+floor(al/2.1))));
    float on=step(.90,h21(id+side))*fl*step(1.,p.y);
    e=uLight*on*step(f.x,.28)*step(f.y,.28)*1.5; }
  return vec4(a*(1.-.3*sm),e); }
float mden(vec3 p){ return .004+.30*sheet(p,.026,.7+max(9.-p.z,0.)*.11)+bankw(.060*smoothstep(8.,-10.,p.z),p+17.,.013,.46,.60); }
vec3 mlit(vec3 p,vec3 rd){
  float g=near(p,vec3(-.5,4.,-50.),15.), h=near(p,vec3(0.,1.,-30.),9.);
  return uSmog*(.045+.42*g+.16*h)+mix(uSmog,uLight,.5)*uGlow*g*g*4.2; }
vec3 air(vec3 ro,vec3 rd,float t){
  // a convoy, coming this way
  float c=0.; for(int i=0;i<5;i++){ float z=-9.-float(i)*5.5+2.5*sin(gTime*.02), x=.9-.05*float(i);
    c+=lamp(ro,rd,t,vec3(x-.17,.15,z),1.1)+lamp(ro,rd,t,vec3(x+.17,.15,z),1.1); }
  return mix(uSmog,uLight,.9)*uGlow*c*.8; }
