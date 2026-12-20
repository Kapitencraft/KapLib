package net.kapitencraft.kap_lib.multiblock.structure.config;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kapitencraft.kap_lib.multiblock.structure.impl.MultiblockStructureBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class MultiblockStructureConfiguration {
    private static final Codec<MultiblockStructureBlock<?>> BLOCK_PROVIDER_CODEC = BuiltInRegistries.BLOCK.byNameCodec().comapFlatMap(
            block -> {
                if (block instanceof MultiblockStructureBlock<?> multiblockStructureBlock) {
                    return DataResult.success(multiblockStructureBlock);
                }
                return DataResult.error(() -> "not a multiblock-structure block: " + block.getClass());
            }, Function.identity()
    );

    public static final Codec<MultiblockStructureConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, BlockGroup.CODEC).fieldOf("groups").forGetter(c -> c.groups),
            Codec.unboundedMap(Direction.Axis.CODEC, SectionQuantifier.CODEC.listOf()).fieldOf("quantifiers").forGetter(c -> c.quantifiers),
            SpacialData.codec(ConfigurationBlockInstance.CODEC, ConfigurationBlockInstance.getEmpty()).fieldOf("data").forGetter(c -> c.spacialData),
            BLOCK_PROVIDER_CODEC.fieldOf("block").forGetter(c -> c.block)
    ).apply(i, MultiblockStructureConfiguration::new));

    private final Map<String, BlockGroup> groups;
    private final Map<Direction.Axis, List<SectionQuantifier>> quantifiers;
    private final SpacialData<ConfigurationBlockInstance> spacialData;
    private final MultiblockStructureBlock<?> block;

    public MultiblockStructureConfiguration(Map<String, BlockGroup> groups, Map<Direction.Axis, List<SectionQuantifier>> quantifiers, SpacialData<ConfigurationBlockInstance> spacialData, MultiblockStructureBlock<?> block) {
        this.groups = groups;
        this.quantifiers = quantifiers;
        this.spacialData = spacialData;
        this.block = block;
    }

    public ConfigurationBlockInstance getInstanceAt(int x, int y, int z) {
        return spacialData.get(x, y, z);
    }

    public ConfigurationBlockInstance getInstanceAt(Vec3i pos) {
        return this.getInstanceAt(pos.getX(), pos.getY(), pos.getZ());
    }

    public List<SectionQuantifier> getQuantifiers(Direction.Axis axis) {
        return quantifiers.getOrDefault(axis, List.of());
    }

    public Vec3i getSize() {
        return spacialData.getSize();
    }

    public MultiblockStructureBlock<?> block() {
        return this.block;
    }

    public Multimap<BlockState, Vec3i> buildInfo() {
        Multimap<BlockState, Vec3i> multimap = HashMultimap.create();
        Vec3i size = spacialData.getSize();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    ConfigurationBlockInstance blockInstance = this.spacialData.get(x, y, z);
                    List<BlockState> validStates = blockInstance.getValidStates();
                    Vec3i offset = new Vec3i(x, y, z);
                    for (BlockState validState : validStates) {
                        multimap.put(validState, offset);
                    }
                }
            }
        }
        return multimap;
    }

    public boolean isEmptyAt(int[][] permutation, int x, int y, int z) {
        Vec3i pos = findPositionInStructure(permutation, x, y, z);
        return this.getInstanceAt(pos).isEmpty();
    }

    private Vec3i findPositionInStructure(int[][] permutation, int x, int y, int z) {
        return new Vec3i(
                findPositionInStructure(permutation, Direction.Axis.X, x),
                findPositionInStructure(permutation, Direction.Axis.Y, y),
                findPositionInStructure(permutation, Direction.Axis.Z, z)
        );
    }

    private int findPositionInStructure(int[][] permutation, Direction.Axis axis, int value) {
        List<SectionQuantifier> sectionQuantifiers = this.getQuantifiers(axis);
        int offset = 0;
        while (offset <= value) {
            int qIndex = SectionQuantifier.findQuantifierIndex(offset, sectionQuantifiers);
            if (qIndex == -1) {
                if (offset == value)
                    return offset;
                offset++;
            } else {
                SectionQuantifier sectionQuantifier = sectionQuantifiers.get(qIndex);
                if (offset + sectionQuantifier.length() * permutation[axis.ordinal()][qIndex] < value) {
                    offset = sectionQuantifier.toPosition() + 1;
                } else {
                    value -= offset;
                    value %= sectionQuantifier.length();
                    return offset + value;
                }
            }
        }
        return -1;
    }

    public static class BlockGroup {
        public static final Codec<BlockGroup> CODEC = ConfigurationBlockInstance.CODEC.xmap(BlockGroup::new, bg -> bg.instance);

        private final ConfigurationBlockInstance instance;

        public BlockGroup(ConfigurationBlockInstance instance) {
            if (instance.isGroup())
                throw new IllegalArgumentException("block groups can not use group instances at block provider");
            this.instance = instance;
        }

        public boolean matchesBlock(BlockState state) {
            return instance.isValid(state);
        }
    }
}
