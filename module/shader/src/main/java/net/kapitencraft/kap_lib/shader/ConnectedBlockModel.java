package net.kapitencraft.kap_lib.shader;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * connects full cube faces to neighboring blocks of the same type.
 * wrap the block model during {@link net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult}.
 * item models and calls without world data keep the original quads.
 */
public final class ConnectedBlockModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<int[]> CONNECTIONS = new ModelProperty<>();
    private final float border;

    /**
     * @param model the cube model to connect
     * @param border fraction of the sprite to trim at each joined edge, e.g. 1/16f.
     *               use zero for procedural shaders to receive the neighbour mask in UV0.x
     *               divided by 64, with one bit per {@link Direction#get3DDataValue()}
     */
    public ConnectedBlockModel(BakedModel model, float border) {
        super(model);
        if (!(border >= 0 && border < .5f)) throw new IllegalArgumentException("invalid border");
        this.border = border;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(state.getBlock())) mask |= 1 << direction.get3DDataValue();
        }
        // A floor and a wall can meet along an edge with no shared backing block.
        // Only connect that diagonal on the two faces looking into the corner.
        int[] faces = new int[6];
        for (Direction face : Direction.values()) {
            int edges = mask;
            if ((mask & (1 << face.get3DDataValue())) == 0) {
                BlockPos outside = pos.relative(face);
                for (Direction edge : Direction.values()) {
                    int bit = 1 << edge.get3DDataValue();
                    if (edge.getAxis() != face.getAxis() && (mask & bit) == 0 && level.getBlockState(outside.relative(edge)).is(state.getBlock()))
                        edges |= bit;
                }
            }
            faces[face.get3DDataValue()] = edges;
        }
        return super.getModelData(level, pos, state, data).derive().with(CONNECTIONS, faces).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType layer) {
        var quads = super.getQuads(state, side, random, data, layer);
        int[] faces = data.get(CONNECTIONS);
        if (faces == null || quads.isEmpty()) return quads;
        return quads.stream().map(quad -> connect(quad, faces[quad.getDirection().get3DDataValue()])).toList();
    }

    /**
     * @param quad the quad to connect
     * @param mask the joined sides, one bit per {@link Direction#get3DDataValue()}
     * @return a copy of the quad carrying the mask or with trimmed sprite edges
     */
    private BakedQuad connect(BakedQuad quad, int mask) {
        if (mask == 0 && border > 0) return quad;
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        if (border == 0) {
            for (int i = 0; i < vertices.length; i += stride) vertices[i + 4] = Float.floatToRawIntBits(mask / 64f);
        } else {
            // follow the two edges from each corner so rotated and mirrored sprites work too
            for (int i = 0; i < 4; i++) {
                trim(quad.getVertices(), vertices, i * stride, ((i + 1) % 4) * stride, mask);
                trim(quad.getVertices(), vertices, i * stride, ((i + 3) % 4) * stride, mask);
            }
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    /**
     * trims the sprite along the edge between two corners, if the side that edge points to is joined
     *
     * @param source the original vertex data
     * @param result the vertex data to write to
     * @param corner the offset of the corner to move
     * @param other  the offset of the corner at the other end of the edge
     * @param mask   the joined sides
     */
    private void trim(int[] source, int[] result, int corner, int other, int mask) {
        for (Direction.Axis axis : Direction.Axis.values()) {
            int offset = axis.ordinal();
            if (source[corner + offset] == source[other + offset]) continue;
            boolean positive = Float.intBitsToFloat(source[corner + offset]) > .5f;
            Direction direction = Direction.fromAxisAndDirection(axis, positive ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
            if ((mask & (1 << direction.get3DDataValue())) == 0) return;
            for (int uv = 4; uv <= 5; uv++) {
                float delta = Float.intBitsToFloat(source[other + uv]) - Float.intBitsToFloat(source[corner + uv]);
                result[corner + uv] = Float.floatToRawIntBits(Float.intBitsToFloat(result[corner + uv]) + border * delta);
            }
            return;
        }
    }
}
