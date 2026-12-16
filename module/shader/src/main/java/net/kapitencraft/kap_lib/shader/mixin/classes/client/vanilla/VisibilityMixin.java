package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.kapitencraft.kap_lib.shader.render.CompiledLayers;
import net.kapitencraft.kap_lib.shader.render.LayerLists;
import net.kapitencraft.kap_lib.shader.render.Visibility;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LevelRenderer.class)
public abstract class VisibilityMixin implements Visibility {
    @Shadow @Final private ObjectArrayList<RenderSection> visibleSections;

    @Override
    public void kapLib$collect(LayerLists lists) {
        for (int i = 0; i < visibleSections.size(); i++) {
            lists.visit();
            RenderSection section = visibleSections.get(i);
            var uploaded = ((CompiledLayers) section.getCompiled()).kapLib$upload();
            if (uploaded == null) continue;
            var pos = section.getOrigin();
            for (var entry : uploaded.entrySet()) {
                lists.add(entry.getKey(), entry.getValue(), pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }
}
