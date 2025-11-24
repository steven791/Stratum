#version 330 core
layout (location = 0) in vec3 aPos;
layout (location = 1) in vec2 aTexCoord;
layout (location = 2) in float aTexId;
layout (location = 3) in vec3 aNormal;
layout (location = 4) in float aAO; 

out vec2 TexCoord;
out float TexId;
out float Visibility;
out vec3 Normal;
out vec3 FragPos;
out float AO;

uniform mat4 model;
uniform mat4 view;
uniform mat4 projection;
uniform float uFogDistance;

void main() {
    vec4 worldPos = model * vec4(aPos, 1.0);
    vec4 positionRelativeToCam = view * worldPos;
    gl_Position = projection * positionRelativeToCam;
    
    TexCoord = aTexCoord;
    TexId = aTexId;
    Normal = mat3(transpose(inverse(model))) * aNormal;
    FragPos = vec3(worldPos);
    AO = aAO; 

    // Fog
    float distance = length(positionRelativeToCam.xyz);
    float fogEnd = uFogDistance - 8.0; 
    float fogStart = uFogDistance / 2.0; 
    Visibility = (fogEnd - distance) / (fogEnd - fogStart);
    Visibility = clamp(Visibility, 0.0, 1.0);
}