#version 150
#moj_import <fog.glsl>
#moj_import <kap_lib:noise3d.glsl>

in vec3 world;
in float distanceToEye;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

// Exercises the core noise library. The lattice repeats every 289 units, so whole multiples
// of 289 per GameTime cycle keep the drift seamless when the day wraps.
void main() {
    float drift = GameTime * 289.0;
    vec3 rising = vec3(0.0, drift, 0.0);
    float warp = cnoise(world * 0.8 + rising);
    vec3 point = world * 1.6 + warp * 0.7;
    float field = cnoise(point - rising)
            + 0.5 * cnoise(point * 2.0 + rising * 2.0)
            + 0.25 * cnoise(point * 4.0 - rising * 3.0);
    float height = clamp(0.5 + 0.55 * field, 0.0, 1.0);
    vec3 color = mix(vec3(0.03, 0.05, 0.16), vec3(0.08, 0.42, 0.58), smoothstep(0.1, 0.55, height));
    color = mix(color, vec3(0.95, 0.88, 0.70), smoothstep(0.55, 0.95, height));
    // Bright veins follow the zero crossings of the field.
    float vein = 1.0 - smoothstep(0.0, 0.09, abs(field));
    color += vein * vec3(0.15, 0.50, 0.45);
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
