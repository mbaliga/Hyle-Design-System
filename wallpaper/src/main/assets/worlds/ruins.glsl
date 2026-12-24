// RUINS: a broken colonnade going under the sand, late light from the side.
float dune(vec2 p){ return sin(p.x*.21+p.y*.13+1.)*.55+sin(p.x*.07-p.y*.17)*.8+sin(p.x*.45+sin(p.y*.31)*1.2)*.16; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.022); ro=vec3(.5+d*.5,1.7,17.); ta=vec3(-.35-d*.2,5.6,-14.); foc=1.2; up=vec3(0,1,0);
  gL=normalize(vec3(.86,.40,-.26)); gKey=1.; gAmb=.8; gFogA=.020; gFogB=.12; gFogY=0.; gFar=90.; gShMax=22.; gShK=16.; }
vec3 col_(vec2 id){ float h=h21(id*vec2(3.7,1.3)+5.); float k=h21(id+31.); return vec3(k<.22?2.2+h*2.5:7.4+h*3.6,h21(id+9.)-.5,h21(id+77.)-.5); }
float map(vec3 p){
  float g=(p.y+.9-dune(p.xz))*.8;
  if(p.y>13.5) return p.y-11.5;
  float sx=p.x<0.?-1.:1.; float z=p.z-2.; float iz=clamp(floor(z/5.2+.5),-9.,1.);
  vec3 c=col_(vec2(sx,iz)); vec3 l=vec3(p.x-sx*4.9,p.y,z-iz*5.2);
  l.xz-=c.yz*.22*max(p.y,0.)*.25;
  float r=length(l.xz); float d=1e9;
  if(r<2.4&&p.y<c.x+1.5){ float an=atan(l.z,l.x);
    float R=1.18-.018*p.y; 
    float fl=.045*abs(cos(an*10.)); fl*=smoothstep(2.,.2,abs(r-R)*3.);
    d=(r-R+.045-fl)*.85;
    // drums
    float j=abs(fract(p.y/1.9+c.y)-.5)*1.9; d+=.03*smoothstep(.05,.0,j);
    float top=dot(l-vec3(0.,c.x,0.),normalize(vec3(c.y*1.3,1.,c.z*1.3))); 
    d=smax(d,top,.12); }
  else d=max(r-1.3,p.y-c.x)*.9;
  // the one lintel still in place
  float li=box(p-vec3(-4.9,10.15,-5.8),vec3(1.25,.62,3.9));
  d=min(d,max(li,-(p.y-9.1)));
  float edge=2.6-abs(z-iz*5.2)+.9; d=min(d,max(edge,.3));
  return smin(d,g,.25); }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.8,uSmog*.09+uGround,1.-exp(-h*3.))*uHaze*2.;
  vec3 sd=normalize(vec3(-.10,.33,-1.)); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.5)*uGlow*(pow(max(s,0.),40.)*.10+pow(max(s,0.),600.)*.2);
  // a daytime moon, mottled
  float m=smoothstep(.99875,.99895,s); vec3 u=normalize(cross(sd,vec3(0,1,0))); vec2 mq=vec2(dot(rd,u),rd.y-sd.y*s)*9.;
  c+=uLight*uGlow*m*(.35+.75*texture(uNoise,mq+.3).r);
  return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float sand=smoothstep(.5,.0,p.y+.9-dune(p.xz));
  float a=mix(.58+.6*tri(p,n,.12),.70+.12*sin(dot(p.xz,vec2(9.,5.))+8.*texture(uNoise,p.xz*.05).r)*exp(-t*.06)+.2*texture(uNoise,p.xz*.09).r,sand);
  return vec4(a,vec3(0.)); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
