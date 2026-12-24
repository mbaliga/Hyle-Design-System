#version 300 es
// Bakes the 256x256 tiling noise every world samples. Run once at start-up.
precision highp float;
uniform vec2 uRes; out vec4 oCol;
float h(vec2 p,float n){ p=mod(p,n); vec3 q=fract(vec3(p.xyx)*.1031+n*.013); q+=dot(q,q.yzx+33.33); return fract((q.x+q.y)*q.z); }
float v(vec2 p,float n){ vec2 i=floor(p),f=fract(p); f=f*f*f*(f*(f*6.-15.)+10.);
  return mix(mix(h(i,n),h(i+vec2(1,0),n),f.x),mix(h(i+vec2(0,1),n),h(i+vec2(1,1),n),f.x),f.y); }
float fb(vec2 u,float n){ float s=0.,a=.5; for(int i=0;i<6;i++){ s+=a*v(u*n,n); n*=2.; a*=.5; } return s; }
void main(){ vec2 u=gl_FragCoord.xy/uRes;
  float a=fb(u,4.), b=fb(u+.37,16.);
  float n=0.,am=.5; float fx=64.,fy=3.; for(int i=0;i<3;i++){ vec2 q=u*vec2(fx,fy); vec2 ii=floor(q),f=fract(q); f=f*f*(3.-2.*f);
    vec2 m=vec2(fx,fy); 
    float A=h(mod(ii,m)+7.,997.),B=h(mod(ii+vec2(1,0),m)+7.,997.),C=h(mod(ii+vec2(0,1),m)+7.,997.),D=h(mod(ii+vec2(1,1),m)+7.,997.);
    n+=am*mix(mix(A,B,f.x),mix(C,D,f.x),f.y); am*=.5; fx*=2.; fy*=2.; }
  oCol=vec4(a,b,n*1.1,h(gl_FragCoord.xy,256.)); }
