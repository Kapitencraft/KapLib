package net.kapitencraft.kap_lib.core.helpers;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.function.Consumer;

public interface InventoryHelper {

    /**
     * do something with each of the inventories slots
     */
    static void forInventory(Inventory inventory, Consumer<ItemStack> consumer) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            consumer.accept(inventory.getItem(i));
        }
    }

    /**
     * @param living the entity to get the equipment of
     * @return the equipment of the entity, wrapped into a map of slot -> stack
     */
    static Map<EquipmentSlot, ItemStack> equipment(LivingEntity living) {
        return Arrays.stream(EquipmentSlot.values()).collect(CollectorHelper.toMap(living::getItemBySlot));
    }

    /**
     * gets a map of all {@link ItemStack} inside the inventory of a player mapped to their slot id
     */
    static Map<Integer, ItemStack> getAllContent(Inventory inventory) {
        Map<Integer, ItemStack> data = new HashMap<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            data.put(i, inventory.getItem(i));
        }
        return data;
    }

    /**
     * gets a list of all ItemStacks in the inventory
     */
    static List<ItemStack> allInventory(Inventory inventory) {
        List<ItemStack> list = new ArrayList<>();
        forInventory(inventory, list::add);
        return list;
    }
}