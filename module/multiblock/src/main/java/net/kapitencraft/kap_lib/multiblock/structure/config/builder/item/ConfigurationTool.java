package net.kapitencraft.kap_lib.multiblock.structure.config.builder.item;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum ConfigurationTool implements StringRepresentable {
    MODIFY_QUANTIFIERS,
    CHANGE_BLOCK;

    public static final Codec<ConfigurationTool> CODEC = StringRepresentable.fromEnum(ConfigurationTool::values);

    @Override
    public @NotNull String getSerializedName() {
        return this.name().toLowerCase();
    }
}