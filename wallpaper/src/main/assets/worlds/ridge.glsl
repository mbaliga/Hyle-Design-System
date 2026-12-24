// RIDGE: dunes at night, one lantern, and the ribs of something the size of a town.
#define MIST 8
float cr(float x){ float s=abs(sin(x)); return 1.-sqrt(s*s+.0009); }
float dn(vec2 p){
  float w=sin(p.y*.09+.7)*1.1+sin(p.y*.21)*.25;
  float a=cr(p.x*.10+w*.55+p.y*.055+.9); a=a*a*(1.6-.6*a);
  float b=cr(p.x*.16-p.y*.10+sin(p.x*.05)*1.3+2.1); 
  float k=smoothstep(-6.,-26.,p.y); return (a*4.6+b*b*1.7)*(1.-.75*k)+p.y*-.085*(1.-k)+1.*k; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.026); ro=vec3(-2.+d*.7,6.2,17.); ta=vec3(.2+d*.2,9.4,-14.); foc=1.30; up=vec3(0,1,0);
  gL=normalize(vec3(.42,.34,-.75)); gKey=.55; gAmb=.7; gFogA=.008; gFogB=.12; gFogY=1.; gFar=110.; gShMax=16.; gShK=20.; gMist=95.; gMl=vec3(.3,1.2,-1.5); gMs=14.; }
float ribs(vec3 p){
  p-=vec3(4.,-3.,-44.); p.xz=rot(-.50)*p.xz;
  float k=clamp(floor(p.z/7.5+.5),-3.,3.); float d=1e9,o=fract(p.z/7.5+.5)>.5?1.:-1.;
  for(int i=0;i<2;i++){ float j=clamp(k+float(i)*o,-3.,3.); vec3 q=p; q.z-=j*7.5; q.z+=max(q.y,0.)*.16;
    float R=17.-.9*(j-.3)*(j-.3); vec2 e=q.xy/vec2(.80,1.55); float r=length(e); float th=1.15-.030*max(q.y,0.);
    float a=length(vec2((r-R)*.9,q.z))-th;
    a=max(a,1.6+.5*h11(j+9.)*2.-abs(q.x)+max(q.y-20.,0.)*-.0);              // they do not meet at the top
    float cut=j==1.?q.y-12.:(j==-2.?q.y-17.:-1.); a=max(a,q.x>0.?cut:-1.);     // and two have snapped
    d=min(d,a); }
  return d*.62; }
float map(vec3 p){ float g=(p.y-dn(p.xz))*.62; if(p.z>-10.) return min(g,p.z+14.); return min(g,ribs(p)); }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.5,uGround*.7+uSmog*.05,1.-exp(-h*3.6))*uHaze*2.;
  // the moon is up there, behind the weather
  vec3 sd=normalize(vec3(.10,.50,-1.)); float s=max(dot(rd,sd),0.);
  c+=mix(uSmog,uLight,.35)*uGlow*(pow(s,10.)*.045+pow(s,60.)*.09+pow(s,700.)*.16)*(.5+texture(uNoise,rd.xy*.5+gTime*.0006).r);
  return c; }
vec3 lantern(){ float s=gTime*.02; vec2 p=vec2(-1.6+sin(s)*1.6,2.6+cos(s*.7)*1.); return vec3(p.x,dn(p)+.36,p.y); }
vec4 surf(vec3 p,vec3 n,float t){
  float a;
  if(p.y>dn(p.xz)+.25) a=.55+.4*tri(p,n,.10);
  else { float r=sin(dot(p.xz,vec2(5.2,2.3))+9.*texture(uNoise,p.xz*.035).r)*exp(-t*.05); a=.52+.10*r+.3*texture(uNoise,p.xz*.06).r; }
  vec3 q=lantern()-p; float d2=dot(q,q);
  return vec4(a,uStone*a*uLight*uGlow*max(dot(n,normalize(q)),0.)*.9/(d2*1.4+.10)); }
float mden(vec3 p){ return .003+.085*smoothstep(4.,-16.,p.z)*sheet(p-vec3(0.,1.2,0.),.012,8.)+bankw(.032*smoothstep(-6.,-26.,p.z),p+3.,.011,.45,.60); }
vec3 mlit(vec3 p,vec3 rd){ float g=near(p,vec3(5.,15.,-66.),24.); vec3 l=lantern(); float k=near(p,l,1.2);
  return uSmog*(.16+1.5*g)+mix(uSmog,uLight,.40)*uGlow*(g*g*1.05)+uLight*uGlow*k*k*.5; }
vec3 air(vec3 ro,vec3 rd,float t){ return uLight*uGlow*lamp(ro,rd,t,lantern(),1.1); }
