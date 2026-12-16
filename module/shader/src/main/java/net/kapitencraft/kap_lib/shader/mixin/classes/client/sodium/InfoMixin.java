package net.kapitencraft.kap_lib.shader.mixin.classes.client.sodium;

import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.kapitencraft.kap_lib.shader.render.sodium.CustomMeshes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BuiltSectionInfo.class, remap = false)
public abstract class InfoMixin implements CustomMeshes.Pending {
    @Unique private CustomMeshes kapLib$pending;

    @Override
    public void kapLib$set(CustomMeshes meshes) {
        kapLib$pending = meshes;
    }

    @Override
    public CustomMeshes kapLib$take() {
        CustomMeshes meshes = kapLib$pending;
        kapLib$pending = null;
        return meshes;
    }
}
