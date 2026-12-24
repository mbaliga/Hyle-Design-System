
float wdith(){ return h21(gl_FragCoord.xy+fract(uSeed*vec2(.754877,.569840))*311.); }
vec3 nrm(vec3 p,float t){
  float e=max(.0012,.0011*t); vec2 k=vec2(1.,-1.);
  return normalize(k.xyy*map(p+k.xyy*e)+k.yyx*map(p+k.yyx*e)+k.yxy*map(p+k.yxy*e)+k.xxx*map(p+k.xxx*e)+vec3(0.,1e-7,0.)); }

float march(vec3 ro,vec3 rd,float t,float tmax,int steps){
  float d=0.,pt=t;
  for(int i=0;i<steps;i++){
    d=map(ro+rd*t);
    if(d<gEps*t*.6+.0006||t>tmax) break;
    pt=t; t+=d; }
  // out of steps close to a surface still counts as the surface
  return (t<tmax && d<gEps*t*2.5+.02)?t:-1.; }

float shadow(vec3 p,vec3 l,float j){
  if(uShade<1) return 1.;
  float r=1.,t=.06+.06*j;
  for(int i=0;i<18;i++){
    float h=map(p+l*t); r=min(r,gShK*h/t); if(r<.004||t>gShMax) break;
    t+=clamp(h,.05,1.6); }
  r=clamp(r,0.,1.); return r*r*(3.-2.*r); }

float occl(vec3 p,vec3 n){
  if(uShade<1) return .85;
  float o=0.; float s=1.;
  for(int i=1;i<=4;i++){ float h=.045*float(i*i)+.03; o+=max(h-map(p+n*h),0.)*s/h; s*=.62; }
  return clamp(1.-.62*o,0.,1.); }

float fogAmt(vec3 ro,vec3 rd,float t){
  float a=gFogA*uHaze*2., b=gFogB; float dy=rd.y*b;
  float e=exp(-b*max(ro.y-gFogY,-6.));
  float k=abs(dy*t)<1e-3?t:(1.-exp(-clamp(dy*t,-30.,30.)))/dy;
  return 1.-exp(-max(a*e*k,0.)); }

vec3 lit(vec3 p,vec3 n,vec3 rd,float t,bool full){
  vec4 m=surf(p,n,t);
  vec3 alb=uStone*m.x;
  float nl=dot(n,gL);
  float sh=(nl>0.&&full&&gKey>0.)?shadow(p+n*(.01+.002*t),gL,ndith()):step(0.,nl);
  float ao=full?occl(p,n):.8;
  // ambient is the sky seen from the surface: haze above, ground below
  vec3 amb=mix(uGround*2.+uSmog*.05,uSmog*.34+uGround,n.y*.5+.5)*uHaze*2.;
  vec3 c=alb*amb*gAmb*ao;
  c+=alb*uLight*uGlow*gKey*max(nl,0.)*sh*2.2;
  // grazing light picks out edges against the haze
  float fr=pow(clamp(1.+dot(rd,n),0.,1.),4.);
  c+=uSmog*uHaze*fr*.22*ao*gAmb;
  return c+m.yzw*mix(1.,ao,gEao); }

#ifdef WATER
vec3 waterN(vec3 p,float t){
  vec2 q=p.xz*vec2(.022,.060);
  float a=texture(uNoise,q+vec2(gTime*.0016,gTime*.0011)).r-texture(uNoise,q*1.7-vec2(.0,gTime*.0019)).r;
  return normalize(vec3(a*.004,1.,a*.016)); }
#endif

#ifdef MIST
// Mist with a body: each world says how thick it is (mden) and what lights it (mlit). MIST samples are
// spread closer together near the eye and shifted every frame, so the join smooths them into a volume.
float mden(vec3 p);
vec3 mlit(vec3 p,vec3 rd);
vec3 mist(vec3 c,vec3 ro,vec3 rd,float t){
  float T=1.,e=min(t,gMist),j=wdith(),s0=0.; vec3 a=vec3(0.);
  for(int i=0;i<MIST;i++){
    float u=(float(i)+1.)/float(MIST), s1=e*u*u; float s=mix(s0,s1,j); vec3 p=ro+rd*s;
    float k=1.-exp(-mden(p)*uHaze*2.*(s1-s0)); if(k>.004) a+=T*k*mlit(p,rd)*(.35+1.1*exp(-gMs*mden(p+gMl))); T*=1.-k; s0=s1; }
  return c*T+a; }
#endif

vec3 render(vec3 ro,vec3 rd){
  float t=march(ro,rd,.02+.05*ndith(),gFar,uSteps);
  vec3 col,s=sky(rd);
#ifdef WATER
  float tw=rd.y<-1e-4?(WATER-ro.y)/rd.y:-1.;
  if(tw>0.&&(t<0.||tw<t)&&tw<gFar*1.5){
    vec3 p=ro+rd*tw; vec3 n=waterN(p,tw); vec3 rr=reflect(rd,n); rr.y=abs(rr.y);
    float t2=march(p+vec3(0.,.01,0.),rr,.02,gFar*.8,uSteps/2);
    vec3 c2=sky(rr);
    if(t2>0.){ vec3 q=p+rr*t2; vec3 qn=nrm(q,t2+tw); c2=mix(lit(q,qn,rr,t2+tw,false),c2,fogAmt(p,rr,t2)); }
    c2+=air(p,rr,t2>0.?t2:gFar);
    float fr=.12+.88*pow(1.-max(-dot(rd,n),0.),4.);
    col=mix(uGround*.6+uSmog*.012*uHaze,c2,fr*WATERK);
    col=mix(col,sky(normalize(vec3(rd.x,.012,rd.z))),fogAmt(ro,rd,tw)*.9);
    t=tw;
  } else
#endif
  if(t>0.){
    vec3 p=ro+rd*t; vec3 n=nrm(p,t);
    col=mix(lit(p,n,rd,t,true),s,fogAmt(ro,rd,t));
  } else { col=s; t=gFar; }
#ifdef MIST
  col=mist(col,ro,rd,t);
#endif
  return col+air(ro,rd,t); }

void main(){
  gTime=uT;
  vec2 fc=gl_FragCoord.xy+uJit;
  vec2 uv=(2.*fc-uRes)/uRes.y;
  vec3 ro,ta,up; float foc; world(ro,ta,foc,up); gRo=ro;
  vec3 rel=ta-ro; 
  vec3 w=normalize(rel),u=normalize(cross(w,up)),v=cross(u,w);
  // page swipes and drift pan the head, they never slide the world
  w=normalize(w+u*uYaw+v*uPitch); u=normalize(cross(w,up)); v=cross(u,w);
  vec3 rd=normalize(uv.x*u+uv.y*v+foc*w);
  vec3 c=max(render(ro,rd),0.);
  // stored as sqrt so ten bits are enough in the dark
  oCol=vec4(sqrt(min(c,vec3(5.))*.2)+(wdith()-.5)/1023.,1.); }
