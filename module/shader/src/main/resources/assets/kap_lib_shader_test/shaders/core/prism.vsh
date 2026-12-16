#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec3 Normal;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform vec3 ChunkPosition;
uniform int FogShape;

out vec3 world;
out vec3 face;
out float distanceToEye;

void main() {
    vec3 relative = Position + ChunkOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(relative, 1.0);
    distanceToEye = fog_distance(relative, FogShape);
    world = Position + ChunkPosition;
    face = abs(Normal);
}
