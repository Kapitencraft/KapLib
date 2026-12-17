#version 150
#moj_import <fog.glsl>

in vec3 world;
flat in int preset;
flat in int partId;
flat in vec3 partNormal;
flat in int neighbors;
in vec3 localPos;
uniform vec3 GalleryEdges;
in vec3 pigment;
in vec3 eye;
uniform vec2 GalleryOptions;
in float distanceToEye;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
out vec4 fragColor;
#moj_import <test:advanced.glsl>

// Sample a volume rather than projecting a separate texture onto each face.
float field(int style, vec3 p, float t) {
    vec3 w = sin(p.yzx + cos(p.zxy + t));
    vec3 q = p + 0.65 * w;
    float g = dot(sin(q), cos(q.yzx));
    float radius = length(sin(p * 0.5));
    if (style == 0) return sin(p.y + w.x + w.z + t);
    if (style == 1) return sin(4.0 * q.x + 2.0 * g + sin(q.z * 3.0));
    if (style == 2) return 1.0 - 2.0 * smoothstep(0.0, 0.45, abs(g));
    if (style == 3) return cos(9.0 * radius - t + w.y);
    if (style == 4) {
        vec3 bars = abs(sin(p + t * 0.5));
        return 1.0 - 2.0 * smoothstep(0.0, 0.32, min(bars.x, min(bars.y, bars.z)));
    }
    if (style == 5) return cos(3.0 * g - 2.0 * t);
    if (style == 6) return sin(18.0 * length(sin(q * 0.45)) + g);
    if (style == 7) return sin(q.x) * cos(q.y + t) + sin(q.z) * sin(q.y + t);
    if (style == 8) return sin(2.0 * p.z + p.y + 1.6 * sin(q.x + t));
    if (style == 9) return 1.0 - 2.0 * abs(sin(q.x + w.z) * cos(q.y - w.x) + 0.3 * sin(q.z));
    if (style == 10) return cos(7.0 * p.y + 2.0 * w.y + g);
    if (style == 11) return cos(5.0 * sin(q.x) * sin(q.z) + q.y + t);
    if (style == 12) return (sin(q.x + t) + cos(q.y - t) + sin(q.z + g)) * 0.5;
    if (style == 13) return cos(12.0 * length(sin(q.xz)) + q.y - t);
    if (style == 14) return 1.0 - 2.0 * smoothstep(0.0, 0.22, abs(sin(g * 4.0 + t)));
    return 1.0 - 2.0 * smoothstep(0.0, 0.28, abs(radius - 1.0 - 0.15 * sin(t)));
}

// Shade the displaced surface and sample several depths of the material.
vec3 gel(int style, float t) {
    vec3 n = normalize(cross(dFdx(eye), dFdy(eye)));
    vec3 view = normalize(-eye);
    float fresnel = pow(1.0 - clamp(dot(n, view), 0.0, 1.0), 3.0);
    vec3 ray = refract(-view, n, 0.73);
    vec3 light = normalize(vec3(0.45, 0.82, 0.38));
    float highlight = pow(max(dot(reflect(-light, n), view), 0.0), 36.0);
    vec3 color = pigment * (0.14 + 0.21 * max(dot(n, light), 0.0));
    for (int i = 0; i < 6; i++) {
        float depth = (float(i) + 0.5) / 6.0;
        vec3 p = (world + ray * depth * 0.72) * 3.0;
        float density;
        if (style == 16) {
            vec3 cells = sin(p + 0.65 * cos(p.yzx + t));
            density = 1.0 - smoothstep(0.05, 0.28, abs(length(cells) - 0.84));
        } else if (style == 17) {
            float rings = length(sin(p.xz * 0.55)) * 12.0 + p.y - 2.0 * t;
            density = pow(0.5 + 0.5 * cos(rings + sin(p.y + t)), 4.0);
        } else {
            vec2 spin = sin(p.xz + 0.4 * cos(p.y + t));
            float angle = atan(spin.y, spin.x + 0.00001);
            density = pow(0.5 + 0.5 * sin(4.0 * angle + 7.0 * length(spin) + p.y - t), 3.0);
        }
        color += mix(pigment, pigment.gbr, depth * 0.5) * density * (0.38 - 0.22 * depth);
    }
    return color + fresnel * (0.25 + 0.5 * pigment) + 0.8 * highlight;
}

vec3 pattern(vec3 p, float t) {
    float light = smoothstep(-1.0, 1.0, field(preset / 8, p, t));
    vec3 ink = vec3(0.012,0.015,0.04) + pigment.brg * 0.09;
    return mix(mix(ink, pigment, light), vec3(1.0), 0.56 * pow(light, 8.0));
}

vec3 filteredPattern(float t) {
    vec3 p = world * 1.65;
    vec3 dx = dFdx(p);
    vec3 dy = dFdy(p);
    if (GalleryEdges.z < 0.5 || max(length(dx), length(dy)) < 0.012)
        return pattern(p, t);
    vec3 a = 0.375 * dx + 0.125 * dy;
    vec3 b = 0.375 * dy - 0.125 * dx;
    return 0.25 * (pattern(p + a, t) + pattern(p - a, t)
                 + pattern(p + b, t) + pattern(p - b, t));
}

void main() {
    float t = GameTime * 1884.95559 * GalleryOptions.x;


    // Only the two varying coordinates measure distance to the edges of this face.
    vec3 dx = dFdx(localPos);
    vec3 dy = dFdy(localPos);
    vec3 normal = normalize(cross(dx, dy));
    int family = preset / 8;
    vec3 color;
    if (family >= 24) {
        vec3 surface = dot(partNormal, partNormal) > 0.5 ? normalize(partNormal) : normal;
        float diffuse = 0.46 + 0.54 * max(0.0, dot(surface, normalize(vec3(0.4, 0.9, 0.6))));
        float pulse = 0.5 + 0.5 * sin(2.0*t + float(partId)*1.7);
        if (family == 24) {
            color = partId == 0 ? pigment + 0.6*pulse : mix(pigment, pigment.brg, pulse);
            color *= diffuse + 0.35;
        } else {
            // Caps lie exactly on an integer stripe boundary. Only groove the pillar sides.
            float phase = localPos.y * 16.0;
            float footprint = max(fwidth(phase), 0.04);
            float seam = abs(fract(phase + 0.5) - 0.5);
            float bars = smoothstep(0.06 - footprint * 0.5, 0.06 + footprint * 0.5, seam);
            bars = mix(bars, 0.88, smoothstep(0.25, 1.0, footprint));
            if (abs(surface.y) > 0.5) bars = 1.0;
            color = mix(pigment, vec3(1.0), pulse * 0.6) * diffuse * (0.45 + bars);
        }
        fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
        return;
    }
    if (family == 19) color = singularity(world, normal, t);
    else if (family == 20) color = tesla(world, t);
    else if (family == 21) color = kaleidoscope(world, normal, t);
    else if (family == 22) color = crystal(world, normal, normalize(eye), t);
    else if (family == 23) color = watcher(world, normal, t);
    else if (family >= 16) color = gel(family, t);
    else color = filteredPattern(t);
    float shade = dot(abs(normal), vec3(0.68, 1.0, 0.83));
    color *= mix(1.0, shade, GalleryEdges.y);
    color += GalleryEdges.y * max(normal.y, 0.0) * vec3(0.045, 0.05, 0.06);

    if (GalleryEdges.x > 0.0) {
        vec3 footprint = max(sqrt(dx * dx + dy * dy), vec3(0.000001));
        vec3 low = localPos / footprint;
        vec3 high = (1.0 - localPos) / footprint;
        for (int i = 0; i < 3; i++) {
            if (abs(normal[i]) > 0.5 || (neighbors & (1 << (2*i))) != 0) low[i] = 100.0;
            if (abs(normal[i]) > 0.5 || (neighbors & (2 << (2*i))) != 0) high[i] = 100.0;
        }
        vec3 edge = min(low, high);
        float pixels = min(edge.x, min(edge.y, edge.z));
        float coverage = 1.0 - smoothstep(GalleryEdges.x - 0.5, GalleryEdges.x + 0.5, pixels);
        color = mix(color, 0.12 + 0.26 * pigment, coverage * 0.65);
    }
    fragColor = linear_fog(vec4(color, 1.0), distanceToEye, FogStart, FogEnd, FogColor);
}
