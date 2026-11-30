package net.kapitencraft.kap_lib.core.string_converter.args.bool;

import net.kapitencraft.kap_lib.core.string_converter.args.Operation;
import net.kapitencraft.kap_lib.core.string_converter.param_storage.ParamStorage;

public record BooleanNotOperation(Operation<Boolean> original) implements Operation<Boolean> {
    @Override
    public Boolean value(ParamStorage<Boolean> params) {
        return !original.value(params);
    }

    @Override
    public String literal() {
        return "not " + original.literal();
    }
}
