#version 150

// anime_multiverse: the picture in two colours (vfx/client/flow/ColourSwitch). Sampler0 = a copy of the frame.
uniform sampler2D Sampler0;
uniform vec3 DarkTone;
uniform vec3 LightTone;
uniform float Strength;

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    float lum = dot(texture(Sampler0, texCoord0).rgb, vec3(0.30, 0.55, 0.15));
    fragColor = vec4(mix(DarkTone, LightTone, smoothstep(0.32, 0.52, lum)), Strength);
}
