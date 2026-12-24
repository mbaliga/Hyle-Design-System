// ROWS: block after block, all the same, and an eye on a mast that never stops turning.
#define MIST 8
const float SP=3.1; const vec3 EY=vec3(4.6,17.,-46.);
vec3 eyeDir(){ float a=sin(gTime*.045)*.75-.05; return normalize(vec3(sin(a)*-1.,-.30,cos(a))); }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.012); ro=vec3(d*.5,5.3,15.); ta=vec3(1.7,7.4,-14.); foc=1.3; up=vec3(0,1,0);
  gL=normalize(vec3(-.35,.55,-.60)); gKey=.05; gAmb=.32; gFogA=.012; gFogB=.12; gFogY=0.; gFar=110.; gShMax=7.; gShK=10.; gMist=80.; gMl=vec3(0.,-1.1,0.); gMs=8.; }
vec2 uvw(vec2 p){ return rot(1.646)*p-vec2(0.,.43); }   // the middle lane runs to the mast
float map(vec3 p){
  float m=1e9; { vec3 q=p-EY; float w=.42+max(-q.y,0.)*.045; m=max(box2(q.xz,vec2(w))-.05,q.y); m=min(m,box(q,vec3(1.5,.75,1.5))); m=min(m,box(q-vec3(0.,2.2,0.),vec3(.06,1.8,.06))); }
  if(p.y>3.8) return min(p.y-2.7,m);
  vec2 q=uvw(p.xz); float k=floor(q.y/SP+.5); float z=q.y-k*SP; float x=mod(q.x+k*0.,8.4)-4.2;
  float w=box(vec3(x,p.y-1.,z),vec3(3.75,1.8,.92))-.04; w=max(w,-box(vec3(mod(q.x,1.4)-.7,p.y-1.7,abs(z)-.96),vec3(.22,.26,.16))); // doors with a slot in each
  float e=min(SP*.5-abs(z)+.42,4.2-abs(x)+.6);
  return min(min(min(w*.9,max(e,.14)),p.y+.55),m); }
vec3 sky(vec3 rd){ float h=max(rd.y,0.); vec3 c=mix(uSmog*.24,uGround*.7+uSmog*.022,1.-exp(-h*4.))*uHaze*2.; return c*(.6+.8*texture(uNoise,rd.xy*.5+gTime*.0005).r); }
float beam(vec3 p){ vec3 d=eyeDir(),q=p-EY; float s=dot(q,d); float w=.55+max(s,0.)*.085; float m=length(q-d*s)/w; return s<0.?0.:smoothstep(1.15,.35,m)*(3.2/(3.+s*.16)); }
vec4 surf(vec3 p,vec3 n,float t){
  vec2 q=uvw(p.xz); float a=.55+.5*tri(p,n,.13)+.3*(tris(p,n,.2)-.5); a*=1.-.55*step(.9,n.y)*step(1.,p.y);
  if(length(p-EY)<2.3){ vec3 d=eyeDir(); return vec4(a*.5,uLight*uGlow*smoothstep(.45,1.,dot(n,d))*0.); }
  float dep=exp(-max(p.y+.55,0.)*1.7); float g=.35+1.1*texture(uNoise,vec2(q.x*.02,floor(q.y/SP)*.171)).r;
  vec3 e=uStone*a*mix(uSmog,uLight,.12)*uGlow*g*dep*(1.-step(.95,n.y)*step(0.,p.y))*2.2*(1.-.80*step(.9,n.y))*(.35+.65*smoothstep(8.,-14.,p.z));
  e+=uStone*a*mix(uSmog,uLight,.65)*uGlow*beam(p)*max(dot(n,-eyeDir()),0.)*1.5;
  // a few of them are lit inside
  float x=mod(q.x,1.4)-.7; float z=abs(q.y-floor(q.y/SP+.5)*SP); float on=step(.93,h21(vec2(floor(q.x/1.4),floor(q.y/SP+.5))));
  e+=mix(uSmog,uLight,.5)*uGlow*on*step(abs(x),.24)*step(abs(p.y-1.7),.28)*step(z,.90)*1.4;
  a*=1.-.3*seam(q.x,2.1,.014,t);
  return vec4(a,e); }
float mden(vec3 p){ return .004+.16*sheet(p+vec3(0.,.55,0.),.022,2.8)+bankw(.34*smoothstep(2.4,-.2,p.y),p+2.,.04,.42,.58)+.012*exp(-max(p.y-3.,0.)*.05); }
vec3 mlit(vec3 p,vec3 rd){ vec2 q=uvw(p.xz); float low=exp(-max(p.y+.3,0.)*.55); float g=near(p,vec3(2.,4.,-52.),19.);
  return uSmog*(.035+.42*g+1.7*low*(.10+.75*near(p,vec3(0.,0.,-20.),14.))); }
vec3 air(vec3 ro,vec3 rd,float t){ float f=pow(max(dot(eyeDir(),normalize(ro-EY)),0.),6.); return mix(uSmog,uLight,.8)*uGlow*(lamp(ro,rd,t+2.5,EY+eyeDir()*1.2,22.)*(.28+1.6*f)+shaft(ro,rd,t,EY,eyeDir(),.9,.10,60.)*.42); }
