// COIL: a tower with one road wound around it, lamps all the way up.
const float RS=4.0; const float R0=7.4; const float SH=1.28; // rise per turn, base radius, step in
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=gTime*.008; ro=vec3(sin(a)*34.,2.6,cos(a)*34.); ta=vec3(0.,9.0,0.); foc=1.58; up=vec3(0,1,0);
  gL=normalize(vec3(cos(a)*-.80+sin(a)*.25,.34,sin(a)*.80+cos(a)*.25)); gKey=.75; gAmb=.8; gFogA=.017; gFogB=.13; gFogY=0.; gFar=100.; gShMax=14.; gShK=12.; }
float lvl(float a,float y){ return floor(y/RS-a/TAU); }
float rad(float a,float k){ return R0-SH*(k+a/TAU); }
float map(vec3 p){
  float r=length(p.xz),a=atan(p.z,p.x); float k=lvl(a,p.y); float d=1e9;
  for(int i=0;i<2;i++){ float j=clamp(k-float(i)+0.,-1.,4.); float R=rad(a,j); float T=(j+1.+a/TAU)*RS;
    float b=length(max(vec2(r-R-p.y*0.,p.y-T),0.))+min(max(r-R,p.y-T),0.);
    float par=box2(vec2(r-R+.10,p.y-T-.16),vec2(.10,.20));
    d=min(d,min(b,par)); }
  // the small room at the very top
  float Tt=(5.+a/TAU)*RS; d=min(d,max(r-1.05,p.y-22.3));
  d=min(d*.86,p.y+.35*0.+.0);
  return d; }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*1.0,uSmog*.10+uGround,1.-exp(-h*2.7))*uHaze*2.;
  vec3 sd=normalize(vec3(.10,.10,-1.)); float s=dot(rd,sd); c+=mix(uSmog,uLight,.5)*uGlow*pow(max(s,0.),10.)*.10; return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.55+.5*tri(p,n,.10)+.4*(tris(p,n,.11)-.5); if(p.y<.05) return vec4(.5+.3*texture(uNoise,p.xz*.04).r,vec3(0.));
  float an=atan(p.z,p.x),r=length(p.xz); a*=1.-.22*seam(p.y,.5,.012,t)*step(abs(n.y),.5);
  // each lamp throws a small pool on the wall above the road
  float y=p.y-RS*an/TAU; float k=floor(y/RS); float up_=y-k*RS; float al=an*TAU/ TAU; float cell=PI/14.; float x=(fract(an/cell)-.5)*cell*r;
  float g=exp(-(x*x*7.+(up_-.42)*(up_-.42)*3.2)); float dot_=exp(-(x*x+(up_-.30)*(up_-.30))*260.);
  return vec4(a,uStone*a*uLight*uGlow*g*step(abs(n.y),.6)*1.1+uLight*uGlow*dot_*step(abs(n.y),.6)*2.6); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
