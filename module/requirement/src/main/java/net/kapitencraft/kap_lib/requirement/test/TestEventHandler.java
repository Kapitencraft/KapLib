package net.kapitencraft.kap_lib.requirement.test;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber
public class TestEventHandler {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        TestRequirementProviders.registerAll(event::createProvider);
    }
}
