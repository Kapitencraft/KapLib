package net.kapitencraft.kap_lib.core.string_converter.param_storage;

import java.util.HashMap;
import java.util.Map;

public class ParamStorage {

    private final Map<String, Object> params = new HashMap<>();

    public ParamStorage() {
    }

    public ParamStorage(Map<String, Object> map) {
        params.putAll(map);
    }


    @SuppressWarnings("unchecked")
    public <T> T get(String id) {
        return (T) params.get(id);
    }

    public boolean contains(String id) {
        return params.containsKey(id);
    }
}