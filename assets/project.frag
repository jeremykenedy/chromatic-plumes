precision highp float;
varying vec2 uv;
uniform sampler2D state;
const vec2 x=vec2(1./640.,0.),y=vec2(0.,1./360.);
float divergence(vec2 p){
    return (texture2D(state,p+x).x-texture2D(state,p-x).x)*320.
          +(texture2D(state,p+y).y-texture2D(state,p-y).y)*180.;
}
void main(){
    vec4 s=texture2D(state,uv);
    vec2 gradient=vec2((divergence(uv+x)-divergence(uv-x))*320.,
                       (divergence(uv+y)-divergence(uv-y))*180.);
    gl_FragColor=vec4(s.xy+gradient*(.74/(640.*640.+360.*360.)),s.ba);
}
