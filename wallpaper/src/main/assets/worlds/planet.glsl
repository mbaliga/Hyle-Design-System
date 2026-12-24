// PLANET: an eclipse that has not ended, over a field of identical markers.
#define MIST 8
const vec3 PC=vec3(5.,33.,-92.); const float PR=30.;
vec3 gSun=vec3(0.);
float land(vec2 p){ return sin(p.x*.11+1.3)*.35+sin(p.y*.09+p.x*.05)*.5+sin(p.x*.31+p.y*.23)*.08; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.034); ro=vec3(d*1.1,1.55,14.); ta=vec3(d*.3,13.6,-60.); foc=1.33; up=vec3(0,1,0);
  gSun=normalize(vec3(-.42,.30,-1.)); gL=normalize(vec3(-.5,.5,-.8)); gKey=.16; gAmb=.32; gFogA=.012; gFogB=.35; gFogY=-.4; gFar=80.; gShMax=8.; gMist=70.; gMl=vec3(-.35,.25,-.7); gMs=3.5; }
const float GX=5.2,GZ=6.4;
float map(vec3 p){
  float g=(p.y+1.2-land(p.xz))*.9; if(p.y>4.) return p.y-3.6;
  vec2 q=vec2(p.x-1.3,p.z+3.); vec2 id=vec2(floor(q.x/GX+.5),clamp(floor(q.y/GZ+.5),-9.,0.)); vec2 l=q-id*vec2(GX,GZ);
  float h=h21(id+3.); vec3 m=vec3(l.x,p.y-.9,l.y); m.xy=rot((h-.5)*.05)*m.xy; if(h>.93) m.xy=rot(.34)*m.xy;
  float d=box(m,vec3(.30,2.7,.13))-.02; 
  float e=min(GX*.5-abs(l.x),GZ*.5-abs(l.y))+.7; return min(g,min(d,max(e,.4))); }
vec3 sky(vec3 rd){
  vec3 o=gRo-PC; float h=max(rd.y,0.);
  vec3 c=mix(uSmog*.13,uGround*.8+uSmog*.012,1.-exp(-h*5.))*uHaze*2.;
  vec2 st=vec2(atan(rd.x,-rd.z),rd.y)*60.; vec2 id=floor(st); vec2 f=fract(st)-.5; float hs=h21(id);
  vec2 so=(vec2(h11(hs*91.),h11(hs*57.))-.5)*.7; float star=step(.95,hs)*exp(-dot(f-so,f-so)*300.)*(.1+.7*h11(hs*33.));
  float b=dot(o,rd); float mi=sqrt(max(dot(o,o)-b*b,0.)); float D=PR*PR-mi*mi;
  // the sun is behind it: a corona all round, and one place where it is about to break through
  vec3 cp=normalize(o-rd*b); float side=pow(clamp(dot(cp,normalize(gSun-rd*dot(gSun,rd)))*.5+.5,0.,1.),3.);
  float x=max(mi-PR,0.); float ray=.65+.7*texture(uNoise,vec2(atan(cp.y,cp.x)*.35,.4)).r;
  c+=vec3(.7)*star*smoothstep(.10,.35,rd.y)*smoothstep(0.,14.,x);
  c+=mix(uSmog,uLight,.35)*uGlow*uHaze*2.*(exp(-x*.10)*.17*ray+exp(-x*.55)*.30)*(.25+1.1*side)*step(PR,mi);
  c+=uLight*uGlow*exp(-x*5.)*step(PR,mi)*(.12+1.5*side*side);
  if(D>0.){ float t=-b-sqrt(D); vec3 n=(o+rd*t)/PR; float fr=pow(clamp(1.+dot(rd,n),0.,1.),6.);
    c=uGround*.35+uSmog*.006+mix(uSmog,uLight,.4)*uGlow*fr*(.05+.55*side*side); }
  return mix(c,uSmog*.13*uHaze*2.,exp(-h*24.)*.8); }
vec4 surf(vec3 p,vec3 n,float t){
  float tw=step(.12,p.y+1.2-land(p.xz)); float a=mix(.35+.4*texture(uNoise,p.xz*.05).r,.45+.3*tri(p,n,.2),tw);
  // rim of cold light on everything that faces it
  vec3 q=normalize(vec3(-14.,22.,-60.)-p); return vec4(a,uStone*a*mix(uSmog,uLight,.55)*uGlow*max(dot(n,q),0.)*.16); }
float mden(vec3 p){ vec3 q=p; q.y+=1.2-land(p.xz); return .002+.75*sheet(q,.034,.55+max(8.-p.z,0.)*.055)+bankw(.018*exp(-max(p.y-1.,0.)*.22)*smoothstep(8.,-20.,p.z),p+5.,.016,.44,.62); }
vec3 mlit(vec3 p,vec3 rd){ float g=near(p,vec3(-9.,2.,-46.),19.), l=near(p,vec3(-1.35,.4,-5.2),1.5);
  return uSmog*(.10+.55*g)+mix(uSmog,uLight,.45)*uGlow*(g*g*.45+l*l*.55); }
vec3 air(vec3 ro,vec3 rd,float t){ // one of them has a lamp left at its foot
  return mix(uSmog,uLight,.8)*uGlow*lamp(ro,rd,t,vec3(-1.35,-.05,-5.2),1.3); }
