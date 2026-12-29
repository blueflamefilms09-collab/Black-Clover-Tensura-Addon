#version 150

// The picture is a height map (its alpha). The corner's alpha says how much of it is left: the rest is burnt away along the picture's own lines. Thin parts take a deeper colour, thick ones go white.
// The colours of the picture count only for firm bodies (all are white but magic_props).
// The same sums stand in tools/followers/film/Film.java.
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float Firm;
// light (blended ONE, 1 - alpha): how much of what is behind it gives way. 0 = pure light, for the night; more by day, or it would only turn the bright sky white. Below 0 = an ordinary see-through picture.
uniform float Cover;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 picture = texture(Sampler0, texCoord0);
    float left = vertexColor.a, high = picture.a, d = high - (1.0 - left);
    if (d <= 0.0) discard;
    if (Firm > 0.5) {
        fragColor = vec4(vertexColor.rgb * picture.rgb * (0.35 + 0.65 * high), 1.0) * ColorModulator;
        return;
    }
    vec3 c = pow(max(vertexColor.rgb, vec3(0.02)), vec3(1.7 - 1.35 * min(d * 1.3, 1.0)));
    c = mix(c, vec3(1.0), smoothstep(0.62, 1.0, d) * 0.7 * max(vertexColor.r, max(vertexColor.g, vertexColor.b)));
    float a = smoothstep(0.0, 0.3, d) * min(1.0, 0.35 + left);
    fragColor = (Cover < 0.0 ? vec4(c, a) : vec4(c * a, a * Cover)) * ColorModulator;
}
