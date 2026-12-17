package net.kapitencraft.kap_lib.shader.test;

import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterShaderGalleryEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * development blocks used to test custom chunk layers and shaders
 */
@EventBusSubscriber(modid = ShaderModule.MODULE_ID)
public class ShaderTestBlocks {
    /**
     * names of all generated gallery blocks. the index is the preset id used by the gallery shader
     */
    static final List<String> GALLERY = presets();
    /**
     * the preset id of each gallery block
     */
    static final Map<Block, Integer> PRESETS = new IdentityHashMap<>();
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath("test", name);
    }

    /**
     * @return whether the given block is one of the test blocks
     */
    static boolean isShaderBlock(Block block) {
        return BLOCKS.containsValue(block);
    }

    /**
     * adds the hand-written examples and one group per gallery pattern to the shader tab
     */
    @SubscribeEvent
    public static void examples(RegisterShaderGalleryEvent event) {
        event.group(id("originals"), Component.translatable("gallery.test.originals"),
                BLOCKS.get("prism"), BLOCKS.get("aurora"), BLOCKS.get("ember"), BLOCKS.get("jelly"), BLOCKS.get("rift"),
                BLOCKS.get("noise"), BLOCKS.get("noise_2d"), BLOCKS.get("noise_volume"));
        var families = new LinkedHashMap<String, ArrayList<Block>>();
        for (String name : GALLERY) {
            String family = name.substring(0, name.lastIndexOf('_'));
            families.computeIfAbsent(family, ignored -> new ArrayList<>()).add(BLOCKS.get(name));
        }
        families.forEach((family, blocks) -> event.group(id(family),
                Component.translatable("gallery.test." + family), blocks.toArray(Block[]::new)));
    }

    /**
     * reads the block names written by the {@code generateShaderGallery} task
     */
    private static List<String> presets() {
        if (FMLEnvironment.production) return List.of();
        try (var stream = ShaderTestBlocks.class.getResourceAsStream("/assets/test/gallery.txt")) {
            if (stream == null) throw new IllegalStateException("missing shader gallery");
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * registers all test blocks and their items. does nothing in production
     */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        if (FMLEnvironment.production) return;
        event.register(Registries.BLOCK, registry -> {
            var glowing = BlockBehaviour.Properties.of().strength(0.5F).lightLevel(state -> 10);
            var open = BlockBehaviour.Properties.of().strength(0.5F).noOcclusion();
            add(registry, "prism", Block::new, glowing);
            add(registry, "aurora", TransparentBlock::new, open);
            add(registry, "ember", TransparentBlock::new, open);
            add(registry, "jelly", Block::new, BlockBehaviour.Properties.of().strength(0.5F));
            add(registry, "rift", Block::new, glowing);
            add(registry, "noise", Block::new, glowing);
            add(registry, "noise_2d", Block::new, glowing);
            add(registry, "noise_volume", Block::new, glowing);
            for (int i = 0; i < GALLERY.size(); i++) {
                String name = GALLERY.get(i);
                boolean multipart = name.startsWith("orrery_") || name.startsWith("resonator_");
                var properties = BlockBehaviour.Properties.of().strength(0.5F);
                add(registry, name, Block::new, multipart ? properties.noOcclusion() : properties);
                PRESETS.put(BLOCKS.get(name), i);
            }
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
