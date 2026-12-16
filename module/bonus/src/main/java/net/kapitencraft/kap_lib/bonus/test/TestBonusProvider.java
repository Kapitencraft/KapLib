package net.kapitencraft.kap_lib.bonus.test;

import com.google.common.collect.ImmutableMultimap;
import net.kapitencraft.kap_lib.bonus.datagen.BonusProvider;
import net.kapitencraft.kap_lib.bonus.type.AttributeModifiersBonusEffect;
import net.kapitencraft.kap_lib.core.LibConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class TestBonusProvider extends BonusProvider {
    /**
     * creates a new BonusProvider
     *
     * @param output             the data output
     * @param pLookupProvider    access to the registries
     * @param existingFileHelper existing file helper
     */
    public TestBonusProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> pLookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, "test", pLookupProvider, existingFileHelper);
    }

    @Override
    public void register() {
        ImmutableMultimap.Builder<Holder<Attribute>, AttributeModifier> midasTouchModifiers = new ImmutableMultimap.Builder<>();
        midasTouchModifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(LibConstants.testRes("midas_touch"), 3, AttributeModifier.Operation.ADD_VALUE));
        createSetBonus("midas_touch").setBonus(new AttributeModifiersBonusEffect(midasTouchModifiers.build()))
                .slot(EquipmentSlot.HEAD, Items.GOLDEN_HELMET)
                .slot(EquipmentSlot.CHEST, Items.GOLDEN_CHESTPLATE)
                .slot(EquipmentSlot.LEGS, Items.GOLDEN_LEGGINGS)
                .slot(EquipmentSlot.FEET, Items.GOLDEN_BOOTS)
                .slot(EquipmentSlot.MAINHAND, Items.GOLDEN_SWORD, Items.GOLDEN_AXE);
    }
}
