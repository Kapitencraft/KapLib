package net.kapitencraft.kap_lib.shader;

import net.minecraft.client.renderer.block.model.BakedQuad;

/**
 * passes a rigid part id and the original model position to a block or item shader.
 * import {@code <kap_lib:shader_part.glsl>} and call {@code kapPartId(UV0.y)}
 * and {@code kapPartPosition(UV0.y)} in the vertex shader.
 */
public final class ShaderPartData {
    private ShaderPartData() {}

    /**
     * writes the part and position of each vertex into UV0
     *
     * @param quad source face with coordinates on the 0 to 16 model grid
     * @param part index shared by every face of this part, from 0 to 255
     * @param material value to pass through UV0.x
     * @return a copy with the payload in UV0 and vanilla tinting disabled
     */
    public static BakedQuad encode(BakedQuad quad, int part, float material) {
        if (part < 0 || part > 255) throw new IllegalArgumentException("invalid part index " + part);
        int[] data = quad.getVertices().clone();
        for (int i = 0; i < data.length; i += data.length / 4) {
            int payload = part << 15;
            for (int axis = 0; axis < 3; axis++) {
                float position = Float.intBitsToFloat(data[i + axis]) * 16;
                int grid = Math.round(position);
                if (grid < 0 || grid > 16 || !(Math.abs(position - grid) < 0.001f))
                    throw new IllegalArgumentException("expected a vertex on the 0 to 16 model grid");
                payload |= grid << (5 * axis);
            }
            data[i + 4] = Float.floatToRawIntBits(material);
            data[i + 5] = Float.floatToRawIntBits((payload + .5f) / 8388608f);
        }
        return new BakedQuad(data, -1, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }
}
