// PLANET: a world resting on the horizon, seen from a plain with one small lit tower.
const vec3 PC=vec3(7.,30.,-92.); const float PR=30.;
vec3 gSun=vec3(0.);
float land(vec2 p){ return sin(p.x*.11+1.3)*.5+sin(p.y*.09+p.x*.05)*.7+sin(p.x*.31+p.y*.23)*.12; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.034); ro=vec3(d*1.3,2.2,14.); ta=vec3(d*.3,14.4,-60.); foc=1.33; up=vec3(0,1,0);
  gSun=normalize(vec3(-.80,.46,-.26)); gL=gSun; gKey=.45; gAmb=.5; gFogA=.012; gFogB=.35; gFogY=-.4; gFar=70.; gShMax=8.; }
float map(vec3 p){
  float g=(p.y+1.2-land(p.xz))*.85;
  float m=box(p-vec3(-2.6,.3,-12.),vec3(.16,1.9,.16));
  return min(g,m); }
vec3 sky(vec3 rd){
  vec3 ro=vec3(sin(gTime*.034)*1.3,2.2,14.); vec3 o=ro-PC;
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.40,uGround*.7+uSmog*.02,1.-exp(-h*6.))*uHaze*2.;
  vec2 st=vec2(atan(rd.x,-rd.z),rd.y)*60.; vec2 id=floor(st); vec2 f=fract(st)-.5; float hs=h21(id);
  float star=step(.93,hs)*exp(-dot(f-(vec2(h11(hs*91.),h11(hs*57.))-.5)*.7,f-(vec2(h11(hs*91.),h11(hs*57.))-.5)*.7)*260.)*(.2+.8*h11(hs*33.));
  float b=dot(o,rd),cc=dot(o,o)-PR*PR,D=b*b-cc; float mi=sqrt(max(dot(o,o)-b*b,0.));
  vec3 pc=vec3(0.); float cov=0.;
  // the thin air around it, lit only on the sun side
  vec3 cp=normalize(o+rd*(-b)); float side=smoothstep(-.35,.8,dot(cp,gSun));
  float at=exp(-max(mi-PR,0.)*.55)*step(PR,mi)+.0; c+=mix(uSmog,uLight,.45)*uGlow*at*side*.55;
  float edge=smoothstep(PR+.06,PR-.06,mi);
  if(D>0.){ float t=-b-sqrt(D); vec3 n=(o+rd*t)/PR; float lam=dot(n,gSun);
    vec3 q=n; q.xy=rot(.42)*q.xy; q.xz=rot(gTime*.009)*q.xz;
    float lat=q.y*3.1; float w=texture(uNoise,vec2(atan(q.z,q.x)*.32,q.y*.5)).r;
    float bn=texture(uNoise,vec2(.17,lat*.32+w*.13)).r*.7+texture(uNoise,vec2(atan(q.z,q.x)*.16+w*.1,lat*.9)).b*.3;
    float dif=smoothstep(-.10,.55,lam); 
    pc=mix(uStone,mix(uSmog,uStone,.35),smoothstep(.35,.62,bn))*(.35+.9*bn)*uLight*uGlow*dif*1.25;
    pc+=mix(uSmog,uLight,.4)*pow(clamp(1.+dot(rd,n),0.,1.),3.5)*smoothstep(-.25,.4,lam)*uGlow*.85;
    pc+=uSmog*.012; }
  c+=vec3(.9)*star*.8*(1.-edge)*smoothstep(.05,.3,rd.y);
  c=mix(c,pc,edge);
  // ring: an exact plane, so it stays a hairline at every size
  vec3 rn=normalize(vec3(.30,1.,.20)); float tr=dot(PC-ro,rn)/dot(rd,rn);
  if(tr>0.){ vec3 rp=ro+rd*tr-PC; float rr=length(rp)/PR; float behind=step(0.,D)*step(-b,tr);
    float dens=smoothstep(1.32,1.36,rr)*smoothstep(2.05,1.98,rr)*(1.-.85*smoothstep(.02,.0,abs(rr-1.74)))*(.35+.65*texture(uNoise,vec2(rr*1.9,.31)).r);
    float shb=dot(rp,gSun); float sd=length(rp-gSun*shb); float shd=shb<0.?smoothstep(PR*.97,PR*1.03,sd):1.;
    vec3 rc=mix(uStone,uLight,.5)*uLight*uGlow*(.08+.62*shd);
    c=mix(c,rc,dens*.62*(1.-behind)); }
  c=mix(c,uSmog*.40*uHaze*2.,exp(-h*22.)*.85);
  return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float tw=step(box(p-vec3(-2.6,.3,-12.),vec3(.16,1.9,.16)),.03);
  float a=mix(.45+.4*texture(uNoise,p.xz*.05).r,.6,tw);
  vec3 e=uLight*uGlow*tw*step(1.98,p.y)*step(p.y,2.12)*3.;
  return vec4(a,e); }
vec3 air(vec3 ro,vec3 rd,float t){ vec3 q=vec3(-2.6,2.08,-11.8)-ro; float s=dot(q,rd); if(s<0.||s>t+.6) return vec3(0.);
  float d2=dot(q,q)-s*s; return uLight*uGlow*(exp(-d2*90.)*1.2+exp(-d2*4.)*.05); }
