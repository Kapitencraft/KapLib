package net.kapitencraft.kap_lib.shader.event.custom.client;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * add shader examples to the development creative tab on the mod event bus.
 * fired whenever the tab contents are rebuilt. use registered items and keep the
 * group id stable so the screen can remember which groups are expanded.
 * <pre>{@code
 * @SubscribeEvent
 * public static void examples(RegisterShaderGalleryEvent event) {
 *     event.group(ResourceLocation.fromNamespaceAndPath("example", "glass"),
 *             Component.translatable("example.glass"), BLUE_GLASS.get(), RED_GLASS.get());
 * }
 * }</pre>
 */
public final class RegisterShaderGalleryEvent extends Event implements IModBusEvent {
    private final Map<ResourceLocation, Group> groups = new LinkedHashMap<>();

    /**
     * register a collapsible group of shader examples
     * @param id unique namespaced group id
     * @param title label shown in the collapsible header
     * @param items shader blocks or items in display order
     */
    public void group(ResourceLocation id, Component title, ItemLike... items) {
        stacks(id, title, Arrays.stream(items).map(ItemStack::new).toList());
    }

    /**
     * register variants carrying custom item components. stacks are copied and
     * normalized to one item as required by the creative inventory.
     * @param id unique namespaced group id
     * @param title label shown in the collapsible header
     * @param items the stacks in display order. empty stacks are skipped
     */
    public void stacks(ResourceLocation id, Component title, List<ItemStack> items) {
        var entries = items.stream().filter(stack -> !stack.isEmpty()).map(stack -> stack.copyWithCount(1)).toList();
        if (entries.isEmpty()) return;
        if (groups.putIfAbsent(id, new Group(id, title, entries)) != null)
            throw new IllegalArgumentException("duplicate shader group " + id);
    }

    @ApiStatus.Internal
    public List<Group> groups() {
        return List.copyOf(groups.values());
    }

    /**
     * a registered group with its header title and entries
     */
    @ApiStatus.Internal
    public record Group(ResourceLocation id, Component title, List<ItemStack> items) {}
}
