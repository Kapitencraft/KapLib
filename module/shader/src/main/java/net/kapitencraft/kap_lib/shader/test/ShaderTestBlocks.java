package net.kapitencraft.kap_lib.shader.test;

import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber(modid = ShaderModule.MODULE_ID)
public class ShaderTestBlocks {

    static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("test", name);
    }

    @SubscribeEvent
    public static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) BLOCKS.values().forEach(event::accept);
    }

    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, registry -> {
            var glowing = BlockBehaviour.Properties.of().strength(0.5F).lightLevel(state -> 10);
            var open = BlockBehaviour.Properties.of().strength(0.5F).noOcclusion();
            add(registry, "prism", Block::new, glowing);
            add(registry, "aurora", TransparentBlock::new, open);
            add(registry, "ember", TransparentBlock::new, open);
            // Neighbours must keep their faces, since the jelly surface moves away from the block bounds.
            add(registry, "jelly", TransparentBlock::new, open);
            add(registry, "rift", Block::new, glowing);
        });
        event.register(Registries.ITEM, registry -> BLOCKS.forEach((name, block) ->
                registry.register(id(name), new BlockItem(block, new Item.Properties()))));
    }

    private static void add(RegisterEvent.RegisterHelper<Block> registry, String name,
                            Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties);
        BLOCKS.put(name, block);
        registry.register(id(name), block);
    }

}
