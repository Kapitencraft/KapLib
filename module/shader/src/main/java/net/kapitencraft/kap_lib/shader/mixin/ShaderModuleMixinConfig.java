package net.kapitencraft.kap_lib.shader.mixin;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class ShaderModuleMixinConfig implements IMixinConfigPlugin {
    Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (LoadingModList.get().getModFileById("sodium") != null) {//sodium not installed
            LOGGER.debug("Sodium installed. Using special chunk position uniform provider.");
            return !"net.kapitencraft.kap_lib.shader.mixin.classes.client.AddChunkPositionUniformNoSodiumMixin".equals(
                    mixinClassName
            );
        } else {
            return !"net.kapitencraft.kap_lib.shader.mixin.classes.client.AddChunkPositionUniformWithSodiumMixin".equals(
                    mixinClassName
            );
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
