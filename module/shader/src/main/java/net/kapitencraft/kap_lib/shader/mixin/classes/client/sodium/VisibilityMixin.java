package net.kapitencraft.kap_lib.shader.mixin.classes.client.sodium;

import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.kapitencraft.kap_lib.shader.render.LayerLists;
import net.kapitencraft.kap_lib.shader.render.Visibility;
import net.kapitencraft.kap_lib.shader.render.sodium.CustomMeshes;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelRenderer.class)
public abstract class VisibilityMixin implements Visibility {
    @Override
    public void kapLib$collect(LayerLists lists) {
        var manager = ((WorldAccessor) SodiumWorldRenderer.instance()).kapLib$manager();
        var regions = manager.getRenderLists().iterator(false);
        while (regions.hasNext()) {
            var list = regions.next();
            var sections = list.sectionsWithGeometryIterator(false);
            if (sections == null) continue;
            while (sections.hasNext()) {
                lists.visit();
                var section = list.getRegion().getSection(sections.nextByteAsInt());
                if (section == null || section.isDisposed()) continue;
                var uploaded = ((CustomMeshes.Uploaded) section).kapLib$buffers();
                if (uploaded == null) continue;
                for (var entry : uploaded.entrySet()) {
                    lists.add(entry.getKey(), entry.getValue(), section.getOriginX(), section.getOriginY(), section.getOriginZ());
                }
            }
        }
    }
}
