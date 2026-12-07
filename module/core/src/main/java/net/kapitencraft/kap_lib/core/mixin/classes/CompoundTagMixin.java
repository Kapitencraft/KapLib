package net.kapitencraft.kap_lib.core.mixin.classes;

import net.kapitencraft.kap_lib.core.patch.CompoundTagPatch;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CompoundTag.class)
public class CompoundTagMixin implements CompoundTagPatch {
}
