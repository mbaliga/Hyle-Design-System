// TERRACES: flooded steps climbing a hillside, each one holding a piece of the sky.
const float ST=.62;
float hill(vec2 p){ float k=smoothstep(12.,-10.,p.y);
  return (2.7*sin(p.x*.09+.9)*sin(p.y*.075+.5)+1.3*sin(p.x*.15-p.y*.11+2.6)+.45*sin(p.x*.30+p.y*.20+.4))*(.25+.75*k)-p.y*.15+.4*sin(p.x*.16+p.y*.05); }
float stepd(float h){ float q=h/ST; float f=fract(q); return (floor(q)+smoothstep(.86,1.,f))*ST; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.032); ro=vec3(1.5+d*1.1,7.6,16.); ta=vec3(-1.5+d*.3,1.7,-12.); foc=1.42; up=vec3(0,1,0);
  gL=normalize(vec3(-.45,.26,-.86)); gKey=.9; gAmb=.7; gFogA=.016; gFogB=.10; gFogY=0.; gFar=95.; gShMax=7.; gShK=12.; }
float bund(vec2 x,float h){ float f=fract(h/ST); return .055*smoothstep(.70,.80,f)*smoothstep(1.,.92,f); }
float map(vec3 p){ float h=hill(p.xz); return (p.y-stepd(h)-bund(p.xz,h))*.52; }
vec3 sky(vec3 rd){
  float h=max(rd.y,0.); vec3 c=mix(uSmog*.95,uSmog*.08+uGround,1.-exp(-h*3.6))*uHaze*2.;
  vec3 sd=normalize(vec3(-.13,.115,-1.)); float s=dot(rd,sd);
  c+=mix(uSmog,uLight,.6)*uGlow*(pow(max(s,0.),14.)*.22+pow(max(s,0.),160.)*.4);
  c+=uLight*uGlow*smoothstep(.9987,.9989,s)*1.8; return c; }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.5+.5*tri(p,n,.12);
  float f=fract(hill(p.xz)/ST); float water=smoothstep(.985,.999,n.y)*smoothstep(.76,.70,f);
  vec3 e=vec3(0.);
  if(water>0.){ vec3 rd=normalize(p-vec3(1.5+sin(gTime*.032)*1.1,7.6,16.));
    float w=(texture(uNoise,p.xz*vec2(.05,.16)+gTime*.0012).r-.5)*.05;
    vec3 r=reflect(rd,normalize(vec3(w*.3,1.,w))); float fr=.16+.84*pow(1.-max(-rd.y,0.),3.2);
    e=sky(r)*fr*water; }
  return vec4(a*(1.-water*.9),e); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
