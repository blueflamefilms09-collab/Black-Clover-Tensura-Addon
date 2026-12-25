#version 150

// The Gacha menu (client/gacha/menu/GachaInk): textures and vertex colours are already multiplied by their alpha. A vertex alpha near 0 with a bright colour is a light: it is added.
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    fragColor = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
}
