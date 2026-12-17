package net.kapitencraft.kap_lib.shader.test;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kapitencraft.kap_lib.shader.ShaderPartData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * shares the palette mask at each cube corner across all touching blocks of the same pattern.
 * inventory models also store local coordinates since the item renderer transforms vertices on the CPU.
 */
final class GalleryModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Connections> CONNECTIONS = new ModelProperty<>();
    /**
     * pseudo preset of the jelly block, which only needs to know its pinned corners
     */
    static final int JELLY = -2;

    /**
     * @param neighbors the joined sides. bits 0 to 5 match the pattern, bits 6 to 11 the exact preset
     * @param colors    the palette mask of each corner, or null if no other palette touches the block
     * @param pinned    the corners touching a block that does not move
     */
    private record Connections(int neighbors, int[] colors, int pinned) {}

    /**
     * @return whether the given preset deforms its surface
     */
    private static boolean gel(int id) {
        return id >= 128 && id < 152;
    }

    /**
     * a vertex belongs to up to eight cubes. every cube sharing it must agree on its motion
     * @return a mask of all corners touched by the neighbor at the given offset
     */
    private static int touchingCorners(int x, int y, int z) {
        int corners = 0;
        for (int corner = 0; corner < 8; corner++) {
            if (touches(x, corner, 1) && touches(y, corner, 2) && touches(z, corner, 4))
                corners |= 1 << corner;
        }
        return corners;
    }

    private final ConcurrentHashMap<BakedQuad, BakedQuad> faces = new ConcurrentHashMap<>();
    private final int preset;
    private final RenderType preview;

    /**
     * @param model   the model to wrap
     * @param preset  the gallery preset id, {@link #JELLY}, or -1 for the other test blocks
     * @param preview the render type of the item form, or null for placed blocks
     */
    GalleryModel(BakedModel model, int preset, @Nullable RenderType preview) {
        super(model);
        this.preset = preset;
        this.preview = preview;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        ModelData base = super.getModelData(level, pos, state, data);
        if (preset >= 192) return base;
        // Store both join masks so changing the settings only updates uniforms.
        int neighbors = 0;
        int pinned = 0;
        int[] colors = null;
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
                    if (distance == 0) continue;
                    var adjacent = level.getBlockState(pos.offset(x, y, z));
                    if (adjacent.isAir()) continue;
                    int other = ShaderTestBlocks.PRESETS.getOrDefault(adjacent.getBlock(), -1);
                    if (preset == JELLY) {
                        if (!adjacent.is(state.getBlock())) pinned |= touchingCorners(x, y, z);
                        continue;
                    }
                    if (gel(preset) && !gel(other)) pinned |= touchingCorners(x, y, z);
                    if (other < 0 || other / 8 != preset / 8) continue;
                    // Pair the negative and positive sides of X, Y and Z in successive bits.
                    if (distance == 1) {
                        int side = x != 0 ? (x < 0 ? 1 : 2) : y != 0 ? (y < 0 ? 4 : 8) : (z < 0 ? 16 : 32);
                        neighbors |= side;
                        if (other == preset) neighbors |= side << 6;
                    }
                    if (other == preset) continue;
                    if (colors == null) colors = new int[8];
                    for (int corner = 0; corner < 8; corner++) {
                        if (touches(x, corner, 1) && touches(y, corner, 2) && touches(z, corner, 4))
                            colors[corner] |= 1 << (other % 8);
                    }
                }
            }
        }
        return colors == null && neighbors == 0 && pinned == 0 ? base
                : base.derive().with(CONNECTIONS, new Connections(neighbors, colors, pinned)).build();
    }

    /**
     * @return whether a neighbor at the given offset touches the corner on the axis of the given bit
     */
    private static boolean touches(int offset, int corner, int bit) {
        return offset == 0 || (offset > 0) == ((corner & bit) != 0);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean left) {
        BakedModel transformed = super.applyTransform(context, pose, left);
        return preview == null ? transformed : this;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return preview == null ? super.getRenderPasses(stack, fabulous) : List.of(this);
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
        return preview == null ? super.getRenderTypes(stack, fabulous) : List.of(preview);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return encode(super.getQuads(state, side, random), null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource random, ModelData data, @Nullable RenderType layer) {
        return encode(super.getQuads(state, side, random, data, layer), data.get(CONNECTIONS));
    }

    private List<BakedQuad> encode(List<BakedQuad> quads, Connections links) {
        if (quads.isEmpty()) return quads;
        return quads.stream().map(q -> links == null
                ? faces.computeIfAbsent(q, face -> encode(face, null)) : encode(q, links)).toList();
    }

    /**
     * packs the preset, joined sides, palettes and corners into UV0
     */
    private BakedQuad encode(BakedQuad quad, Connections links) {
        if (preset >= 192) {
            float material = (preset + .5f) / (preview == null ? 1048576f : 256f);
            return ShaderPartData.encode(quad, quad.getTintIndex(), material);
        }
        int[] colors = links == null ? null : links.colors();
        int neighbors = links == null ? 0 : links.neighbors();
        int[] vertices = quad.getVertices().clone();
        for (int i = 0; i < vertices.length; i += vertices.length / 4) {
            int corner = 0;
            for (int axis = 0; axis < 3; axis++)
                if (Float.intBitsToFloat(vertices[i + axis]) > .5f) corner |= 1 << axis;
            boolean pinned = links != null && (links.pinned() & (1 << corner)) != 0;
            if (preset == JELLY) {
                vertices[i + 5] = Float.floatToRawIntBits(pinned ? 0f : 1f);
            } else if (preset >= 0) {
                int mask = (1 << (preset % 8)) | (colors == null ? 0 : colors[corner]);
                if (preview == null) {
                    // UV.x packs the preset (8 bits), matching pattern (6) and identical preset (6).
                    vertices[i + 4] = Float.floatToRawIntBits((preset + 256 * neighbors + .5f) / 1048576f);
                    // UV.y carries the palette, corner and contact flag.
                    int vertex = mask | (corner << 8) | (pinned ? 2048 : 0);
                    vertices[i + 5] = Float.floatToRawIntBits((vertex + .5f) / 4096f);
                } else {
                    vertices[i + 4] = Float.floatToRawIntBits((preset + .5f) / 256f);
                    vertices[i + 5] = 0;
                }
            }
            if (preview != null)
                vertices[i + 5] = Float.floatToRawIntBits(corner + Float.intBitsToFloat(vertices[i + 5]));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                quad.isShade(), quad.hasAmbientOcclusion());
    }
}
