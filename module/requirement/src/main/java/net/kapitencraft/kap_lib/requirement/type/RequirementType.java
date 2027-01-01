package net.kapitencraft.kap_lib.requirement.type;

import net.kapitencraft.kap_lib.core.io.serialization.DataPackSerializer;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

@MethodsReturnNonnullByDefault
public interface RequirementType<T> {
    RegistryReqType<Item> ITEM = RegistryReqType.registry("item", BuiltInRegistries.ITEM, Registries.ITEM);
    RegistryReqType<Block> BLOCK = RegistryReqType.registry("block", BuiltInRegistries.BLOCK, Registries.BLOCK);
    RegistryReqType<MobEffect> MOB_EFFECT = RegistryReqType.registry("mob_effect", BuiltInRegistries.MOB_EFFECT, Registries.MOB_EFFECT);
    RegistryReqType<VillagerProfession> VILLAGER_PROFESSION = RegistryReqType.registry("villager_profession", BuiltInRegistries.VILLAGER_PROFESSION, Registries.VILLAGER_PROFESSION);

    DataPackSerializer<T> serializer();

    String getName();
}
