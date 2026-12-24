#version 300 es
// Joins this frame's jittered low-resolution render to the picture so far.
// While the world drifts this is anti-aliasing; as it comes to rest it converges to a sharp still.
precision highp float;
uniform sampler2D uCur,uHist; uniform vec2 uCurRes,uJit,uRes; uniform float uBlend,uSeed;
out vec4 oCol;
vec3 h3(vec2 p){ vec3 q=fract(vec3(p.xyx)*vec3(.1031,.1030,.0973)); q+=dot(q,q.yxz+33.33); return fract((q.xxy+q.yzz)*q.zyx); }
void main(){
  vec2 uv=gl_FragCoord.xy/uRes;
  vec2 px=uv*uCurRes-uJit;                 // where this pixel sits in the jittered render
  vec2 c=floor(px)+.5; vec3 s=vec3(0.),lo=vec3(9.),hi=vec3(-9.); float ws=0.,near=0.;
  vec3 m1=vec3(0.),m2=vec3(0.);
  for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){
    vec2 q=c+vec2(x,y); vec3 k=texelFetch(uCur,ivec2(clamp(q,vec2(0.),uCurRes-1.)),0).rgb;
    vec2 d=q-px; float w=exp(-dot(d,d)*2.2); s+=k*w; ws+=w; near=max(near,exp(-dot(d,d)*3.)); m1+=k; m2+=k*k; }
  s/=ws; m1/=9.; m2=sqrt(max(m2/9.-m1*m1,0.));
  vec3 h=texture(uHist,uv).rgb;
  float g=1.6+4.*(1.-uBlend); h=clamp(h,m1-m2*g-.004,m1+m2*g+.004);
  float b=clamp(uBlend*mix(.35,1.3,near),0.,1.);
  vec3 r=mix(h,s,b);
  // white, triangular noise of one step: ten bits then hold a smooth sky with no contours
  vec2 k=gl_FragCoord.xy+fract(uSeed*vec2(.754877,.569840))*517.; vec3 n=h3(k)-h3(k+113.7);
  oCol=vec4(r+n/1023.,1.); }
