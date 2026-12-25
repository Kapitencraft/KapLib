package net.kapitencraft.kap_lib.item.test;

import net.kapitencraft.kap_lib.item.ItemModule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ItemModule.MODULE_ID)
public class TestItemModule {

    public TestItemModule(IEventBus eventBus) {
        TestItems.REGISTRY.register(eventBus);
    }
}
