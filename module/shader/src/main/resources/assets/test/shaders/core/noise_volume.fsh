#version 150
#moj_import <fog.glsl>
#moj_import <kap_lib:noise3d.glsl>

in vec3 world;
in float distanceToEye;
uniform float GameTime;
uniform vec3 CameraPosition;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

const int STEPS = 16;
const float STEP_SIZE = 0.12;

// Marches through the noise behind the face, so the clouds have real depth and parallax.
void main() {
    vec3 ray = normalize(world - CameraPosition);
    // The noise repeats every 289 units, which keeps the drift seamless when the day wraps.
    vec3 drift = vec3(0.0, GameTime * 289.0, 0.0);
    vec3 color = vec3(0.0);
    float visible = 1.0;
    for (int i = 0; i < STEPS && visible > 0.03; i++) {
        float depth = (float(i) + 0.5) * STEP_SIZE;
        vec3 point = (world + ray * depth) * 2.0;
        float field = cnoise(point - drift) + 0.4 * cnoise(point * 2.5 + drift);
        float density = smoothstep(0.05, 0.6, field);
        float absorbed = 1.0 - exp(-density * STEP_SIZE * 9.0);
        vec3 cloud = mix(vec3(0.20, 0.75, 0.95), vec3(0.95, 0.40, 0.85), clamp(field, 0.0, 1.0));
        color += visible * absorbed * cloud * exp(-depth * 0.7) * 1.3;
        visible *= 1.0 - absorbed;
    }
    color += visible * vec3(0.02, 0.02, 0.07);
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
