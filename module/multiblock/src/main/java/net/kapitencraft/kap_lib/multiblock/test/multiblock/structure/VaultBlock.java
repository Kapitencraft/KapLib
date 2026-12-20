package net.kapitencraft.kap_lib.multiblock.test.multiblock.structure;

import com.mojang.serialization.MapCodec;
import net.kapitencraft.kap_lib.multiblock.structure.impl.MultiblockStructureBlock;
import net.kapitencraft.kap_lib.multiblock.test.multiblock.entity.VaultStructureBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VaultBlock extends MultiblockStructureBlock<VaultStructureBlockEntity> {

    public VaultBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable VaultStructureBlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new VaultStructureBlockEntity(blockPos, blockState);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return null;
    }
}
