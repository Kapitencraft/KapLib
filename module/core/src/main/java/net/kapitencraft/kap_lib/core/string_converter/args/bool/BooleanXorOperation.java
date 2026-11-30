package net.kapitencraft.kap_lib.core.string_converter.args.bool;

import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

public record BooleanXorOperation(Operation<Boolean> left, Operation<Boolean> right) implements Operation<Boolean> {
    @Override
    public Boolean value(ParamStorage<Boolean> params) {
            return left.value(params) ^ right.value(params);
    }

    @Override
    public String literal() {
        return left.literal() + " xor " + right.literal();
    }
}
