#version 150
#moj_import <fog.glsl>

in vec3 world;
in vec4 tint;
in vec2 uv;
in float distanceToEye;
uniform sampler2D Sampler0;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;

// Cutout: exercises the block atlas, vertex colour, lightmap and discard.
void main() {
    vec4 texel = texture(Sampler0, uv);
    if (texel.a < 0.5) discard;
    float time = GameTime * 1884.95559;
    float flow = sin(world.x * 1.7 + time * 0.5) + sin(world.z * 2.3 - time * 0.25) + sin(world.y * 3.1 - time);
    float heat = smoothstep(0.2, 2.2, flow);
    vec3 glow = mix(vec3(0.9, 0.12, 0.02), vec3(1.0, 0.78, 0.25), heat) * heat;
    vec3 color = texel.rgb * tint.rgb + glow * (0.4 + texel.r);
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
