package net.kapitencraft.kap_lib.item.test;

import net.kapitencraft.kap_lib.item.combat.LibSwordItem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.Tiers;
import org.jetbrains.annotations.NotNull;

public class TestSwordItem extends LibSwordItem {
    public TestSwordItem(Properties properties) {
        super(Tiers.DIAMOND, properties);
    }

    @Override
    public @NotNull ResourceKey<DamageType> getDamageType() {
        return DamageTypes.SONIC_BOOM;
    }
}
