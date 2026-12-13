package net.kapitencraft.kap_lib.component.font.effect;

import com.mojang.blaze3d.font.GlyphInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * class to keep all information for the glyph.
 */
public class EffectSettings {
    public float r, g, b, a, x, y;
    public boolean isShadow = false;
    public int index;
    public @Nullable RenderType renderType;
    public BakedGlyph glyph;
    private FontSet fontSet;
    private Font.DisplayMode displayMode;
    private GlyphInfo glyphInfo;

    public ResourceLocation getTexture() {
        return glyph.getTextureLocation();
    }

    public void setGlyph(char c) {
        glyph = fontSet.getGlyph(c);
        renderType = glyph.renderType(displayMode);
    }

    public void setRandomGlyph() {
        glyph = fontSet.getRandomGlyph(glyphInfo);
        renderType = glyph.renderType(displayMode);
    }

    @ApiStatus.Internal
    public void setFontInfo(FontSet set, Font.DisplayMode displayMode, GlyphInfo glyphInfo) {
        this.fontSet = set;
        this.displayMode = displayMode;
        this.glyphInfo = glyphInfo;
    }
}