#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform vec3 ChunkPosition;
uniform float GameTime;
uniform int FogShape;

out vec3 world;
out vec3 eye;
out float distanceToEye;

// Displaces vertices by world position, so a wrong ChunkPosition tears the mesh at section borders.
void main() {
    float time = GameTime * 1884.95559;
    world = Position + ChunkPosition;
    vec3 wobble = 0.1 * sin(world.yzx * vec3(2.3, 1.9, 2.7) + world.zxy * 1.3 + time * vec3(1.0, 0.5, 1.0));
    eye = Position + ChunkOffset + wobble * UV0.y;
    gl_Position = ProjMat * ModelViewMat * vec4(eye, 1.0);
    distanceToEye = fog_distance(eye, FogShape);
}
