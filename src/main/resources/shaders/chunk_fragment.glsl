#version 330 core
out vec4 FragColor;

in vec2 TexCoord;
in float TexId;
in float Visibility;
in vec3 Normal;
in vec3 FragPos;
in float AO; 

uniform sampler2DArray uTextureArray;

const vec3 skyColor = vec3(0.5, 0.8, 1.0); 

void main() {
    vec4 texColor = texture(uTextureArray, vec3(TexCoord, TexId));
    if(texColor.a < 0.1) discard;

    vec3 norm = normalize(Normal);
    
    // Face Shading (Block Shadows)
    float faceShade = 1.0;
    if (norm.y > 0.5) {
        faceShade = 1.0; // Top
    } else if (norm.y < -0.5) {
        faceShade = 0.5; // Bottom
    } else if (abs(norm.z) > 0.5) {
        faceShade = 0.8; // North/South
    } else {
        faceShade = 0.6; // East/West
    }

    // Ambient Occlusion
    float aoFactor = mix(0.4, 1.0, AO); // 0.4 is darkest corner
    
    // Combine
    vec3 lighting = vec3(faceShade * aoFactor);
    vec3 finalColor = lighting * texColor.rgb;

    FragColor = mix(vec4(skyColor, 1.0), vec4(finalColor, texColor.a), Visibility);
}