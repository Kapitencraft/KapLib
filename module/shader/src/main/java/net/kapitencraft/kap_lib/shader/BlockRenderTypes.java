package net.kapitencraft.kap_lib.shader;

import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterChunkBufferLayersEvent;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.fml.loading.LoadingModList;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

import static net.kapitencraft.kap_lib.shader.mixin.ShaderModuleMixinConfig.SUPPORTED_SODIUM;

@ApiStatus.Internal
public class BlockRenderTypes {
    public static final List<RenderType> RENDER_TYPES = new ArrayList<>();

    private static final IdentityHashMap<RenderType, Boolean> CUSTOM = new IdentityHashMap<>();

    private static List<RenderType> nativeLayers;

    public static List<RenderType> nativeLayers(List<RenderType> layers) {
        if (RENDER_TYPES.isEmpty()) return layers;
        if (nativeLayers == null) {
            var filtered = new ArrayList<>(layers);
            filtered.removeIf(BlockRenderTypes::isCustom);
            nativeLayers = List.copyOf(filtered);
        }
        return nativeLayers;
    }

    public static boolean isCustom(RenderType type) {
        return CUSTOM.containsKey(type);
    }

    public static void register() {
        register(List.of());
    }

    public static void register(List<?> base) {
        ModLoader.postEvent(new RegisterChunkBufferLayersEvent());
        RENDER_TYPES.removeIf(base::contains);
        if (RENDER_TYPES.isEmpty()) return;
        var sodium = LoadingModList.get().getModFileById("sodium");
        if (sodium != null && sodium.getMods().stream().noneMatch(mod -> mod.getModId().equals("sodium")
                && mod.getVersion().toString().equals(SUPPORTED_SODIUM))) {
            ModLoader.addLoadingIssue(ModLoadingIssue.error(
                    "KapLib custom chunk layers require Sodium " + SUPPORTED_SODIUM + ". Install that version or remove Sodium."));
        }
        for (RenderType type : RENDER_TYPES) CUSTOM.put(type, Boolean.TRUE);
    }
}
