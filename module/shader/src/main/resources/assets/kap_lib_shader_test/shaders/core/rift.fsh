#version 150
#moj_import <fog.glsl>

in vec3 world;
in vec3 face;
in float distanceToEye;
uniform float GameTime;
uniform vec3 CameraPosition;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

float random(vec2 cell) {
    return fract(sin(dot(mod(cell, 289.0), vec2(12.9898, 78.233))) * 43758.5453);
}

// Star planes sit behind the face, so their parallax is only right if CameraPosition matches the real camera.
void main() {
    vec3 ray = normalize(world - CameraPosition);
    float facing = max(dot(abs(ray), face), 0.05);
    float time = GameTime * 1884.95559;
    vec3 color = vec3(0.015, 0.01, 0.05);
    for (int i = 1; i <= 5; i++) {
        float depth = float(i) * 0.6;
        vec3 hit = world + ray * depth / facing;
        vec2 plane = face.x > 0.5 ? hit.yz : face.y > 0.5 ? hit.xz : hit.xy;
        float cloud = 0.5 + 0.5 * sin(plane.x * 1.1 + 1.7 * sin(plane.y * 0.9 + depth));
        color += vec3(0.10, 0.03, 0.20) * cloud * cloud / float(i);
        vec2 grid = plane * 3.0 + float(i) * 17.0;
        vec2 cell = floor(grid);
        float seed = random(cell);
        vec2 center = 0.25 + 0.5 * vec2(random(cell + 31.0), random(cell + 67.0));
        float star = smoothstep(0.17, 0.0, length(fract(grid) - center)) * step(0.55, seed);
        float twinkle = 0.65 + 0.35 * sin(time + seed * 80.0);
        color += star * twinkle * mix(vec3(0.45, 0.75, 1.0), vec3(1.0, 0.6, 0.95), fract(seed * 7.0)) * 1.4 / (0.6 + depth * 0.4);
    }
    vec3 edge = abs(fract(world) - 0.5) * (1.0 - face);
    color += smoothstep(0.46, 0.5, max(edge.x, max(edge.y, edge.z))) * vec3(0.35, 0.1, 0.6);
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
