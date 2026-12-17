#version 150
#moj_import <fog.glsl>

in vec3 world;
in vec3 face;
in float distanceToEye;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

void main() {
    float phase = dot(world, vec3(0.77, 1.13, 0.51)) - GameTime * 1884.95559;
    vec3 hue = 0.5 + 0.5 * cos(phase + vec3(0.0, 2.1, 4.2));
    float pulse = pow(0.5 + 0.5 * cos(phase * 3.0), 12.0);
    vec3 color = (0.18 + 0.65 * hue);
    color += pulse * 0.34;
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
