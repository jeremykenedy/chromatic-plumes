precision highp float;
varying vec2 uv;
uniform sampler2D state,noiseTex;
uniform float time,intensity,palette,density;
vec2 field(vec2 p){
    vec2 f=fract(p);
    return texture2D(noiseTex,(floor(p)+f*f*(3.-2.*f)+.5)/512.).xy-.5;
}
void main(){
    vec2 drift=texture2D(state,uv).rg-.502;
    vec2 adv=uv-vec2(.0,time*.133)-drift*.14;
    vec2 eddies=field(adv*6.);
    adv+=eddies*.082+field(adv*19.+eddies)*.021;
    vec2 p=uv+.031*field(adv*12.)+.009*field(adv*35.)+.003*field(adv*91.);
    vec2 dye=max(vec2(0.),texture2D(state,p).ba-.009);
    vec2 rear=texture2D(state,p+vec2(.036,.016)+.117*eddies).ba;
    vec2 mist=texture2D(state,p-vec2(.057,.02)-.18*eddies).ba;
    dye+=.31*rear+.16*mist;
    vec2 halo=texture2D(state,p+vec2(.006,-.011)).ba;
    float strands=length(dye-halo);
    float fringe=.5+.5*cos(27.*dot(dye,vec2(.91,.65))+3.6*eddies.x);
    float mass=dye.x+dye.y;
    vec2 shadow=texture2D(state,p+vec2(-.008,.021)).ba;
    float light=exp(-2.4*(shadow.x+shadow.y));
    float edge=max(0.,mass-shadow.x-shadow.y);
    vec3 cold=vec3(.012,.29,1.),hot=vec3(.95,.027,.37);
    if(palette>.5){cold=vec3(.02,.75,.51);hot=vec3(.66,.08,1.);}
    if(palette>1.5){cold=vec3(.20,.17,.97);hot=vec3(1.,.24,.02);}
    vec3 pigment=mix(cold,hot,dye.y/max(mass,.0001));
    float alpha=1.-exp(-mass*(2.8+density*.8));
    vec3 color=pigment*alpha*(.22+light*1.3);
    color+=sqrt(pigment)*(edge*.65+strands*.73)*alpha;
    color*=.85+.18*fringe;
    color+=sqrt(pigment)*alpha*light*(.12+.27*fringe*fringe);
    color+=vec3(.63,.87,1.)*pow(max(0.,mass),2.1)*light*.95;
    color*=intensity*smoothstep(.0,.065,uv.y)*(1.-smoothstep(.82,1.,uv.y));
    gl_FragColor=vec4(pow(1.-exp(-color*1.4),vec3(.87)),1.);
}
