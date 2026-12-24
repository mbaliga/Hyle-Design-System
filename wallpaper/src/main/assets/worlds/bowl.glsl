// BOWL: standing on the floor of a coffered dome, looking up at a round of open sky.
const float R=10.; const float OC=1.75; // dome radius, oculus radius
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  float a=gTime*.012; ro=vec3(sin(a)*1.2,-3.6,5.6); ta=vec3(sin(a)*.3,6.6,-.9); foc=.98; up=vec3(0,1,0);
  gL=normalize(vec3(.42+.05*sin(gTime*.01),1.,.30)); gKey=0.; gAmb=.22; gFogA=0.; gFar=30.; gEao=.9; }
vec2 cof(vec3 p,out float ring){
  float el=acos(clamp(p.y/length(p),-1.,1.)); float az=atan(p.z,p.x);
  float k=log(tan(el*.5)+1e-4)*4.45;   // rings shrink toward the top, as the real ones do
  ring=floor(k); return vec2(fract(k)-.5,fract(az/TAU*28.)-.5); }
float map(vec3 p){
  float l=length(p); float d=R-l;
  if(d<1.4&&p.y>.4){ float ring; vec2 c=cof(p,ring);
    if(ring>-6.5&&ring<-.5){
      float q=max(abs(c.x),abs(c.y)); float el=p.y/l;
      float s=.42*smoothstep(.43,.385,q)+.34*smoothstep(.32,.275,q)+.26*smoothstep(.21,.165,q);
      d+=s*(.45+.55*sqrt(max(1.-el*el,0.))); } }
  float rim=OC-length(p.xz);
  if(p.y>0.) d=max(d*.6,min(rim,10.4-p.y)); if(p.y>10.4) d=2.;
  // a drum wall below, with one plain cornice
  if(p.y<1.){ float w=9.7-length(p.xz); w=min(w,length(max(vec2(length(p.xz)-0.,0.),0.))+9.); d=min(d,p.y<0.?w:d); }
  return d; }
float inBeam(vec3 p,float soft){ // does the sun reach p through the oculus?
  float s=(9.85-p.y)/gL.y; vec2 q=p.xz+gL.xz*s; return smoothstep(OC+soft,OC-soft,length(q)); }
vec3 sky(vec3 rd){ return mix(uSmog,uLight,.72)*uGlow*(3.4+1.2*rd.y); }
vec4 surf(vec3 p,vec3 n,float t){
  float a=.62+.5*tri(p,n,.11)+.18*(tris(p,n,.23)-.5);
  float b=inBeam(p,.09)*max(dot(n,gL),0.);
  // bounce: the bright patch on the wall lights the rest of the room
  vec3 pc=vec3(-gL.x,-gL.y,-gL.z)*8.2+vec3(0,3.4,0); vec3 q=pc-p; float d2=dot(q,q);
  float bo=max(dot(n,normalize(q)),0.)*max(dot(normalize(-p),-normalize(q)),0.)*9./(d2+7.);
  float oc=max(dot(n,normalize(vec3(0,9.8,0)-p)),0.)*7./(8.+dot(vec3(0,9.8,0)-p,vec3(0,9.8,0)-p));
  vec3 e=uStone*a*(uLight*uGlow*(b*5.+bo*8.)+mix(uSmog,uLight,.4)*uGlow*oc*3.);
  return vec4(a,e); }
vec3 air(vec3 ro,vec3 rd,float t){
  // the shaft itself: an exact cylinder of lit dust, so it never shows noise
  vec3 a=gL,o=ro-vec3(0,9.85,0); vec3 dp=rd-a*dot(rd,a),op=o-a*dot(o,a);
  float A=dot(dp,dp),B=dot(op,dp),C=dot(op,op); float s0=clamp(-B/A,0.,t); float m=length(op+dp*s0);
  float ch=0.; float D=B*B-A*(C-OC*OC); if(D>0.){ D=sqrt(D); ch=max(min((-B+D)/A,t)-max((-B-D)/A,0.),0.); }
  float gl=exp(-m*m*.18)*.35;
  vec3 pm=ro+rd*s0; float fade=smoothstep(-7.,9.,pm.y);
  return mix(uSmog,uLight,.65)*uGlow*uHaze*(ch*.075+gl*.05)*(.35+.65*fade); }
