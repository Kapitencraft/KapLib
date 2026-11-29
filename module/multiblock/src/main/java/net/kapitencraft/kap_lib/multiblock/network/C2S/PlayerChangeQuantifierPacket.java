package net.kapitencraft.kap_lib.multiblock.network.C2S;

import net.kapitencraft.kap_lib.core.LibConstants;
import net.kapitencraft.kap_lib.core.helpers.ExtraStreamCodecs;
import net.kapitencraft.kap_lib.multiblock.registry.MBItemComponentTypes;
import net.kapitencraft.kap_lib.multiblock.structure.config.SectionQuantifier;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PlayerChangeQuantifierPacket(Direction.Axis axis, int fromIdx, int toIdx) implements CustomPacketPayload {
    public static final Type<PlayerChangeQuantifierPacket> TYPE = new Type<>(LibConstants.res("player_change_quantifier"));
    public static final StreamCodec<? super RegistryFriendlyByteBuf, PlayerChangeQuantifierPacket> CODEC = StreamCodec.composite(
            ExtraStreamCodecs.enumCodec(Direction.Axis.values()), PlayerChangeQuantifierPacket::axis,
            ByteBufCodecs.VAR_INT, PlayerChangeQuantifierPacket::fromIdx,
            ByteBufCodecs.VAR_INT, PlayerChangeQuantifierPacket::toIdx,
            PlayerChangeQuantifierPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext iPayloadContext) {
        Player player = iPayloadContext.player();
        ItemStack mainHandItem = player.getMainHandItem();
        BlockPos pos = mainHandItem.get(MBItemComponentTypes.MB_STRUCTURE_CONFIGURATION_ANCHOR);
        if (pos == null) {
            LibConstants.LOGGER.warn("player {} attempted to change quantifier without holding valid configurator", player.getGameProfile().getName());
            return;
        }
        Level level = player.level();
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof MultiblockStructureConfigurationBlockEntity mscB)) {
            LibConstants.LOGGER.warn("player {} holds configurator connected wrongly", player.getGameProfile().getName());
            return;
        }
        List<SectionQuantifier> quantifiers = mscB.getQuantifiers(this.axis);

        for (int i = fromIdx; i <= toIdx; i++) {
            int quantifierIndex = SectionQuantifier.findQuantifierIndex(i, quantifiers);
            if (quantifierIndex != -1)
                quantifiers.remove(quantifierIndex);
        }
        quantifiers.add(new SectionQuantifier(1, -1, fromIdx, toIdx, "Quantifier" + fromIdx));
    }
}