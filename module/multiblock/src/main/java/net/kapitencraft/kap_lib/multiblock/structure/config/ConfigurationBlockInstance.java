package net.kapitencraft.kap_lib.multiblock.structure.config;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public abstract class ConfigurationBlockInstance {
    public static ConfigurationBlockInstance getEmpty() {
        return EmptyBlockInstance.INSTANCE; //must be method due to possible class loading error
    }

    public static final Codec<ConfigurationBlockInstance> CODEC = makeCodec();

    /**
     * necessary because java generics suck
     */
    private static Codec<ConfigurationBlockInstance> makeCodec() {
        Codec<Either<BlockState, ConfigurationBlockInstance>> either = Codec.either(
                BuiltInRegistries.BLOCK.byNameCodec().xmap(Block::defaultBlockState, BlockBehaviour.BlockStateBase::getBlock),
                Type.CODEC.dispatch(ConfigurationBlockInstance::getType, Type::getCodec)
        );
        return either.xmap(e -> e.map(ConfigurationBlockInstance::forState, Function.identity()), ConfigurationBlockInstance::toCodecEntry);
    }

    protected Either<BlockState, ConfigurationBlockInstance> toCodecEntry() {
        return Either.right(this);
    }

    public static ConfigurationBlockInstance forState(BlockState state) {
        return new StateBlockInstance(state);
    }

    public static ConfigurationBlockInstance forTag(TagKey<Block> key) {
        return new TagBlockInstance(key);
    }

    public static ConfigurationBlockInstance forGroup(String name) {
        return new GroupBlockInstance(name);
    }

    public abstract @NotNull ConfigurationBlockInstance cycle(BlockState state, List<TagKey<Block>> tags, List<String> groups, Player player);

    public boolean isState() {
        return false;
    }

    public boolean isEmpty() {
        return false;
    }

    public boolean isGroup() {
        return false;
    }

    public abstract boolean isValid(BlockState state);

    public abstract @Nullable TagKey<Block> getTag();

    public abstract @Nullable String getGroupId();

    public abstract List<BlockState> getValidStates();

    protected enum Type implements StringRepresentable {
        STATE(StateBlockInstance.CODEC),
        TAG(TagBlockInstance.CODEC),
        GROUP(GroupBlockInstance.CODEC),
        EMPTY(EmptyBlockInstance.CODEC);

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final MapCodec<? extends ConfigurationBlockInstance> codec;

        Type(MapCodec<? extends ConfigurationBlockInstance> codec) {
            this.codec = codec;
        }

        public MapCodec<? extends ConfigurationBlockInstance> getCodec() {
            return codec;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name().toLowerCase();
        }
    }

    protected abstract Type getType();

    private static class StateBlockInstance extends ConfigurationBlockInstance {
        private static final MapCodec<StateBlockInstance> CODEC = BlockState.CODEC.xmap(StateBlockInstance::new, i -> i.state).fieldOf("state");

        private final BlockState state;

        private StateBlockInstance(BlockState state) {
            this.state = state;
        }

        @Override
        protected Either<BlockState, ConfigurationBlockInstance> toCodecEntry() {
            if (state.getBlock().defaultBlockState() == state) {
                return Either.left(state);
            }
            return super.toCodecEntry();
        }

        @Override
        protected Type getType() {
            return Type.STATE;
        }

        @Override
        public boolean isValid(BlockState state) {
            return this.state == state;
        }

        @Override
        public List<BlockState> getValidStates() {
            return List.of(this.state);
        }

        @Override
        public @NotNull ConfigurationBlockInstance cycle(BlockState state, List<TagKey<Block>> tags, List<String> groups, Player player) {
            if (tags.isEmpty()) {
                if (groups.isEmpty())
                    return this;
                ConfigurationBlockInstance.displayGroupMessage(player, groups.getFirst());
                return ConfigurationBlockInstance.forGroup(groups.getFirst());
            }
            ConfigurationBlockInstance.displayTagMessage(player, tags.getFirst());
            return ConfigurationBlockInstance.forTag(tags.getFirst());
        }

        @Override
        public boolean isState() {
            return true;
        }

        @Override
        public @Nullable String getGroupId() {
            return null;
        }

        @Override
        public @Nullable TagKey<Block> getTag() {
            return null;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof StateBlockInstance stateBlockInstance && this.state == stateBlockInstance.state;
        }
    }

    private static class TagBlockInstance extends ConfigurationBlockInstance {
        private static final MapCodec<TagBlockInstance> CODEC = TagKey.codec(Registries.BLOCK).xmap(TagBlockInstance::new, i -> i.tagKey).fieldOf("tag");

        private final TagKey<Block> tagKey;

        private TagBlockInstance(TagKey<Block> tagKey) {
            this.tagKey = tagKey;
        }

        @Override
        protected Type getType() {
            return Type.TAG;
        }

        @Override
        public boolean isValid(BlockState state) {
            return state.is(this.tagKey);
        }

        @Override
        public List<BlockState> getValidStates() {
            List<BlockState> states = new ArrayList<>();
            for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(this.tagKey)) {
                states.add(holder.value().defaultBlockState());
            }
            return states;
        }

        @Override
        public @NotNull ConfigurationBlockInstance cycle(BlockState state, List<TagKey<Block>> tags, List<String> groups, Player player) {
            int i = tags.indexOf(tagKey);
            if (i == -1) {
                if (tags.isEmpty()) {
                    if (groups.isEmpty()) {
                        ConfigurationBlockInstance.displayStateMessage(player);
                        return ConfigurationBlockInstance.forState(state);
                    }
                    ConfigurationBlockInstance.displayGroupMessage(player, groups.getFirst());
                    return ConfigurationBlockInstance.forGroup(groups.getFirst());
                }
                ConfigurationBlockInstance.displayTagMessage(player, tags.getFirst());
                return ConfigurationBlockInstance.forTag(tags.getFirst());
            }
            if (i >= tags.size() - 1) {
                if (groups.isEmpty()) {
                    ConfigurationBlockInstance.displayStateMessage(player);
                    return ConfigurationBlockInstance.forState(state);
                }
                ConfigurationBlockInstance.displayGroupMessage(player, groups.getFirst());
                return ConfigurationBlockInstance.forGroup(groups.getFirst());
            }
            ConfigurationBlockInstance.displayTagMessage(player, tags.get(i + 1));
            return ConfigurationBlockInstance.forTag(tags.get(i + 1));
        }

        @Override
        public @Nullable String getGroupId() {
            return null;
        }

        @Override
        public @Nullable TagKey<Block> getTag() {
            return this.tagKey;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof TagBlockInstance that && that.tagKey.equals(this.tagKey);
        }
    }

    private static class GroupBlockInstance extends ConfigurationBlockInstance {
        private static final MapCodec<GroupBlockInstance> CODEC = Codec.STRING.xmap(GroupBlockInstance::new, i -> i.groupName).fieldOf("name");

        private final String groupName;

        private GroupBlockInstance(String groupName) {
            this.groupName = groupName;
        }

        @Override
        protected Type getType() {
            return Type.GROUP;
        }

        @Override
        public boolean isValid(BlockState state) {
            return false;
        }

        @Override
        public boolean isGroup() {
            return true;
        }

        @Override
        public @NotNull ConfigurationBlockInstance cycle(BlockState state, List<TagKey<Block>> tags, List<String> groups, Player player) {
            int i = groups.indexOf(this.groupName);
            if (i == -1 || i >= groups.size() - 1) {
                displayStateMessage(player);
                return ConfigurationBlockInstance.forState(state);
            }
            displayGroupMessage(player, groups.get(i + 1));
            return ConfigurationBlockInstance.forGroup(groups.get(i + 1));
        }

        @Override
        public List<BlockState> getValidStates() {
            return List.of();
        }

        @Override
        public @Nullable String getGroupId() {
            return this.groupName;
        }

        @Override
        public @Nullable TagKey<Block> getTag() {
            return null;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof GroupBlockInstance that && that.groupName.equals(this.groupName);
        }
    }

    private static class EmptyBlockInstance extends ConfigurationBlockInstance {
        private static final EmptyBlockInstance INSTANCE = new EmptyBlockInstance();
        public static final MapCodec<? extends ConfigurationBlockInstance> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public @NotNull ConfigurationBlockInstance cycle(BlockState state, List<TagKey<Block>> tags, List<String> groups, Player player) {
            return INSTANCE;
        }

        @Override
        protected Type getType() {
            return Type.EMPTY;
        }

        @Override
        public boolean isValid(BlockState state) {
            return true;
        }

        @Override
        public List<BlockState> getValidStates() {
            return List.of();
        }

        @Override
        public @Nullable String getGroupId() {
            return null;
        }

        @Override
        public @Nullable TagKey<Block> getTag() {
            return null;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }
    }

    private static void displayStateMessage(Player player) {
        player.displayClientMessage(Component.translatable("mb.structure.configurator.select_state"), true);
    }

    private static void displayTagMessage(Player player, TagKey<Block> key) {
        player.displayClientMessage(Component.translatable("mb.structure.configurator.select_tag", key.location().toString()), true);
    }

    private static void displayGroupMessage(Player player, String s) {
        player.displayClientMessage(Component.translatable("mb.structure.configurator.select_group", s), true);
    }
}
