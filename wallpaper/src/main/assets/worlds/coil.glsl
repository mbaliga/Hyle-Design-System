// COIL: a tower whose top nobody has seen, and a line of lamps on the road.
#define MIST 8
const float RS=4.4; const float R0=9.6; const float SH=.62; // rise per turn, base radius, step in
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=gTime*.008; ro=vec3(sin(a)*31.,1.9,cos(a)*31.); ta=vec3(sin(a+1.57)*1.2,12.2,cos(a+1.57)*1.2); foc=1.36; up=vec3(0,1,0);
  gL=normalize(vec3(cos(a)*-.90+sin(a)*-.30,.30,sin(a)*.90+cos(a)*-.30)); gKey=.5; gAmb=.16; gFogA=.012; gFogB=.05; gFogY=0.; gFar=90.; gShMax=14.; gShK=12.; gMist=60.; gMl=gL*2.; gMs=14.; }
float lvl(float a,float y){ return floor(y/RS-a/TAU); }
float rad(float a,float k){ return R0-SH*(k+a/TAU); }
float map(vec3 p){
  float r=length(p.xz),a=atan(p.z,p.x); float k=lvl(a,p.y); float d=1e9;
  for(int i=0;i<2;i++){ float j=clamp(k-float(i),-1.,9.); float R=rad(a,j); float T=(j+1.+a/TAU)*RS;
    float b=length(max(vec2(r-R,p.y-T),0.))+min(max(r-R,p.y-T),0.);
    float par=box2(vec2(r-R+.10,p.y-T-.16),vec2(.10,.20));
    d=min(d,min(b,par)); }
  // tall blind arches in the wall between one turn of the road and the next
  float R=rad(a,k); float al=a*14./PI; float x=(fract(al)-.5)*PI/14.*r; float u=p.y-(k+a/TAU)*RS;
  float ar=max(abs(x)-.44,u-2.5); ar=max(ar,length(vec2(x,max(u-2.05,0.)))-.46); ar=max(ar,.45-u); d=max(d,-max(ar,R-.55-r));
  return min(d*.80,p.y+.05*sin(p.x*.3)); }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.13,uSmog*.02+uGround,1.-exp(-h*2.))*uHaze*2.;
  return c*(.55+.9*texture(uNoise,vec2(atan(rd.x,-rd.z)*.35,rd.y*.7)+gTime*.0005).r); }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.55+.5*tri(p,n,.10)+.4*(tris(p,n,.11)-.5); if(p.y<.12) return vec4(.35+.3*texture(uNoise,p.xz*.04).r,vec3(0.));
  a*=.75-.2*seam(p.y,.5,.012,t)*step(abs(n.y),.5);
  // the walkers: lamps bunched together on one stretch of the road, and one far ahead of the rest
  float an=atan(p.z,p.x),r=length(p.xz); float y=p.y-RS*an/TAU; float k=floor((y+1.1)/RS); float up_=y-k*RS; float s=k+an/TAU;
  float q=s*40.-gTime*.03; float id=floor(q); float x=(fract(q)-.5+(h11(id)-.5)*.3)*TAU/40.*r; float s0=(id+gTime*.03)/40.;
  float on=step(.05,s0)*step(s0,2.6)*step(mix(.35,.86,smoothstep(.6,1.6,s0)),h11(id+3.)); on=max(on,step(abs(s0-4.22),.008));
  float g=exp(-(x*x*9.+(up_-.42)*(up_-.42)*3.4)); float dot_=exp(-(x*x+(up_-.36)*(up_-.36))*230.);
  return vec4(a,on*step(abs(n.y),.7)*(uStone*a*uLight*uGlow*g*1.3+uLight*uGlow*dot_*4.)); }
float mden(vec3 p){ float c=smoothstep(10.,25.,p.y+3.*sin(p.x*.13+1.)); return .003+.32*sheet(p,.027,.9+max(16.-length(p.xz)*.3,0.)*.13)+c*.05+bankw(.24*c,p*vec3(1.,.6,1.)+4.,.019,.42,.60)+.008; }
vec3 mlit(vec3 p,vec3 rd){ vec3 l=vec3(gL.x,0.,gL.z); float g=near(p,l*24.+vec3(0.,11.,0.),15.); return uSmog*(.03+.62*g)+mix(uSmog,uLight,.35)*uGlow*g*g*2.8; }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
