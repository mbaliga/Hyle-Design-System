// STRANDS: a curtain of columns, hundreds of metres high, moving like cloth.
const float W=.92;
float fold(float i,float y){ return sin(i*.36+y*.05+gTime*.013)*2.5+sin(i*.13-y*.035-gTime*.008)*3.0+sin(i*.71+y*.09)*.35; }
void world(out vec3 ro,out vec3 ta,out float foc,out vec3 up){
  ro=vec3(.8,-3.,19.); ta=vec3(-.8,6.4,-2.); foc=1.32; up=vec3(0,1,0);
  gL=normalize(vec3(-.85,.32,.52)); gKey=1.; gAmb=.65; gFogA=.040; gFogB=.17; gFogY=-3.5; gFar=60.; gShMax=9.; gShK=7.; }
float map(vec3 p){
  float i=floor(p.x/W+.5); float d=1e9;
  for(int k=-1;k<=1;k++){ float j=i+float(k); vec2 q=vec2(p.x-j*W,p.z-fold(j,p.y)); d=min(d,length(q)-.47); }
  float back=p.z+7.; 
  return min(d*.55,max(back,.3)); }
vec3 sky(vec3 rd){ return mix(uSmog*.55,uGround,smoothstep(-.4,.7,rd.y))*uHaze*2.; }
vec4 surf(vec3 p,vec3 n,float t){
  float i=floor(p.x/W+.5); float a=.6+.35*texture(uNoise,vec2(i*.137,p.y*.012)).r+.45*(texture(uNoise,vec2(p.x*.4+i*.3,p.y*.02)).b-.5);
  a*=1.-.28*seam(p.y+h11(i+40.)*6.,6.,.016,t);
  float top=smoothstep(24.,4.,p.y); return vec4(a*(.25+.75*top),vec3(0.)); }
vec3 air(vec3 ro,vec3 rd,float t){ return vec3(0.); }
