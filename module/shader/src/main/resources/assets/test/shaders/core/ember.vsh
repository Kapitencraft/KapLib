#version 150
#moj_import <fog.glsl>
#moj_import <light.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform vec3 ChunkPosition;
uniform int FogShape;

out vec3 world;
out vec4 tint;
out vec2 uv;
out float distanceToEye;

void main() {
    vec3 relative = Position + ChunkOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(relative, 1.0);
    distanceToEye = fog_distance(relative, FogShape);
    world = Position + ChunkPosition;
    tint = Color * minecraft_sample_lightmap(Sampler2, UV2);
    uv = UV0;
}
