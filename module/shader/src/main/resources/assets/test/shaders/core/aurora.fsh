#version 150
#moj_import <fog.glsl>

in vec3 world;
flat in int connections;
in vec3 face;
in float distanceToEye;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

// Translucent: exercises blending and the back-to-front quad sort.
void main() {
    float time = GameTime * 1884.95559;
    float curtain = 0.5 + 0.5 * sin(dot(world.xz, vec2(2.1, 1.7)) + 1.4 * sin(world.y * 1.9 + time * 0.5));
    vec3 color = mix(vec3(0.10, 0.95, 0.55), vec3(0.58, 0.25, 0.98), 0.5 + 0.5 * sin(world.y * 1.2 - time * 0.25));
    // A connected curtain follows the field around corners instead of tracing cube edges.
    float rim = smoothstep(0.91, 1.0, curtain) * (connections == 0 ? 0.65 : 0.32);
    float alpha = mix(0.15 + 0.45 * curtain, 0.9, rim);
    color = color * (0.6 + 0.6 * curtain) + rim * 0.25;
    fragColor = linear_fog(vec4(color, alpha), distanceToEye, FogStart, FogEnd, FogColor);
}
