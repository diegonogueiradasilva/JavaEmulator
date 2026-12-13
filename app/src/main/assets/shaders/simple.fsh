precision mediump float;
uniform sampler2D sampler0;
uniform vec4 u_colorAdjust;
varying vec2 v_texcoord0;
void main() {
    vec4 c = texture2D(sampler0, v_texcoord0);
    float luma = dot(c.rgb, vec3(0.299, 0.587, 0.114));
    c.rgb = mix(vec3(luma), c.rgb, u_colorAdjust.x);
    c.rgb = (c.rgb - 0.5) * u_colorAdjust.y + 0.5 + u_colorAdjust.z;
    c.rgb = pow(clamp(c.rgb, 0.0, 1.0), vec3(u_colorAdjust.w));
    gl_FragColor = c;
}
