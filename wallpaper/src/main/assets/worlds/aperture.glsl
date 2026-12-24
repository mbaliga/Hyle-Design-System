// APERTURE: door after door after door, and somebody standing in the last of them.
#define MIST 8
const float SP=2.3; const float FZ=-16.2;
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  ro=vec3(.16*sin(gTime*.02),-1.15+.06*sin(gTime*.027),1.15); ta=vec3(0.,-.35,-30.); foc=.98; up=vec3(0,1,0);
  gL=vec3(0,0,1); gKey=0.; gAmb=.05; gFogA=0.; gFar=60.; gEao=.8; gMist=34.; gMl=vec3(0.,.2,-1.3); gMs=7.; }
float shut(float k){ return .16+.62*smoothstep(.35,.95,h11(k*7.7+2.)); }                 // each has closed by a different amount
float hole(vec2 p,float k){ float w=1.55-shut(k)*.78; float o=(h11(k*3.1+5.)-.5)*.5*step(1.,k); return box2(p-vec2(o*shut(k),.2),vec2(w,2.55)); }
float man(vec3 p){ p-=vec3(.10,-2.35,FZ); float y=clamp(p.y,.1,1.02); float b=length(vec3(p.x,p.y-y,p.z*1.3))-mix(.13,.175,smoothstep(.2,.9,y)); return smin(b*.75,length(p-vec3(.012,1.27,0.))-.092,.10); }
float map(vec3 p){
  float k=clamp(floor(-p.z/SP+.5),0.,14.); float d=1e9;
  for(int i=-1;i<=1;i++){ float j=clamp(k+float(i),0.,14.); float z=p.z+j*SP; float h=hole(p.xy,j);
    d=min(d,length(max(vec2(-h,abs(z)-.30),0.))+min(max(-h,abs(z)-.30),0.)-.02); }
  d=min(d,min(p.y+2.35,min(3.4-p.y,2.7-abs(p.x)))); return min(d,p.z<FZ+3.?man(p):max(p.z-FZ-2.,.5)); }
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.6)*uGlow*1.5; }
float line_(vec3 p){ return exp(-max(38.+p.z,0.)*.052); }
vec4 surf(vec3 p,vec3 n,float t){
  if(p.z<FZ+.5&&man(p)<.02) return vec4(.15,vec3(0.));
  float a=.55+.5*tri(p,n,.17)+.3*(tris(p,n,.2)-.5); float k=clamp(floor(-p.z/SP+.5),0.,14.);
  float far=line_(p); float rev=1.-abs(n.z);
  // the light comes straight down the corridor, so it catches the edges of the doors and lies along the floor
  float slit=exp(-pow(abs(p.x)/(.55+.02*(38.+p.z)),2.));
  vec3 e=uStone*a*mix(uSmog,uLight,.35+.4*far)*uGlow*(rev*far*(.35+1.5*slit)+max(n.y,0.)*slit*far*1.5)*mix(1.,.2,step(.5,n.y)*smoothstep(-8.,0.,p.z));
  // one failing tube
  float on=step(.12,fract(sin(floor(gTime*1.1))*43.7)); vec3 l=vec3(0.,3.,-8.05)-p; float d2=dot(l,l);
  e+=uStone*a*mix(uSmog,uLight,.6)*uGlow*max(dot(n,normalize(l)),0.)*(.35+.65*on)*.55/(d2*.5+.5);
  a*=1.-.3*seam(p.y,1.1,.014,t);
  return vec4(a*mix(1.,.6,step(p.y,-2.2)),e); }
float mden(vec3 p){ vec3 q=p; q.y+=2.35; return .006+.30*sheet(q,.07,1.7)*smoothstep(1.,-4.,p.z)+.060*bank(vec3(p.x,p.y,p.z*.5)+3.,.05,.38,.64)*smoothstep(-2.,-16.,p.z); }
vec3 mlit(vec3 p,vec3 rd){ float far=line_(p); float slit=exp(-pow(abs(p.x)/(.50+.018*(38.+p.z)),2.)); vec3 l=p-vec3(0.,2.8,-8.05);
  return uSmog*(.05+.55*far)+mix(uSmog,uLight,.45)*uGlow*(far*far*slit*1.7+.05/(dot(l,l)*.6+.4)); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
