package net.kapitencraft.kap_lib.requirement.test;

import net.kapitencraft.kap_lib.requirement.conditions.DimensionReqCondition;
import net.kapitencraft.kap_lib.requirement.datagen.RequirementProvider;
import net.kapitencraft.kap_lib.requirement.type.RequirementType;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.function.Consumer;

public class TestRequirementProviders {

    public static void registerAll(Consumer<GatherDataEvent.DataProviderFromOutput<DataProvider>> valueSink) {
        valueSink.accept(VillagerProfessions::new);
        valueSink.accept(Items::new);
    }

    private static class VillagerProfessions extends RequirementProvider<VillagerProfession> {

        protected VillagerProfessions(PackOutput output) {
            super(output, "test", RequirementType.VILLAGER_PROFESSION);
        }

        @Override
        protected void register() {
            this.add(VillagerProfession.BUTCHER, new DimensionReqCondition(Level.END));
        }
    }

    private static class Items extends RequirementProvider<Item> {

        protected Items(PackOutput output) {
            super(output, "test", RequirementType.ITEM);
        }

        @Override
        protected void register() {
            this.add(net.minecraft.world.item.Items.NETHERITE_SWORD, new DimensionReqCondition(Level.NETHER));
        }
    }
}
