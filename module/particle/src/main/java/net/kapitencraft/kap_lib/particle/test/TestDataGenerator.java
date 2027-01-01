package net.kapitencraft.kap_lib.particle.test;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber
public class TestDataGenerator {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        event.createProvider(TestParticleAnimationPresets::new);
    }
}
