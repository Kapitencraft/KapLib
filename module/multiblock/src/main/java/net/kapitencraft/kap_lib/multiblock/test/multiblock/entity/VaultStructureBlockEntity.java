package net.kapitencraft.kap_lib.multiblock.test.multiblock.entity;

import net.kapitencraft.kap_lib.multiblock.structure.impl.MultiblockStructureBE;
import net.kapitencraft.kap_lib.multiblock.structure.match.MultiblockStructureMatch;
import net.kapitencraft.kap_lib.multiblock.test.registry.TestBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class VaultStructureBlockEntity extends MultiblockStructureBE {
    public static final ResourceLocation VAULT_CONTAINER_ID = ResourceLocation.fromNamespaceAndPath("test", "vault_container");
    public static final BlockCapability<IItemHandler, Void> CONTAINER = BlockCapability.createVoid(VAULT_CONTAINER_ID, IItemHandler.class);

    public VaultStructureBlockEntity(BlockPos pos, BlockState blockState) {
        super(TestBlockEntityTypes.VAULT.get(), pos, blockState);
    }

    private ItemStackHandler items = new ItemStackHandler();

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        if (this.isManagerBE()) {
            items.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        if (this.isManagerBE()) {
            tag.put("Inventory", items.serializeNBT(registries));
        }

        super.saveAdditional(tag, registries);
    }

    @Override
    public void initialize(MultiblockStructureMatch match) {
        this.items = new ItemStackHandler(match.getSize().volume() * 27);
        super.initialize(match);
    }

    public IItemHandler createItemCapability(Void ignored) {
        return this.items;
    }
}
