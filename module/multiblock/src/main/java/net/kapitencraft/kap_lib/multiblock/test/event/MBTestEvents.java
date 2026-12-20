package net.kapitencraft.kap_lib.multiblock.test.event;

import net.kapitencraft.kap_lib.multiblock.registry.MBBlockEntityTypes;
import net.kapitencraft.kap_lib.multiblock.test.multiblock.entity.VaultStructureBlockEntity;
import net.kapitencraft.kap_lib.multiblock.test.registry.TestBlockEntityTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber
public class MBTestEvents {

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(VaultStructureBlockEntity.CONTAINER, TestBlockEntityTypes.VAULT.get(), VaultStructureBlockEntity::createItemCapability);
    }
}
