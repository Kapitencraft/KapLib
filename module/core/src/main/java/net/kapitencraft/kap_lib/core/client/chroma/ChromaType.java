package net.kapitencraft.kap_lib.core.client.chroma;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * the type how chroma should be rendered
 */
public enum ChromaType implements StringRepresentable, IShaderConfig {
    CIRCLE("circle"),
    LINEAR("linear"),
    RECTANGLE("rectangle"),
    HORIZONTAL_LINE("h_line"),
    VERTICAL_LINE("v_line");

    public static final EnumCodec<ChromaType> CODEC = StringRepresentable.fromEnum(ChromaType::values);

    private final String name;

    ChromaType(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }

    @Override
    public int getConfigId() {
        return ordinal();
    }
}
