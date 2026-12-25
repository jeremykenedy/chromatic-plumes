precision highp float;
varying vec2 uv;
uniform sampler2D state,noiseTex;
uniform float time,density,dt;
const float zero=128./255.;
vec2 velocity(vec2 p){return (texture2D(state,p).rg-zero)*.62;}
vec2 field(vec2 p){
    vec2 f=fract(p);
    return texture2D(noiseTex,(floor(p)+f*f*(3.-2.*f)+.5)/512.).xy-.5;
}
// An advecting stream function adds eddies without compressing the dye.
vec2 eddy(vec2 p,float k,float t) {
    vec2 q=p*k+vec2(t,.3*t);
    vec2 s=sin(q),c=cos(q);
    return vec2(s.x*c.y,-c.x*s.y);
}
void main(){
    float t=time;
    vec2 p=uv;
    vec2 q=(p-vec2(.5,t*.113))*vec2(1.7778,1.);
    vec2 a=field(q*3.+vec2(t*.127,0.));
    vec2 b=field(q*8.+a*.7);
    vec2 w=velocity(p);
    vec2 back=p-velocity(p-w*dt*.5)*dt;
    vec4 old=texture2D(state,back);
    vec2 flow=eddy(q,9.,t*.57)*.114+eddy(q.yx,17.,-t*.8).yx*.08+
              eddy(q,31.,t*.92)*.044+eddy(q,67.,-t*1.37)*.028+
              eddy(q,127.,t*1.67)*.016;
    flow*=vec2(.49,.63);
    flow+=vec2((.5-p.x)*.13,.152);
    w=mix((old.xy-zero)*.62,flow,min(1.,dt*4.2));
    vec2 dye=old.ba;
    vec2 x=vec2(1./640.,0.),y=vec2(0.,1./360.);
    vec2 blurred=(texture2D(state,back+x).ba+texture2D(state,back-x).ba+
                  texture2D(state,back+y).ba+texture2D(state,back-y).ba)*.25;
    dye+=(dye-blurred)*.103;
    dye*=exp(-dt*.26);
    float offset=.19+.048*sin(t*.63);
    vec2 center=vec2(.50-offset,.50+offset)+.036*sin(t*vec2(1.58,1.02));
    vec2 band=p.x-center;
    vec2 width=vec2(.012+.007*density);
    vec2 source=exp(-pow(abs(band/width),vec2(2.)));
    source+=.50*exp(-pow(abs((band+.061*sin(t*vec2(1.32,1.73)+1.32))/(width*.57)),vec2(2.)));
    source*=exp(-pow(abs((p.y-.021)/.027),2.));
    dye+=source*dt*(4.+2.*sin(t*vec2(2.6,3.4)));
    if(dt==0.){
        vec2 striation=band+.18*a+.089*b+.057*sin(p.y*vec2(10.,9.)+vec2(0.,3.));
        dye=exp(-pow(abs(striation/.045),vec2(2.)))*(.72+.42*b)*(.96-p.y*.67);
        w=flow;
    }
    dye*=smoothstep(.0,.01,p.y)*smoothstep(.0,.036,min(p.x,1.-p.x));
    dye*=1.-smoothstep(.96,1.,p.y);
    vec2 jitter=texture2D(noiseTex,(gl_FragCoord.xy+floor(t*53.))/512.).ba-.5;
    gl_FragColor=vec4(clamp(w/.62+zero,.02,.98),clamp(dye+jitter*min(dye*125.,1.)/255.,0.,1.));
}
