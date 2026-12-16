#version 150
#moj_import <fog.glsl>

in vec3 world;
in vec3 eye;
in float distanceToEye;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

void main() {
    // The displaced surface has no matching vertex normal, so take it from the screen-space slope.
    vec3 normal = normalize(cross(dFdx(eye), dFdy(eye)));
    vec3 view = normalize(-eye);
    vec3 sun = normalize(vec3(0.4, 0.9, 0.3));
    float diffuse = 0.55 + 0.45 * max(dot(normal, sun), 0.0);
    float shine = pow(max(dot(normal, normalize(sun + view)), 0.0), 24.0);
    float rim = pow(1.0 - max(dot(normal, view), 0.0), 3.0);
    vec3 color = mix(vec3(0.95, 0.25, 0.55), vec3(1.0, 0.6, 0.35), 0.5 + 0.5 * sin(world.y * 1.6));
    color = color * diffuse + shine * 0.6 + rim * vec3(0.5, 0.3, 0.6);
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
