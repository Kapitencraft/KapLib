package net.kapitencraft.kap_lib.multiblock.network;

import net.kapitencraft.kap_lib.multiblock.MultiblockModule;
import net.kapitencraft.kap_lib.multiblock.network.C2S.PlayerChangeQuantifierPacket;
import net.kapitencraft.kap_lib.multiblock.network.C2S.SetMultiblockStructureConfigurationBlockDataPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = MultiblockModule.MODULE_ID)
public class MBMessages {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(SetMultiblockStructureConfigurationBlockDataPacket.TYPE, SetMultiblockStructureConfigurationBlockDataPacket.STREAM_CODEC, SetMultiblockStructureConfigurationBlockDataPacket::handle);
        registrar.playToClient(PlayerChangeQuantifierPacket.TYPE, PlayerChangeQuantifierPacket.CODEC, PlayerChangeQuantifierPacket::handle);
    }
}