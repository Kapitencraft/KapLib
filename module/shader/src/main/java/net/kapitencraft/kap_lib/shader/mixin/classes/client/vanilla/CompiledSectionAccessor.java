package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(CompiledSection.class)
public interface CompiledSectionAccessor {
    @Accessor("hasBlocks")
    Set<RenderType> kapLib$layers();
}
