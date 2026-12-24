#version 300 es
// Last step, at the panel's own resolution: tone, vignette, icon shade and fine grain.
precision highp float;
uniform sampler2D uTex; uniform vec2 uRes; uniform float uSeed,uGrain,uDim,uExp,uFade;
out vec4 oCol;
float h21(vec2 p){ vec3 q=fract(vec3(p.xyx)*.1031); q+=dot(q,q.yzx+33.33); return fract((q.x+q.y)*q.z); }
void main(){
  vec2 uv=gl_FragCoord.xy/uRes;
  vec3 c=texture(uTex,uv).rgb; c=c*c*16.*uExp;
  // filmic shoulder with the hue held, so bright light stays its own colour
  float l=max(c.r,max(c.g,c.b)); float k=l*(1.+l*.16)/(1.+l*.95); c*=k/max(l,1e-4);
  c=mix(c,vec3(dot(c,vec3(.3,.55,.15))),smoothstep(.75,1.25,k)*.5);
  vec2 q=uv-.5; c*=1.-dot(q,q)*.75;
  c*=1.-uDim*(.42+.2*smoothstep(.28,.0,uv.y));
  c=mix(c*12.92,1.055*pow(max(c,1e-5),vec3(1./2.4))-.055,step(.0031308,c));
  c=mix(c,c*c*(3.-2.*c),.55);
  vec2 f=gl_FragCoord.xy+vec2(uSeed*37.,uSeed*17.);
  float g=h21(f)+h21(f+71.7)-1.;
  c+=g*(uGrain*(.35+.65*(1.-c))+1./255.);
  oCol=vec4(clamp(c,0.,1.)*uFade,1.); }
