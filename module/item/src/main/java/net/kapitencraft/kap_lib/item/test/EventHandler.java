package net.kapitencraft.kap_lib.item.test;

import net.kapitencraft.kap_lib.item.event.custom.client.RegisterItemModifiersDisplayExtensionsEvent;
import net.kapitencraft.kap_lib.item.modifier_display.EquipmentDisplayExtension;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class EventHandler {

    @SubscribeEvent
    public static void onRegisterItemModifiersDisplayExtensions(RegisterItemModifiersDisplayExtensionsEvent event) {
        event.registerEquipment(s -> s.is(Items.NETHERITE_SWORD) ? new EquipmentDisplayExtension() {
            @Override
            public ResourceLocation getModifiersLocation() {
                return Item.BASE_ATTACK_DAMAGE_ID;
            }

            @Override
            public Style getStyle() {
                return Style.EMPTY.withColor(ChatFormatting.GOLD);
            }

            @Override
            public Type getType() {
                return Type.CURLY;
            }
        } : null);
        event.registerEquipment(s -> s.is(ItemTags.SWORDS) ? new EquipmentDisplayExtension() {
            @Override
            public ResourceLocation getModifiersLocation() {
                return Item.BASE_ATTACK_DAMAGE_ID;
            }

            @Override
            public Style getStyle() {
                return Style.EMPTY.withColor(ChatFormatting.AQUA);
            }

            @Override
            public Type getType() {
                return Type.POINTY;
            }
        } : null);
    }
}
