#version 330 core

in vec2 vTexCoord;
out vec4 FragColor;

uniform vec4 uColor;
uniform sampler2D uTexture;
uniform int uUseTexture;

void main() {
    if (uUseTexture == 1) {
        FragColor = texture(uTexture, vTexCoord) * uColor;
    } else {
        FragColor = uColor;
    }
}
