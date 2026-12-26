#version 150

// The picture is a height map (its alpha). The corner's alpha says how much of it is left: the rest is burnt away along the picture's own lines. Thin parts take a deeper colour, thick ones go white.
// The same sums stand in tools/followers/film/Film.java.
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float left = vertexColor.a, d = texture(Sampler0, texCoord0).a - (1.0 - left);
    if (d <= 0.0) discard;
    vec3 c = pow(max(vertexColor.rgb, vec3(0.02)), vec3(1.7 - 1.35 * min(d * 1.3, 1.0)));
    c = mix(c, vec3(1.0), smoothstep(0.62, 1.0, d) * 0.7 * max(vertexColor.r, max(vertexColor.g, vertexColor.b)));
    fragColor = vec4(c, smoothstep(0.0, 0.3, d) * min(1.0, 0.35 + left)) * ColorModulator;
}
