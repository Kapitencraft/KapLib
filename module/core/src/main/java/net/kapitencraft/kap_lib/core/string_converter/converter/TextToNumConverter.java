package net.kapitencraft.kap_lib.core.string_converter.converter;

import net.kapitencraft.kap_lib.core.string_converter.args.Operation;

public abstract class TextToNumConverter<T extends Number> extends TextConverter<T> {

    public TextToNumConverter(Operation<T> operation, String code) {
        super(operation, code);
    }
}