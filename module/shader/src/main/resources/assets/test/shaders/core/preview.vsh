#version 150
#moj_import <test:gallery.glsl>
#moj_import <kap_lib:shader_part.glsl>
flat out int partId;
flat out vec3 partNormal;

in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int PreviewKind;
uniform float GameTime;
uniform vec2 GalleryOptions;

flat out int preset;
flat out int neighbors;
out vec3 localPos;
flat out int connections;
out vec3 pigment;
out vec3 world;
out vec3 eye;
out vec3 face;
out vec4 tint;
out vec2 uv;
out float distanceToEye;

void main() {
    int corner = int(floor(UV0.y));
    world = vec3(corner & 1, (corner >> 1) & 1, (corner >> 2) & 1);
    localPos = world;
    neighbors = 0;
    uv = vec2(UV0.x, fract(UV0.y));
    preset = clamp(int(uv.x * 256.0), 0, 255);
    pigment = paletteColor(1 << (preset % 8));
    float t = GameTime * 1884.95559;
    vec3 offset = vec3(0.0);
    if (PreviewKind == 1)
        offset = 0.1 * sin(world.yzx * vec3(2.3, 1.9, 2.7) + world.zxy * 1.3 + t * vec3(1.0, 0.5, 1.0));
    partId = 0;
    // Item normals have already been transformed. Use the local face in the fragment shader.
    partNormal = vec3(0.0);
    if (PreviewKind == 2 && preset >= 192) {
        partId = kapPartId(UV0.y);
        localPos = kapPartPosition(UV0.y);
        world = localPos;
    }
    if (PreviewKind == 2 && isGel(preset))
        offset = GalleryOptions.y * motion(world, t * GalleryOptions.x);
    eye = world + offset - vec3(2.0, 2.0, 3.0);
    float scale = ProjMat[3][3] == 1.0 ? 6.0 : 0.25;
    gl_Position = ProjMat * ModelViewMat * vec4(Position + scale * offset, 1.0);
    connections = 0;
    face = vec3(0.0);
    tint = vec4(1.0);
    distanceToEye = 0.0;
}
