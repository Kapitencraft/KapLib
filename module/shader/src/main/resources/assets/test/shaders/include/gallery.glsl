vec3 paletteColor(int mask) {
    vec3 pigments[8] = vec3[8](
        vec3(0.02,0.84,0.76), vec3(1.0,0.26,0.04), vec3(0.61,0.17,1.0), vec3(0.2,0.64,1.0),
        vec3(0.33,0.89,0.14), vec3(1.0,0.13,0.46), vec3(1.0,0.73,0.08), vec3(0.68,0.72,0.83)
    );
    vec3 sum = vec3(0.0);
    float count = 0.0;
    for (int i = 0; i < 8; i++) {
        if ((mask & (1 << i)) != 0) {
            sum += pigments[i];
            count += 1.0;
        }
    }
    return sum / max(count, 1.0);
}

vec3 motion(vec3 p, float t) {
    vec3 wave = sin(p.yzx * 1.6 + p.zxy * 0.9 + t);
    return 0.085 * wave + 0.035 * cos(p.zxy * 2.7 - t * 2.0 + wave);
}

bool isGel(int id) {
    return id >= 128 && id < 152;
}

// Apply the same rotation to the cube positions and their face normals.
vec3 orbitRotation(vec3 p, int part, float t) {
    float angle = part == 0 ? -2.0*t : t;
    float c = cos(angle), s = sin(angle);
    p.xz = mat2(c, s, -s, c) * p.xz;
    p.yz = mat2(0.8, 0.6, -0.6, 0.8) * p.yz;
    return p;
}

vec3 movePart(vec3 position, int family, int part, float t) {
    vec3 p = position - 0.5;
    if (family == 24) {
        p = orbitRotation(p, part, t);
    } else {
        float h = 0.5 + 0.5*sin(t*2.0 + float(part)*1.7);
        p.y = (position.y - 0.0625) * (0.45 + 0.98*h) - 0.4375;
    }
    return p + 0.5;
}
