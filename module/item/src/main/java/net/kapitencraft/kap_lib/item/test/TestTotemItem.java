package net.kapitencraft.kap_lib.item.test;

import net.kapitencraft.kap_lib.item.combat.totem.AbstractTotemItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class TestTotemItem extends AbstractTotemItem {
    protected TestTotemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean onUse(LivingEntity living, DamageSource source) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            living.setHealth(20);
            living.setDeltaMovement(0, 12, 0);
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600));
            living.hurtMarked = true;
            return true;
        }
        return false;
    }
}
