// RUINS: a broken colonnade going under the sand, and what it was built for, still standing at the end.
#define MIST 8
float dune(vec2 p){ return sin(p.x*.21+p.y*.13+1.)*.55+sin(p.x*.07-p.y*.17)*.8+sin(p.x*.45+sin(p.y*.31)*1.2)*.16; }
const vec3 ID=vec3(-1.2,0.,-60.);
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.022); ro=vec3(.5+d*.5,1.5,17.); ta=vec3(-.55-d*.2,8.4,-14.); foc=1.2; up=vec3(0,1,0);
  gL=normalize(vec3(.86,.30,-.40)); gKey=.30; gAmb=.42; gFogA=.012; gFogB=.05; gFogY=0.; gFar=110.; gShMax=22.; gShK=16.; gMist=80.; gMl=vec3(0.,.9,-1.8); gMs=13.; }
vec3 col_(vec2 id){ float h=h21(id*vec2(3.7,1.3)+5.); float k=h21(id+31.); return vec3(k<.22?2.2+h*2.5:7.4+h*3.6,h21(id+9.)-.5,h21(id+77.)-.5); }
float idol(vec3 p){ p-=ID; float y=clamp(p.y/30.,0.,1.);
  float w=mix(9.2,5.8,smoothstep(0.,.55,y))*mix(1.,.30,smoothstep(.70,1.,y)); // robe, shoulders, neck
  vec3 q=p; q.z*=1.5; float b=max(length(q.xz)-w,p.y-30.)*.62;
  float h=(length((p-vec3(0.,31.6,.6))/vec3(2.5,3.6,2.6))-1.)*2.2;            // a hooded head
  h=smax(h,-(length((p-vec3(0.,31.,3.2))/vec3(1.35,2.3,1.6))-1.)*1.2,.5);        // with nothing in the hood
  float a=smin(b,h,2.4); return a; }
float map(vec3 p){
  float g=(p.y+.9-dune(p.xz))*.8; float st=p.z<-36.?idol(p):max(p.z+40.,2.); if(p.z<-38.) return min(g,st);
  if(p.y>13.5) return min(max(p.y-11.5,1.),st);
  float sx=p.x<0.?-1.:1.; float z=p.z-2.; float iz=clamp(floor(z/5.2+.5),-7.,1.);
  vec3 c=col_(vec2(sx,iz)); vec3 l=vec3(p.x-sx*4.9,p.y,z-iz*5.2);
  l.xz-=c.yz*.22*max(p.y,0.)*.25;
  float r=length(l.xz); float d=1e9;
  if(r<2.4&&p.y<c.x+1.5){ float an=atan(l.z,l.x);
    float R=1.18-.018*p.y; 
    float fl=.045*abs(cos(an*10.)); fl*=smoothstep(2.,.2,abs(r-R)*3.);
    d=(r-R+.045-fl)*.85;
    float j=abs(fract(p.y/1.9+c.y)-.5)*1.9; d+=.03*smoothstep(.05,.0,j);
    float top=dot(l-vec3(0.,c.x,0.),normalize(vec3(c.y*1.3,1.,c.z*1.3))); 
    d=smax(d,top,.12); }
  else d=max(r-1.3,p.y-c.x)*.9;
  float li=box(p-vec3(-4.9,10.15,-5.8),vec3(1.25,.62,3.9));
  d=min(d,max(li,-(p.y-9.1)));
  float edge=2.6-abs(z-iz*5.2)+.9; d=min(d,max(edge,.3));
  return min(smin(d,g,.25),st); }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.26,uSmog*.035+uGround,1.-exp(-h*2.6))*uHaze*2.;
  // the sun stands exactly behind its head
  vec3 sd=normalize(ID+vec3(0.,32.,0.)-gRo); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.35)*uGlow*(pow(max(s,0.),30.)*.20+pow(max(s,0.),240.)*.30);
  c+=mix(uSmog,uLight,.6)*uGlow*smoothstep(.99665,.9969,s)*.55; return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float sand=smoothstep(.5,.0,p.y+.9-dune(p.xz)); if(p.z<-38.&&sand<.5) return vec4(.35+.2*tri(p,n,.05),vec3(0.));
  float a=mix(.58+.6*tri(p,n,.12),.60+.12*sin(dot(p.xz,vec2(9.,5.))+8.*texture(uNoise,p.xz*.05).r)*exp(-t*.06)+.2*texture(uNoise,p.xz*.09).r,sand);
  // red light comes down the avenue from behind it
  vec3 q=normalize(vec3(0.,14.,-52.)-p); return vec4(a,uStone*a*mix(uSmog,uLight,.3)*uGlow*max(dot(n,q),0.)*.34*near(p,vec3(0.,6.,-38.),30.)); }
float mden(vec3 p){ return .003+.14*sheet(p+vec3(0.,.9,0.),.019,3.6)+bankw(.050*smoothstep(2.,-22.,p.z)*exp(-max(p.y-9.,0.)*.06),p+9.,.012,.45,.60); }
vec3 mlit(vec3 p,vec3 rd){
  float g=near(p,vec3(-1.,16.,-50.),21.); float f=pow(max(dot(rd,normalize(ID+vec3(0.,26.,0.)-gRo)),0.),5.);
  return uSmog*(.03+.50*g)+mix(uSmog,uLight,.34)*uGlow*g*f*.95; }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
