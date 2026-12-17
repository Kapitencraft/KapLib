#version 150
#moj_import <fog.glsl>
#moj_import <kap_lib:noise2d.glsl>

in vec3 world;
in float distanceToEye;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

// Draws the 2D noise as a contour map on the plane of each face.
void main() {
    // Item previews have no face normal, so take it from the screen-space slope.
    vec3 normal = abs(cross(dFdx(world), dFdy(world)));
    vec2 plane = normal.y > max(normal.x, normal.z) ? world.xz : normal.x > normal.z ? world.zy : world.xy;
    // The noise repeats every 289 units, which keeps the drift seamless when the day wraps.
    float drift = GameTime * 289.0;
    float field = cnoise(plane * 1.2 + vec2(drift, 0.0)) + 0.45 * cnoise(plane * 2.4 - vec2(0.0, drift));
    float height = clamp(0.5 + 0.6 * field, 0.0, 1.0);

    float level = height * 9.0;
    float band = floor(level) / 9.0;
    vec3 color = mix(vec3(0.06, 0.16, 0.38), vec3(0.16, 0.60, 0.45), smoothstep(0.1, 0.5, band));
    color = mix(color, vec3(0.98, 0.80, 0.42), smoothstep(0.5, 0.9, band));
    float line = abs(fract(level - 0.5) - 0.5) / max(fwidth(level), 0.0001);
    color *= mix(0.45, 1.0, smoothstep(0.5, 1.5, line));
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
