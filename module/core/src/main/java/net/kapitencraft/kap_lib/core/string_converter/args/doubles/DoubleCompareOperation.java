package net.kapitencraft.kap_lib.core.string_converter.args.doubles;

import net.kapitencraft.kap_lib.core.string_converter.Token;
import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

public record DoubleCompareOperation(Operation<Double> left, Token.TokenType type,
                                     Operation<Double> right) implements Operation<Boolean> {
    @Override
    public Boolean value(ParamStorage params) {
        double l = left().value(params);
        double r = right().value(params);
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
