package net.kapitencraft.kap_lib.item.test;

import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TestItems {
    DeferredRegister.Items REGISTRY = DeferredRegister.createItems("test");

    DeferredItem<TestSwordItem> TEST_SWORD = REGISTRY.registerItem("sword", TestSwordItem::new);
    DeferredItem<TestTotemItem> TEST_TOTEM = REGISTRY.registerItem("totem", TestTotemItem::new);
}