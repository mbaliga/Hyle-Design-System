// TERRACES: black flooded steps going up to a door that has been left open.
#define MIST 8
const float ST=.62; const vec3 DR=vec3(-1.,9.4,-38.);
float hill(vec2 p){ float k=smoothstep(12.,-10.,p.y);
  float up=smoothstep(2.,-34.,p.y)*7.4;
  return (1.5*sin(p.x*.09+.9)*sin(p.y*.075+.5)+1.0*sin(p.x*.15-p.y*.11+2.6)+.45*sin(p.x*.30+p.y*.20+.4))*(.25+.75*k)*(1.-.6*smoothstep(-14.,-34.,p.y))+up+.4*sin(p.x*.16+p.y*.05); }
float stepd(float h){ float q=h/ST; float f=fract(q); return (floor(q)+smoothstep(.86,1.,f))*ST; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float d=sin(gTime*.032); ro=vec3(1.5+d*1.1,5.4,16.); ta=vec3(-.9+d*.3,7.7,-20.); foc=1.36; up=vec3(0,1,0);
  gL=normalize(vec3(-.05,.20,-.95)); gKey=.0; gAmb=.26; gFogA=.010; gFogB=.05; gFogY=0.; gFar=95.; gShMax=7.; gShK=12.; gMist=70.; gMl=vec3(0.,.4,-.8); gMs=5.; }
float bund(vec2 x,float h){ float f=fract(h/ST); return .055*smoothstep(.70,.80,f)*smoothstep(1.,.92,f); }
float slab_(vec3 p){ vec3 q=p-DR; float d=box(q-vec3(0.,8.,0.),vec3(9.5,17.,3.)); d=max(d,-box(q-vec3(0.,2.6,3.),vec3(.62,4.6,4.)));  // one tall doorway
  return max(d,-(box2(vec2(abs(q.x)-5.,q.z-3.),vec2(.5,.7)))); }
float map(vec3 p){ float h=hill(p.xz); return min((p.y-stepd(h)-bund(p.xz,h))*.50,slab_(p)); }
vec3 sky(vec3 rd){ float h=max(rd.y,0.); vec3 c=mix(uSmog*.13,uSmog*.018+uGround,1.-exp(-h*2.2))*uHaze*2.;
  return c*(.6+.9*texture(uNoise,rd.xy*vec2(.35,.9)/(h+.25)+gTime*.0005).r); }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.5+.5*tri(p,n,.12);
  if(slab_(p)<.04) { vec3 q=p-DR; float in_=step(abs(q.x),.7)*step(q.y,7.3)*step(-1.2,q.y)*step(q.z,2.9);
    return vec4(a*.5*(1.-.3*seam(p.y,2.1,.02,t)),mix(uSmog,uLight,.75)*uGlow*in_*1.9); }
  float f=fract(hill(p.xz)/ST); float water=smoothstep(.985,.999,n.y)*smoothstep(.76,.70,f);
  // the door lights whatever faces it, all the way down the steps
  vec3 l=DR+vec3(0.,2.5,4.)-p; float d2=dot(l,l); l/=sqrt(d2); float fan=exp(-pow(abs(p.x-DR.x)/(1.2+max(p.z-DR.z-3.,0.)*.24),2.));
  vec3 e=uStone*a*mix(uSmog,uLight,.6)*uGlow*max(dot(n,l),0.)*fan*150./(d2+60.);
  if(water>0.){ vec3 rd=normalize(p-gRo);
    float w=(texture(uNoise,p.xz*vec2(.05,.16)+gTime*.0012).r-.5)*.05;
    vec3 r=reflect(rd,normalize(vec3(w*.6,1.,w))); float fr=.10+.90*pow(1.-max(-rd.y,0.),3.2);
    float k=(DR.z+3.-p.z)/min(r.z,-1e-3); vec3 h=p+r*k-DR; float dr=smoothstep(1.1,.35,abs(h.x))*smoothstep(-2.,0.,h.y)*smoothstep(9.5,6.,h.y)*step(k,200.);
    e=mix(e*.3,sky(r)*fr+mix(uSmog,uLight,.75)*uGlow*dr*(fr+.15)*1.5*exp(-k*.012),water); }
  return vec4(a*(1.-water*.9),e); }
float mden(vec3 p){ vec3 q=p; q.y-=hill(p.xz)-.3; return .002+(q.y>1.3?0.:.55*sheet(q,.030,1.15))+bankw(.030*smoothstep(4.,-24.,p.z),p+7.,.014,.44,.62); }
vec3 mlit(vec3 p,vec3 rd){ vec3 q=p-DR; float z=max(q.z-3.,0.); float fan=exp(-pow(abs(q.x)/(1.1+z*.20),2.))*exp(-pow(max(abs(q.y-3.)-1.,0.)/(3.8+z*.12),2.))*exp(-z*.050)*smoothstep(2.2,3.6,q.z);
  float g=near(p,DR+vec3(0.,3.,6.),9.); return uSmog*(.055+.25*g)+mix(uSmog,uLight,.5)*uGlow*(fan*1.15+g*g*.25); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
