package net.kapitencraft.kap_lib.item.combat.totem;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/**
 * base class for totems.
 * overwrite {@link #onUse(LivingEntity, DamageSource)} to enable behaviour
 */
public abstract class AbstractTotemItem extends Item {
    protected AbstractTotemItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /**
     * method called whenever the player holding this totem dies
     * @param living the entity dying
     * @param source the source that caused the death
     * @return whether this totem saves the entity
     * //@implNote make sure to set the health of the entity above 0 when you save it, as otherwise the game will crash
     */
    public abstract boolean onUse(LivingEntity living, DamageSource source);
}
