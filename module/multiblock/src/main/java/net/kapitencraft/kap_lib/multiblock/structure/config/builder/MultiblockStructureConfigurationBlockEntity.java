package net.kapitencraft.kap_lib.multiblock.structure.config.builder;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.kapitencraft.kap_lib.core.LibConstants;
import net.kapitencraft.kap_lib.core.helpers.IOHelper;
import net.kapitencraft.kap_lib.multiblock.network.C2S.UpdateQuantifiersPacket;
import net.kapitencraft.kap_lib.multiblock.registry.MBBlockEntityTypes;
import net.kapitencraft.kap_lib.multiblock.registry.MBBlocks;
import net.kapitencraft.kap_lib.multiblock.structure.config.MultiblockStructureConfiguration;
import net.kapitencraft.kap_lib.multiblock.structure.config.SectionQuantifier;
import net.kapitencraft.kap_lib.multiblock.structure.config.SpacialData;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.client.MultiblockStructureConfigurationEditScreen;
import net.minecraft.FileUtil;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

@MethodsReturnNonnullByDefault
public class MultiblockStructureConfigurationBlockEntity extends BlockEntity {
    private static final LevelResource CONFIGURATION_STORAGE = new LevelResource("generated");
    private static final Codec<Map<String, MultiblockStructureConfiguration.BlockGroup>> GROUPS_CODEC = Codec.unboundedMap(
            Codec.STRING, MultiblockStructureConfiguration.BlockGroup.CODEC
    );
    private static final Codec<Map<BlockPos, MultiblockStructureConfiguration.BlockInstance>> INSTANCES_CODEC = Codec.unboundedMap(
            Codec.STRING.xmap(Long::valueOf, String::valueOf).xmap(BlockPos::of, BlockPos::asLong),
            MultiblockStructureConfiguration.BlockInstance.CODEC
    );
    private static final Codec<Map<Direction.Axis, List<SectionQuantifier>>> QUANTIFIERS_CODEC = Codec.unboundedMap(
            Direction.Axis.CODEC,
            SectionQuantifier.CODEC.listOf()
    );

    @Nullable
    private ResourceLocation structureName;
    private BlockPos structurePos = new BlockPos(0, 1, 0);
    private Vec3i structureSize = Vec3i.ZERO;
    private boolean ignoreEntities = true;
    private Mode mode = Mode.SAVE;
    private final Map<BlockPos, MultiblockStructureConfiguration.BlockInstance> instances = new HashMap<>();
    private final Map<String, MultiblockStructureConfiguration.BlockGroup> groups = new HashMap<>();
    private final Map<Direction.Axis, List<SectionQuantifier>> sectionQuantifiers = new EnumMap<>(Direction.Axis.class);

    //region client data
    public @Nullable Direction.Axis selectedQuantifierAxis = null;
    int selectedQuantifierIdx = -1;
    public BlockPos selectedBP;
    //endregion

    public MultiblockStructureConfigurationBlockEntity(BlockPos pos, BlockState blockState) {
        super(MBBlockEntityTypes.MULTIBLOCK_STRUCTURE_CONFIG.get(), pos, blockState);
    }

    public @Nullable MultiblockStructureConfiguration.BlockInstance getInfo(BlockPos relative) {
        return instances.get(relative);
    }

    public Vec3i getStructureSize() {
        return structureSize;
    }

    public void setStructureSize(Vec3i size) {
        this.structureSize = size;
    }

    public BlockPos getRelativeStructurePos() {
        return this.structurePos;
    }

    public void setStructurePos(BlockPos structurePos) {
        this.structurePos = structurePos;
    }

    public String getStructureName() {
        return this.structureName == null ? "" : this.structureName.toString();
    }

    public boolean hasStructureName() {
        return this.structureName != null;
    }

    public void setStructureName(@Nullable String structureName) {
        this.setStructureName(StringUtil.isNullOrEmpty(structureName) ? null : ResourceLocation.tryParse(structureName));
    }

    public void setStructureName(@Nullable ResourceLocation structureName) {
        this.structureName = structureName;
    }

    public List<SectionQuantifier> getQuantifiers(Direction.Axis axis) {
        return this.sectionQuantifiers.computeIfAbsent(axis, v -> new ArrayList<>());
    }

    public boolean detectSize() {
        if (this.mode != Mode.SAVE) {
            return false;
        } else {
            BlockPos blockpos = this.getBlockPos();
            int i = 80;
            BlockPos blockpos1 = new BlockPos(blockpos.getX() - i, this.level.getMinBuildHeight(), blockpos.getZ() - i);
            BlockPos blockpos2 = new BlockPos(blockpos.getX() + i, this.level.getMaxBuildHeight() - 1, blockpos.getZ() + i);
            Stream<BlockPos> stream = this.getRelatedCorners(blockpos1, blockpos2);
            return calculateEnclosingBoundingBox(blockpos, stream)
                    .filter(
                            p_155790_ -> {
                                int j = p_155790_.maxX() - p_155790_.minX();
                                int k = p_155790_.maxY() - p_155790_.minY();
                                int l = p_155790_.maxZ() - p_155790_.minZ();
                                if (j > 1 && k > 1 && l > 1) {
                                    this.structurePos = new BlockPos(
                                            p_155790_.minX() - blockpos.getX() + 1, p_155790_.minY() - blockpos.getY() + 1, p_155790_.minZ() - blockpos.getZ() + 1
                                    );
                                    this.structureSize = new Vec3i(j - 1, k - 1, l - 1);
                                    this.setChanged();
                                    BlockState blockstate = this.level.getBlockState(blockpos);
                                    this.level.sendBlockUpdated(blockpos, blockstate, blockstate, 3);
                                    return true;
                                } else {
                                    return false;
                                }
                            }
                    )
                    .isPresent();
        }
    }

    private static Optional<BoundingBox> calculateEnclosingBoundingBox(BlockPos pos, Stream<BlockPos> relatedCorners) {
        Iterator<BlockPos> iterator = relatedCorners.iterator();
        if (!iterator.hasNext()) {
            return Optional.empty();
        } else {
            BlockPos blockpos = iterator.next();
            BoundingBox boundingbox = new BoundingBox(blockpos);
            if (iterator.hasNext()) {
                iterator.forEachRemaining(boundingbox::encapsulate);
            } else {
                boundingbox.encapsulate(pos);
            }

            return Optional.of(boundingbox);
        }
    }

    private Stream<BlockPos> getRelatedCorners(BlockPos minPos, BlockPos maxPos) {
        return BlockPos.betweenClosedStream(minPos, maxPos)
                .filter(p_272561_ -> this.level.getBlockState(p_272561_).is(MBBlocks.MULTIBLOCK_STRUCTURE_CONFIG.get()))
                .map(this.level::getBlockEntity)
                .filter(MultiblockStructureConfigurationBlockEntity.class::isInstance)
                .map(MultiblockStructureConfigurationBlockEntity.class::cast)
                .filter(configurationBlockEntity -> configurationBlockEntity.mode == Mode.CORNER && Objects.equals(this.structureName, configurationBlockEntity.structureName))
                .map(BlockEntity::getBlockPos);
    }

    //region data
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("name", this.getStructureName());
        tag.putInt("sizeX", this.structureSize.getX());
        tag.putInt("sizeY", this.structureSize.getY());
        tag.putInt("sizeZ", this.structureSize.getZ());
        tag.putInt("posX", this.structurePos.getX());
        tag.putInt("posY", this.structurePos.getY());
        tag.putInt("posZ", this.structurePos.getZ());
        tag.putString("mode", this.mode.toString());
        tag.putBoolean("ignoreEntities", this.ignoreEntities);
        DataResult<Tag> quantifiersResult = QUANTIFIERS_CODEC.encodeStart(NbtOps.INSTANCE, this.sectionQuantifiers);
        quantifiersResult.result().ifPresent(t -> tag.put("quantifiers", t));
        DataResult<Tag> groupsResult = GROUPS_CODEC.encodeStart(NbtOps.INSTANCE, this.groups);
        groupsResult.result().ifPresent(t -> tag.put("groups", t));
        DataResult<Tag> instancesResult = INSTANCES_CODEC.encodeStart(NbtOps.INSTANCE, this.instances);
        instancesResult.result().ifPresent(t -> tag.put("instances", t));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.setStructureName(tag.getString("name"));
        int i = Mth.clamp(tag.getInt("posX"), -48, 48);
        int j = Mth.clamp(tag.getInt("posY"), -48, 48);
        int k = Mth.clamp(tag.getInt("posZ"), -48, 48);
        this.structurePos = new BlockPos(i, j, k);
        int l = Mth.clamp(tag.getInt("sizeX"), 0, 48);
        int i1 = Mth.clamp(tag.getInt("sizeY"), 0, 48);
        int j1 = Mth.clamp(tag.getInt("sizeZ"), 0, 48);
        this.structureSize = new Vec3i(l, i1, j1);
        try {
            this.mode = Mode.valueOf(tag.getString("mode"));
        } catch (IllegalArgumentException illegalargumentexception) {
            this.mode = Mode.SAVE;
        }

        this.ignoreEntities = tag.getBoolean("ignoreEntities");

        DataResult<Map<Direction.Axis, List<SectionQuantifier>>> quantifiersResult = QUANTIFIERS_CODEC.parse(NbtOps.INSTANCE, tag.get("quantifiers"));
        quantifiersResult.result().ifPresent(this::handleLoadQuantifiers);
        DataResult<Map<String, MultiblockStructureConfiguration.BlockGroup>> groupsResult = GROUPS_CODEC.parse(NbtOps.INSTANCE, tag.get("groups"));
        groupsResult.result().ifPresent(this.groups::putAll);
        DataResult<Map<BlockPos, MultiblockStructureConfiguration.BlockInstance>> instancesResult = INSTANCES_CODEC.parse(NbtOps.INSTANCE, tag.get("instances"));
        instancesResult.result().ifPresent(this.instances::putAll);
    }

    private void handleLoadQuantifiers(Map<Direction.Axis, List<SectionQuantifier>> axisListMap) {
        axisListMap.forEach((axis, quantifiers) -> {
            this.sectionQuantifiers.computeIfAbsent(axis, k -> new ArrayList<>()).addAll(quantifiers);
        });
    }
    //endregion

    public boolean usedBy(Player player) {
        if (!player.canUseGameMasterBlocks()) {
            return false;
        } else {
            if (player.level().isClientSide) {
                //TODO get to a server-save place
                Minecraft.getInstance().setScreen(new MultiblockStructureConfigurationEditScreen(this));
            }

            return true;
        }
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public boolean saveStructure() {
        if (this.structureName != null && this.level instanceof ServerLevel serverLevel) {
            SpacialData<MultiblockStructureConfiguration.BlockInstance> data = createData();
            Map<Direction.Axis, List<SectionQuantifier>> quantifierInstances = new EnumMap<>(Direction.Axis.class);
            MultiblockStructureConfiguration configuration = new MultiblockStructureConfiguration(this.groups, quantifierInstances, data, null); //TODO
            Path dirPath = serverLevel.getServer().getWorldPath(CONFIGURATION_STORAGE)
                    .resolve(this.structureName.getNamespace())
                    .resolve("mb_configs");
            Path resource = FileUtil.createPathToResource(dirPath, this.structureName.getPath(), ".json");
            Path path1 = resource.getParent();
            if (path1 == null) {
                return false;
            } else {
                try {
                    Files.createDirectories(Files.exists(path1) ? path1.toRealPath() : path1);
                } catch (IOException ioexception) {
                    LibConstants.LOGGER.error("Failed to create parent directory: {}", path1);
                    return false;
                }

                IOHelper.saveFile(resource.toFile(), MultiblockStructureConfiguration.CODEC, configuration);
                return true;
            }
        }
        return false;
    }

    private SpacialData<MultiblockStructureConfiguration.BlockInstance> createData() {
        int[][][] data =
                new int[this.structureSize.getX()]
                        [this.structureSize.getY()]
                        [this.structureSize.getZ()];

        SpacialData<MultiblockStructureConfiguration.BlockInstance> spacialData = new SpacialData<>(
                this.structureSize,
                data,
                MultiblockStructureConfiguration.BlockInstance.getEmpty()
        );
        BlockPos pos = this.getBlockPos().offset(this.getRelativeStructurePos());
        Vec3i size = this.structureSize;
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    BlockPos offset = new BlockPos(x, y, z);
                    BlockPos blockPos = new BlockPos(pos.getX() + x,
                            pos.getY() + y,
                            pos.getZ() + z
                    );

                    if (this.instances.containsKey(offset)) {
                        spacialData.set(x, y, z, this.instances.get(offset));
                    } else {
                        BlockState state = this.level.getBlockState(blockPos);

                        if (!state.isEmpty()) {
                            spacialData.set(x, y, z, MultiblockStructureConfiguration.BlockInstance.forState(state));
                        }
                    }
                }
            }
        }

        return spacialData;
    }

    public Mode getMode() {
        return this.mode;
    }

    public boolean withinBounds(BlockPos pos) {
        BlockPos structureOrigin = getStructureOrigin();
        BlockPos end = structureOrigin.offset(this.structureSize);
        return pos.getX() >= structureOrigin.getX() && pos.getY() <= end.getX() &&
                pos.getY() >= structureOrigin.getY() && pos.getY() <= end.getY() &&
                pos.getZ() >= structureOrigin.getZ() && pos.getZ() <= end.getZ();
    }

    public void cycleState(BlockPos pos, Player player) {
        BlockPos structureOrigin = getStructureOrigin();
        BlockPos relative = pos.subtract(structureOrigin);
        MultiblockStructureConfiguration.BlockInstance instance = this.instances.get(relative);
        BlockState state = this.level.getBlockState(pos);
        List<TagKey<Block>> list = state.getBlockHolder().tags().toList();
        if (instance == null) {
            player.displayClientMessage(Component.translatable("mb.structure.configurator.select_tag", list.getFirst().location().toString()), true);
            this.instances.put(relative, MultiblockStructureConfiguration.BlockInstance.forTag(list.getFirst()));
        } else {
            instance = instance.cycle(state, list, this.groups.keySet().stream().toList(), player);
            if (instance.isState()) {
                this.instances.remove(relative);
            } else
                this.instances.put(relative, instance);
        }
        this.setChanged();
    }

    public BlockPos getStructureOrigin() {
        return this.getBlockPos().offset(this.structurePos);
    }

    public Map<String, MultiblockStructureConfiguration.BlockGroup> getGroups() {
        return this.groups;
    }

    public void selectOrCreateQuantifier(BlockPos clickedPos, Direction.Axis axis) {
        Vec3i relative = clickedPos.subtract(this.getStructureOrigin());
        this.selectedQuantifierAxis = axis;
        int offset = relative.get(axis);
        List<SectionQuantifier> quantifiers = this.getQuantifiers(axis);
        this.selectedQuantifierIdx = SectionQuantifier.findQuantifierIndex(offset, quantifiers);
        if (selectedQuantifierIdx == -1) { //no quantifier found
            selectedQuantifierIdx = quantifiers.size();
            quantifiers.add(new SectionQuantifier(1, -1, offset, offset, "Quantifier" + offset));
            PacketDistributor.sendToServer(new UpdateQuantifiersPacket(axis, quantifiers));
        }
    }

    public void unselectQuantifier() {
        this.selectedQuantifierAxis = null;
        this.selectedQuantifierIdx = -1;
    }

    public void updateQuantifier(int scrollDelta, int direction) {
        List<SectionQuantifier> quantifiers = this.getQuantifiers(this.selectedQuantifierAxis);

        SectionQuantifier quantifier = quantifiers.get(selectedQuantifierIdx);

        int fromIdx = quantifier.fromPosition();
        int toIdx = quantifier.toPosition();
        if (direction == -1) {
            fromIdx -= scrollDelta;
            fromIdx = Mth.clamp(fromIdx, 0, toIdx);
        } else {
            toIdx += scrollDelta;
            toIdx = Mth.clamp(toIdx, fromIdx, this.structureSize.get(selectedQuantifierAxis) - 1);
        }
        quantifiers.remove(selectedQuantifierIdx); //remove current quantifier
        for (int i = fromIdx; i <= toIdx; i++) {
            int quantifierIndex = SectionQuantifier.findQuantifierIndex(i, quantifiers);
            if (quantifierIndex != -1)
                quantifiers.remove(quantifierIndex);
        }
        selectedQuantifierIdx = quantifiers.size();
        quantifiers.add(new SectionQuantifier(1, -1, fromIdx, toIdx, "Quantifier" + fromIdx));
        PacketDistributor.sendToServer(new UpdateQuantifiersPacket(selectedQuantifierAxis, quantifiers));
    }

    public enum Mode implements StringRepresentable {
        SAVE,
        CORNER;

        public String getSerializedName() {
            return this.name().toLowerCase();
        }
    }

    public enum UpdateType implements StringRepresentable {
        UPDATE_DATA,
        SAVE_CONFIGURATION,
        SCAN_AREA;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase();
        }
    }
}