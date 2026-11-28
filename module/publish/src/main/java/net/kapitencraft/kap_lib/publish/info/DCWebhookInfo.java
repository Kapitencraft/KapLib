package net.kapitencraft.kap_lib.publish.info;

import com.google.gson.*;
import net.kapitencraft.kap_lib.publish.GsonHelper;

import java.lang.reflect.Type;

public record DCWebhookInfo(String modrinthEmoji, String curseforgeEmoji, int color, String pingRoleId) {

    public static class Deserializer implements JsonDeserializer<DCWebhookInfo> {

        @Override
        public DCWebhookInfo deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (!json.isJsonObject()) throw new JsonParseException("mod info must be object");
            JsonObject object = json.getAsJsonObject();
            String modrinthEmoji = GsonHelper.getAsString(object, "modrinthEmoji");
            String curseforgeEmoji = GsonHelper.getAsString(object, "curseforgeEmoji");
            int color = GsonHelper.getAsInt(object, "color");
            String pingRole = GsonHelper.getAsString(object, "pingRoleId");
            return new DCWebhookInfo(modrinthEmoji, curseforgeEmoji, color, pingRole);
        }
    }
}
