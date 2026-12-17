#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec3 Normal;
flat out vec3 partNormal;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform vec3 ChunkPosition;
uniform int FogShape;
uniform float GameTime;
uniform vec2 GalleryOptions;
uniform vec2 GalleryConnections;

flat out int preset;
flat out int neighbors;
out vec3 localPos;
out vec3 pigment;
out vec3 world;
out vec3 eye;
out float distanceToEye;

#moj_import <test:gallery.glsl>
#moj_import <kap_lib:shader_part.glsl>
flat out int partId;

void main() {
    world = Position + ChunkPosition;
    int material = int(UV0.x * 1048576.0);
    int vertex = int(UV0.y * 4096.0);
    int corner = (vertex >> 8) & 7;
    localPos = vec3(corner & 1, (corner >> 1) & 1, (corner >> 2) & 1);
    bool connect = GalleryConnections.x > 0.5;
    neighbors = (material >> (connect ? 8 : 14)) & 63;
    preset = material & 255;
    bool mixColors = connect && GalleryConnections.y > 0.5;
    pigment = paletteColor(mixColors ? (vertex & 255) : (1 << (preset % 8)));
    eye = Position + ChunkOffset;
    partId = 0;
    partNormal = Normal;
    if (preset >= 192) {
        partId = kapPartId(UV0.y);
        localPos = kapPartPosition(UV0.y);
        pigment = paletteColor(1 << (preset % 8));
        float t = GameTime * 1884.95559 * GalleryOptions.x;
        if (preset / 8 == 24) partNormal = orbitRotation(Normal, partId, t);
        vec3 moved = movePart(localPos, preset / 8, partId, t);
        eye += moved - localPos;
    } else if (isGel(preset) && (vertex & 2048) == 0)
        eye += GalleryOptions.y * motion(world, GameTime * 1884.95559 * GalleryOptions.x);
    gl_Position = ProjMat * ModelViewMat * vec4(eye, 1.0);
    distanceToEye = fog_distance(eye, FogShape);
}
