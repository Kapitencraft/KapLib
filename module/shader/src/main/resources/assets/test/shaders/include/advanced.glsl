// Each family controls spatial frequency, playback rate and two material properties.
uniform vec4 SingularityParams;
uniform vec4 TeslaParams;
uniform vec4 KaleidoscopeParams;
uniform vec4 CrystalParams;
uniform vec4 WatcherParams;

const float TAU = 6.28318530718;

mat2 turn(float a) {
    float c = cos(a), s = sin(a);
    return mat2(c, s, -s, c);
}

// Center one portal per block at the default scale. Use the undeformed face so
// displacement cannot flip the projection halfway through a wave.
vec2 portal(vec3 p, vec3 n, float scale) {
    vec2 plane = abs(n.x) > 0.5 ? p.zy : abs(n.y) > 0.5 ? p.xz : p.xy;
    return 2.0 * fract((plane - 0.5) * scale + 0.5) - 1.0;
}

float spark(vec2 p) {
    vec2 cell = floor(p);
    float h = fract(sin(dot(mod(cell, 251.0), vec2(43.7, 17.13))) * 17243.0);
    vec2 delta = fract(p) - 0.5;
    return smoothstep(0.92, 1.0, h) * exp(-85.0 * dot(delta, delta));
}

vec3 singularity(vec3 p, vec3 n, float time) {
    vec4 cfg = SingularityParams;
    float t = time * cfg.y;
    vec2 q = turn(0.35) * portal(p, n, cfg.x);
    float r = length(q);
    vec2 bent = q * (1.0 - cfg.z * 0.105 / (0.035 + r*r));
    vec3 stars = vec3(0.6,0.78,1.0) * spark(bent * 18.0 + 0.25 * vec2(cos(t), sin(t)));
    vec2 disk = vec2(q.x, q.y / cfg.w);
    float radius = length(disk);
    float a = atan(disk.y, disk.x + 0.00001);
    float plasma = 0.68 + 0.32 * sin(7.0*a + 29.0*radius - 3.0*t + sin(3.0*a - t));
    float ring = exp(-18.0 * pow(abs(radius - 0.55), 2.0)) * plasma;
    float halo = exp(-42.0 * abs(r - 0.32));
    vec3 c = stars + ring * mix(pigment, vec3(1.0), plasma * 0.58) * (1.1 + q.x);
    c *= smoothstep(0.27, 0.33, r);
    return (c + halo * (pigment + 0.55)) * (1.0 - smoothstep(0.83, 1.0, r));
}

// A continuous path through the volume with progressively smaller branches.
vec3 tesla(vec3 p, float time) {
    vec4 cfg = TeslaParams;
    float t = time * cfg.y;
    p *= cfg.x;
    vec2 plane = vec2(p.x + p.z, p.y + p.z);
    float energy = 0.0;
    for (int i = 0; i < 8; i++) {
        if (i >= int(cfg.z)) break;
        float seed = float(i) * 2.39996;
        vec2 q = turn(seed) * plane;
        float phase = q.y * 5.0 + seed + 2.0*t;
        float drift = sin(phase + sin(phase * 2.0 - t)) + 0.32*sin(phase*5.0 + 3.0*t)
                    + 0.13*sin(phase*13.0 + seed - 4.0*t);
        float x = fract(q.x + 0.18*cfg.w*drift + seed) - 0.5;
        float fork = fract(q.y * 2.0 + seed - t / TAU);
        float d = min(abs(x), abs(x + fork * 0.28 * sin(phase)) + fork * 0.032);
        energy += (0.72 + 0.28*cos(seed + 3.0*t)) * (exp(-130.0*d) + 0.22*exp(-21.0*d));
    }
    return pigment * (0.045 + energy) + vec3(smoothstep(0.55, 1.45, energy));
}

vec3 kaleidoscope(vec3 p, vec3 n, float time) {
    vec4 cfg = KaleidoscopeParams;
    float t = time * cfg.y;
    vec2 q = portal(p, n, cfg.x);
    float r = max(length(q), 0.002);
    float depth = -log(r);
    float sector = TAU / cfg.z;
    float a = atan(q.y, q.x + 0.00001) + cfg.w * depth + t;
    float fold = abs(mod(a + sector*0.5, sector) - sector*0.5) / sector;
    vec2 tile = vec2(fold*2.0, fract(depth*2.0 + t / TAU));
    float diamond = abs(dot(abs(tile - 0.5), vec2(1.0)) - 0.34);
    vec3 glass = mix(pigment, pigment.zxy, 0.5 + 0.5*cos(depth*8.0 + t + fold*6.0));
    return (glass * (0.18 + 0.75*tile.y) + (0.45 + glass)*exp(-40.0*diamond))
         * smoothstep(0.01, 0.09, r) * (1.0 - smoothstep(0.83, 1.0, r));
}

vec3 crystal(vec3 p, vec3 n, vec3 ray, float time) {
    vec4 cfg = CrystalParams;
    float t = time * cfg.y;
    vec3 dir = refract(ray, faceforward(n, ray, n), cfg.z);
    vec3 c = pigment * 0.045;
    float depth = 0.0;
    for (int i = 0; i < 14; i++) {
        vec3 q = (p + dir * depth) * cfg.x;
        q.xz = turn(0.28*sin(t)) * q.xz;
        q = abs(fract(q + vec3(0.0, t/TAU, 0.0)) - 0.5);
        float shell = abs(q.x + q.y + q.z - 0.53) * 0.57735;
        float d = shell - 0.28 * cfg.w;
        float glitter = exp(-55.0 * abs(d));
        c += mix(pigment, pigment.bgr, q.y * 1.7) * (0.08 + 0.25 * glitter) * exp(-depth*1.6);
        if (d < 0.002) {
            c += (0.18 + pigment) * (0.3 + 1.8 * max(q.x, q.z)) * exp(-depth);
            break;
        }
        depth += max(d, 0.004) / cfg.x;
    }
    return c;
}

vec3 watcher(vec3 p, vec3 n, float time) {
    vec4 cfg = WatcherParams;
    float t = time * cfg.y;
    vec2 q = portal(p, n, cfg.x);
    float blink = pow(max(cos(t), 0.0), 48.0);
    float lid = 0.59*(1.0 - q.x*q.x)*(1.0 - blink) - abs(q.y);
    vec2 iris = q - cfg.w*vec2(0.34*sin(t + sin(2.0*t)), 0.17*cos(3.0*t));
    float r = length(iris) * 2.25;
    float a = atan(iris.y, iris.x + 0.00001);
    float fibers = 0.6 + 0.25*sin(71.0*a + 4.0*r + sin(23.0*a)) + 0.15*cos(113.0*a - r*7.0);
    float pupil = cfg.z * (1.0 + 0.13*sin(2.0*t));
    vec3 c = pigment * fibers * (0.55 + 1.2*r) + 0.17*exp(-22.0*abs(r-pupil));
    c *= smoothstep(pupil, pupil+0.035, r) * (1.0 - smoothstep(0.83, 1.0, r));
    c += vec3(0.75,0.82,0.9) * smoothstep(0.97, 1.04, r) * smoothstep(0.0, 0.32, lid);
    c += vec3(0.95) * (1.0 - smoothstep(0.04, 0.075, length(iris - vec2(-0.12,0.17))));
    return c * smoothstep(0.0, 0.032, lid) + pigment * 0.24 * exp(-42.0 * abs(lid));
}
