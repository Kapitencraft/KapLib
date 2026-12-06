package net.kapitencraft.kap_lib.enchantment.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class EnchantmentModuleClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.comment("configuration for enchantment display").push("enchantment");
        SHOW_ENCHANTMENT_OBTAIN_DISPLAY = BUILDER.comment("whether to show the enchantments obtain display", "e.g. if it's a treasure enchantment or can't be traded with villagers", "only shows on books")
                .define("obtain_display", true);
        SHOW_ENCHANTMENT_APPLICABLE = BUILDER.comment("whether to show the items a given enchantment can be applied to", "only shows on books")
                .define("show_applicable", true);
        SHOW_ENCHANTMENT_COLOR = BUILDER.comment("whether to show the enchantment colors")
                .define("show_enchantment_color", true);
        SHOW_ENCHANTMENT_DESCRIPTIONS = BUILDER.comment("whether to show enchantment descriptions in item tooltips")
                .define("show_enchantment_descriptions", true);

        BUILDER.pop();
    }

    private static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_OBTAIN_DISPLAY;
    private static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_APPLICABLE;
    private static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_COLOR;
    private static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_DESCRIPTIONS;

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean showObtainDisplay() {
        return SHOW_ENCHANTMENT_OBTAIN_DISPLAY.get();
    }

    public static boolean showApplyDisplay() {
        return SHOW_ENCHANTMENT_APPLICABLE.get();
    }

    public static boolean showEnchantmentColor() {
        return SHOW_ENCHANTMENT_COLOR.get();
    }

    public static boolean showEnchantmentDescriptions() {
        return SHOW_ENCHANTMENT_DESCRIPTIONS.get();
    }
}