// TOWERS: an avenue of slabs so tall the haze hides their feet and their tops.
const float C=9.;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.034); ro=vec3(d*.7,2.4+.25*cos(gTime*.023),14.); ta=vec3(.25-d*.35,10.6,-18.); foc=1.25; up=vec3(0,1,0);
  gL=normalize(vec3(-.16,.30,-1.)); gKey=.7; gAmb=1.; gFogA=.040; gFogB=.055; gFogY=0.; gFar=110.; gShMax=30.; gShK=14.; }
vec4 cell(vec2 id){ float a=h21(id+3.1),b=h21(id+17.7),c=h21(id+41.3); return vec4(mix(9.,31.,a*a),mix(1.5,3.1,b),mix(1.6,2.8,c),(h21(id+8.8)-.5)*1.4); }
float map(vec3 p){
  if(p.y>34.) return p.y-31.;
  vec2 q=p.xz; q.x=abs(q.x)-C*.62; float sx=sign(p.x);
  float ix=max(floor(q.x/C+.5),0.); float iz=floor(q.y/C+.5);
  float d=1e9;
  vec2 id=vec2(ix*sx+sx*.5,iz); vec4 c=cell(id);
  vec3 l=vec3(q.x-ix*C-c.w,p.y,q.y-iz*C);
  d=box(l-vec3(0.,c.x*.5-3.,0.),vec3(c.y,c.x*.5+3.,c.z));
  // one deep slot down the face, and a set-back crown
  d=max(d,-box(l-vec3(0.,c.x*.5+2.,c.z),vec3(.16,c.x*.5,.55)));
  // never step past the next cell
  vec2 e=C*.5-abs(vec2(q.x-ix*C,q.y-iz*C)); float edge=min(e.x+1.2,e.y+1.4); 
  if(p.y>c.x+2.) d=min(d,max(edge,.4)); else d=min(d,max(edge,.35));
  return min(d,p.y+.4); }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*1.05,uSmog*.14+uGround,1.-exp(-h*2.6))*uHaze*2.;
  vec3 sd=normalize(vec3(-.055,.235,-1.)); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.6)*uGlow*(pow(max(s,0.),18.)*.28+pow(max(s,0.),220.)*.45);
  c+=uLight*uGlow*smoothstep(.99835,.9986,s)*1.9;
  return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.6+.4*tri(p,n,.045)+.5*(tris(p,n,.05)-.5);
  if(p.y<-.3) return vec4(a*.7,vec3(0.));
  float al=abs(n.x)>.5?p.z:p.x;
  float sm=max(seam(p.y,1.5,.02,t),seam(al,1.1,.014,t)*.7);
  vec3 e=vec3(0.);
  if(abs(n.y)<.5){ // a very few lit rooms: the only clue to the size
    float side=p.x<0.?53.:7.; vec2 g=vec2(al/.26,p.y/.30); vec2 id=floor(g); vec2 f=abs(fract(g)-.5);
    float fl=step(.80,h21(vec2(floor(p.y/1.5),side+floor(al/2.1))));   // they gather on a few floors
    float on=step(.90,h21(id+side))*fl*step(1.,p.y); float tw=.7+.3*sin(gTime*.2+h21(id)*40.);
    e=uLight*on*step(f.x,.28)*step(f.y,.28)*tw*1.5; }
  return vec4(a*(1.-.3*sm),e); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
