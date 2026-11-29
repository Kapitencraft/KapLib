package net.kapitencraft.kap_lib.multiblock.structure.config.builder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.kapitencraft.kap_lib.multiblock.structure.config.MultiblockStructureConfiguration;
import net.kapitencraft.kap_lib.multiblock.structure.config.SectionQuantifier;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.client.ConfiguratorItemHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MultiblockStructureConfigurationBlockEntityRenderer implements BlockEntityRenderer<MultiblockStructureConfigurationBlockEntity> {
    public MultiblockStructureConfigurationBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @SuppressWarnings("DataFlowIssue")
    @Override
    public void render(@NotNull MultiblockStructureConfigurationBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        if ((player.canUseGameMasterBlocks() || player.isSpectator()) && ConfiguratorItemHandler.isLookingFor(blockEntity)) {
            BlockPos blockpos = blockEntity.getRelativeStructurePos();
            Vec3i vec3i = blockEntity.getStructureSize();
            if (vec3i.getX() >= 1 && vec3i.getY() >= 1 && vec3i.getZ() >= 1) {
                double d0 = blockpos.getX();
                double d1 = blockpos.getZ();
                double d5 = blockpos.getY();
                double d8 = d5 + (double) vec3i.getY();
                double d2 = vec3i.getX();
                double d3 = vec3i.getZ();

                double d4 = d2 < 0.0 ? d0 + 1.0 : d0;
                double d6 = d3 < 0.0 ? d1 + 1.0 : d1;
                double d7 = d4 + d2;
                double d9 = d6 + d3;

                VertexConsumer vertexconsumer = bufferSource.getBuffer(RenderType.lines());
                LevelRenderer.renderLineBox(poseStack, vertexconsumer, d4, d5, d6, d7, d8, d9, 0.9F, 0.9F, 0.9F, 1.0F, 0.5F, 0.5F, 0.5F);

                this.renderInvisibleBlocks(blockEntity, bufferSource, poseStack);
            }
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private void renderInvisibleBlocks(MultiblockStructureConfigurationBlockEntity blockEntity, MultiBufferSource bufferSource, PoseStack poseStack) {
        DebugRenderer.renderFloatingText(poseStack, bufferSource, "test", 0, 5, 0, 0xFFFF0000);
        BlockGetter blockgetter = blockEntity.getLevel();
        BlockPos renderOrigin = blockEntity.getBlockPos().offset(blockEntity.getRelativeStructurePos());

        for (BlockPos blockpos2 : BlockPos.betweenClosed(renderOrigin, renderOrigin.offset(blockEntity.getStructureSize()).offset(-1, -1, -1))) {
            BlockState blockstate = blockgetter.getBlockState(blockpos2);

            BlockPos relative = blockpos2.subtract(blockEntity.getBlockPos());
            BlockPos relativeStructure = blockpos2.subtract(renderOrigin);
            MultiblockStructureConfiguration.BlockInstance instance = blockEntity.getInfo(relativeStructure);
            if (!blockstate.isAir()) {
                if (instance == null || instance.isState()) {
                    //AABB pos = AABB.encapsulatingFullBlocks(relative, relative);
                    //DebugRenderer.renderFilledBox(poseStack, bufferSource,
                    //        pos,
                    //        0,
                    //        0,
                    //        1,
                    //        .5f
                    //);
                } else if (instance.getTag() != null) {
                    renderFloatingText(poseStack, bufferSource,
                            instance.getTag().location().toString(),
                            relative.getX() + .5f, relative.getY() + .5f, relative.getZ() + .5f,
                            0.01f,
                            0xFF00FF00,
                            false
                    );
                }
            }
        }

        VertexConsumer vertexconsumer = bufferSource.getBuffer(RenderType.lines());
        Vec3i size = blockEntity.getStructureSize().offset(blockEntity.getRelativeStructurePos());
        Vec3i pos = blockEntity.getRelativeStructurePos();
        Direction.Axis selectedAxis = blockEntity.selectedQuantifierAxis;
        int selectedIdx = blockEntity.selectedQuantifierIdx;
        for (Direction.Axis value : Direction.Axis.values()) {
            List<SectionQuantifier> quantifiers = blockEntity.getQuantifiers(value);
            for (int i = 0; i < quantifiers.size(); i++) {
                SectionQuantifier quantifier = quantifiers.get(i);
                Vec3i min = pos.relative(value, quantifier.fromPosition());
                Vec3i max = size.with(value, pos.get(value) + quantifier.toPosition() + 1);
                boolean selected = selectedAxis == value && selectedIdx == i;
                float r = selected ? 0 : 1;
                float g = 0.408f;
                float b = selected ? 1 : 0;
                LevelRenderer.renderLineBox(
                        poseStack, vertexconsumer,
                        min.getX(), min.getY(), min.getZ(),
                        max.getX(), max.getY(), max.getZ(),
                        r, g, b, 1
                );
            }
        }
    }

    private static void renderFloatingText(PoseStack poseStack, MultiBufferSource bufferSource, String text, float x, float y, float z, float scale, int color, boolean transparent) {
        Minecraft minecraft = Minecraft.getInstance();

        Font font = minecraft.font;
        int textWidth = font.width(text);
        poseStack.pushPose();
        poseStack.translate(x, y + 0.07F, z);
        poseStack.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
        poseStack.scale(scale, -scale, scale);
        float f = (float) (-textWidth) / 2.0F;
        font.drawInBatch(
                text,
                f,
                0.0F,
                color,
                false,
                poseStack.last().pose(),
                bufferSource,
                transparent ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL,
                0,
                15728880
        );
        poseStack.popPose();
    }

    public boolean shouldRenderOffScreen(@NotNull MultiblockStructureConfigurationBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public net.minecraft.world.phys.@NotNull AABB getRenderBoundingBox(@NotNull MultiblockStructureConfigurationBlockEntity blockEntity) {
        return net.minecraft.world.phys.AABB.INFINITE;
    }
}
