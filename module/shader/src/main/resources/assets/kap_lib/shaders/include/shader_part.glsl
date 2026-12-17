// Vertex payload written by ShaderPartData.encode. Decode before interpolation.
int kapPartId(float v) {
    return int(v * 8388608.0) >> 15;
}

vec3 kapPartPosition(float v) {
    int bits = int(v * 8388608.0);
    return vec3(bits & 31, (bits >> 5) & 31, (bits >> 10) & 31) / 16.0;
}
