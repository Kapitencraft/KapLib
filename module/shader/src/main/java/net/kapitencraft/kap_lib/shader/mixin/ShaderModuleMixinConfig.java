package net.kapitencraft.kap_lib.shader.mixin;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class ShaderModuleMixinConfig implements IMixinConfigPlugin {
    public static final String SUPPORTED_SODIUM = "0.8.15+mc1.21.1";

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        var sodium = LoadingModList.get().getModFileById("sodium");
        if (mixinClassName.contains(".client.vanilla.")) return sodium == null;
        if (!mixinClassName.contains(".client.sodium.")) return true;
        if (sodium == null) return false;
        return sodium.getMods().stream().anyMatch(mod -> mod.getModId().equals("sodium")
                && mod.getVersion().toString().equals(SUPPORTED_SODIUM));
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    /**
     * adds the mixin of the shader gallery tab on development clients
     */
    @Override
    public List<String> getMixins() {
        return FMLEnvironment.production || FMLEnvironment.dist != Dist.CLIENT ? List.of() : List.of("client.ShaderTabMixin");
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
