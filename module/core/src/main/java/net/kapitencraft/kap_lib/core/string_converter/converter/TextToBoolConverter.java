package net.kapitencraft.kap_lib.core.string_converter.converter;

import com.mojang.serialization.Codec;
import net.kapitencraft.kap_lib.core.string_converter.AlgebraOperationsStorage;
import net.kapitencraft.kap_lib.core.string_converter.BooleanParser;
import net.kapitencraft.kap_lib.core.string_converter.Token;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;

import java.util.List;

public class TextToBoolConverter<T extends Number> extends TextConverter<Boolean> {
    public static <T extends Number> Codec<TextToBoolConverter<T>> createBoolCodec(AlgebraOperationsStorage<T> operationsStorage) {
        return createCodec(s -> new TextToBoolConverter<>(s, operationsStorage));
    }

    public TextToBoolConverter(String args, AlgebraOperationsStorage<T> algebraOperationsStorage) {
        super(parse(args, algebraOperationsStorage), args);
    }

    private static <T extends Number> Operation<Boolean> parse(String args, AlgebraOperationsStorage<T> operationsStorage) {
        List<Token> tokens = TextConverter.parseTokens(args);
        return new BooleanParser<>(tokens, operationsStorage).parseBool();
    }
}
