package net.kapitencraft.kap_lib.shader.render;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.ClientHooks;
import org.joml.Matrix4f;

import java.util.Arrays;

public final class LayerLists {
    private static final boolean PROFILE = !FMLEnvironment.production && Boolean.getBoolean("kaplib.profileLayers");
    private final Bucket[] buckets = new Bucket[RenderType.chunkBufferLayers().size()];
    private int visited;

    public LayerLists() {
        for (RenderType type : BlockRenderTypes.RENDER_TYPES) buckets[type.getChunkLayerId()] = new Bucket();
    }

    public void visit() {
        if (PROFILE) visited++;
    }

    public void add(RenderType type, VertexBuffer buffer, int x, int y, int z) {
        Bucket bucket = buckets[type.getChunkLayerId()];
        if (bucket != null && !buffer.isInvalid()) bucket.add(buffer, x, y, z);
    }

    public void render(LevelRenderer renderer, int ticks, double x, double y, double z, Matrix4f view, Matrix4f projection) {
        var profiler = Minecraft.getInstance().getProfiler();
        if (PROFILE) profiler.push("kaplib_collect");
        visited = 0;
        try {
            ((Visibility) renderer).kapLib$collect(this);
            if (PROFILE) {
                profiler.incrementCounter("visited", visited);
                profiler.popPush("kaplib_draw");
            }
            for (int i = 0; i < BlockRenderTypes.RENDER_TYPES.size(); i++) {
                RenderType type = BlockRenderTypes.RENDER_TYPES.get(i);
                Bucket bucket = buckets[type.getChunkLayerId()];
                if (PROFILE) profiler.incrementCounter(bucket.size == 0 ? "empty" : "active");
                if (bucket.size == 0) continue;
                if (PROFILE) profiler.incrementCounter("draws", bucket.size);
                type.setupRenderState();
                try {
                    ShaderInstance shader = RenderSystem.getShader();
                    shader.setDefaultUniforms(VertexFormat.Mode.QUADS, view, projection, Minecraft.getInstance().getWindow());
                    shader.apply();
                    try {
                        bucket.draw(type.sortOnUpload(), shader.CHUNK_OFFSET, shader.getUniform("ChunkPosition"), x, y, z);
                    } finally {
                        if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0F, 0F, 0F);
                        shader.clear();
                        VertexBuffer.unbind();
                    }
                    ClientHooks.dispatchRenderStage(type, renderer, view, projection, ticks,
                            Minecraft.getInstance().gameRenderer.getMainCamera(), renderer.getFrustum());
                } finally {
                    type.clearRenderState();
                }
            }
        } finally {
            for (Bucket bucket : buckets) {
                if (bucket != null) bucket.clear();
            }
            if (PROFILE) profiler.pop();
        }
    }

    private static final class Bucket {
        private VertexBuffer[] buffers = new VertexBuffer[4];
        private int[] origins = new int[12];
        private int size;

        void add(VertexBuffer buffer, int x, int y, int z) {
            if (size == buffers.length) {
                buffers = Arrays.copyOf(buffers, size * 2);
                origins = Arrays.copyOf(origins, size * 6);
            }
            int index = size * 3;
            origins[index] = x;
            origins[index + 1] = y;
            origins[index + 2] = z;
            buffers[size++] = buffer;
        }

        void draw(boolean reverse, Uniform offset, Uniform position, double x, double y, double z) {
            for (int step = 0; step < size; step++) {
                int i = reverse ? size - 1 - step : step;
                int ox = origins[i * 3], oy = origins[i * 3 + 1], oz = origins[i * 3 + 2];
                if (offset != null) {
                    offset.set((float) (ox - x), (float) (oy - y), (float) (oz - z));
                    offset.upload();
                }
                if (position != null) {
                    position.set((float) ox, (float) oy, (float) oz);
                    position.upload();
                }
                buffers[i].bind();
                if (buffers[i] instanceof SectionMesh.SortedBuffer sorted) {
                    sorted.resort((float) (x - ox), (float) (y - oy), (float) (z - oz));
                }
                buffers[i].draw();
            }
        }

        void clear() {
            Arrays.fill(buffers, 0, size, null);
            size = 0;
        }
    }
}
