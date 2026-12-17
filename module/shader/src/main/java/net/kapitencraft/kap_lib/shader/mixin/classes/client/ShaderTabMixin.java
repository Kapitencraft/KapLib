package net.kapitencraft.kap_lib.shader.mixin.classes.client;

import net.kapitencraft.kap_lib.shader.gallery.ShaderTabLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * adds the collapsible group headers to the shader gallery tab. only applied on development clients
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class ShaderTabMixin {
    @Shadow private static CreativeModeTab selectedTab;
    @Shadow private float scrollOffs;
    @Unique private final ShaderTabLayout kapLib$layout = new ShaderTabLayout();

    @Inject(method = {"selectTab", "refreshCurrentTabContents"}, at = @At("RETURN"))
    private void kapLib$rebuild(CallbackInfo ci) {
        scrollOffs = kapLib$layout.rebuild((CreativeModeInventoryScreen) (Object) this, selectedTab, scrollOffs);
    }

    @Inject(method = "renderLabels", at = @At("TAIL"))
    private void kapLib$headers(GuiGraphics gui, int x, int y, CallbackInfo ci) {
        kapLib$layout.draw((CreativeModeInventoryScreen) (Object) this, scrollOffs, gui, x, y);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void kapLib$toggle(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        var screen = (CreativeModeInventoryScreen) (Object) this;
        if (button == 0 && kapLib$layout.toggle(screen, scrollOffs, x, y)) {
            scrollOffs = kapLib$layout.rebuild(screen, selectedTab, scrollOffs);
            cir.setReturnValue(true);
        }
    }
}
