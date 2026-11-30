package net.kapitencraft.kap_lib.core.string_converter.args.integers;

import net.kapitencraft.kap_lib.core.string_converter.Token;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

public record IntegerCompareOperation(Operation<Integer> left, Token.TokenType type,
                                      Operation<Integer> right) implements Operation<Boolean> {
    @Override
    public Boolean value(ParamStorage params) {
        int l = left().value(params);
        int r = right().value(params);
        return switch (type) {
            case E -> l == r;
            case UE -> l != r;
            case G -> l > r;
            case L -> l < r;
            case GE -> l >= r;
            case LE -> l <= r;
            default -> throw new IllegalArgumentException("unknown type: " + type);
        };
    }

    @Override
    public String literal() {
        return left.literal() + " " + type.name() + " " + right.literal();
    }
}
