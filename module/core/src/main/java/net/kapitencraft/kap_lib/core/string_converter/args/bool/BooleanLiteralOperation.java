package net.kapitencraft.kap_lib.core.string_converter.args.bool;

import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

public record BooleanLiteralOperation(boolean value) implements Operation<Boolean> {
    @Override
    public Boolean value(ParamStorage<Boolean> params) {
        return value;
    }

    @Override
    public String literal() {
        return Boolean.toString(value);
    }
}
