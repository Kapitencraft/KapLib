package net.kapitencraft.kap_lib.item.mixin.classes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.kapitencraft.kap_lib.item.combat.LibSwordItem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(DamageSources.class)
public abstract class DamageSourcesMixin {

    @Shadow
    public abstract DamageSource source(ResourceKey<DamageType> damageTypeKey, @Nullable Entity entity);

    @ModifyReturnValue(method = {"mobAttack"}, at = @At("RETURN"))
    public DamageSource extendDamageSourceMob(DamageSource original, @Local(argsOnly = true) LivingEntity mob) {
        ItemStack sword = mob.getWeaponItem();
        if (sword.getItem() instanceof LibSwordItem libSwordItem) {
            return source(libSwordItem.getDamageType(), mob);
        }
        return original;
    }

    @ModifyReturnValue(method = {"playerAttack"}, at = @At("RETURN"))
    public DamageSource extendDamageSourcePlayer(DamageSource original, @Local(argsOnly = true) Player player) {
        ItemStack sword = player.getWeaponItem();
        if (sword.getItem() instanceof LibSwordItem libSwordItem) {
            return source(libSwordItem.getDamageType(), player);
        }
        return original;
    }
}
