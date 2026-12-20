package net.kapitencraft.kap_lib.multiblock.test.multiblock.entity;

import net.kapitencraft.kap_lib.multiblock.structure.impl.MultiblockStructureBE;
import net.kapitencraft.kap_lib.multiblock.structure.match.MultiblockStructureMatch;
import net.kapitencraft.kap_lib.multiblock.test.registry.TestBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class VaultStructureBlockEntity extends MultiblockStructureBE {

    public VaultStructureBlockEntity(BlockPos pos, BlockState blockState) {
        super(TestBlockEntityTypes.VAULT.get(), pos, blockState);
    }

    private NonNullList<ItemStack> items;

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        if (this.isManagerBE()) {
            int size = tag.getInt("Size");
            items = NonNullList.withSize(size, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag, items, registries);
        }
        super.loadAdditional(tag, registries);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        if (this.isManagerBE()) {
            tag.putInt("Size", this.items.size());
            ContainerHelper.saveAllItems(tag, this.items, registries);
        }

        super.saveAdditional(tag, registries);
    }

    @Override
    public void initialize(MultiblockStructureMatch match) {
        this.items = NonNullList.withSize(match.getSize().volume(), ItemStack.EMPTY);
        super.initialize(match);
    }
}
