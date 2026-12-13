package net.kapitencraft.kap_lib.component.font.effect.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kapitencraft.kap_lib.component.ParamStorage;
import net.kapitencraft.kap_lib.component.font.effect.EffectSettings;
import net.kapitencraft.kap_lib.component.font.effect.GlyphEffect;
import net.kapitencraft.kap_lib.component.font.effect.GlyphEffects;
import net.kapitencraft.kap_lib.core.helpers.MathHelper;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class GlitchEffect extends GlyphEffect<GlitchEffect.GlitchEffectInstance> {

    @Override
    public void apply(EffectSettings settings, GlitchEffectInstance instance) {

        float time = Util.getMillis() / 1000f;
        float randomSeed = MathHelper.pseudoRandomFromSeed(time) * instance.duration;
        float slot = Mth.floor((time + randomSeed) / instance.duration);

        if (MathHelper.pseudoRandomFromSeed(settings.index * 42.1f + slot) < instance.chance) {
            settings.setRandomGlyph();
        }
    }

    @Override
    public GlitchEffectInstance createInstance(ParamStorage params) {
        float chance = params.getFloatParam(.5f, "c", "chance");
        float duration = params.getFloatParam(1, "d", "duration");
        return new GlitchEffectInstance(chance, duration);
    }

    @Override
    public MapCodec<GlitchEffectInstance> codec() {
        return GlitchEffectInstance.CODEC;
    }

    public record GlitchEffectInstance(float chance, float duration) implements GlyphEffect.EffectInstance {
        private static final MapCodec<GlitchEffectInstance> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                                Codec.FLOAT.fieldOf("chance").forGetter(GlitchEffectInstance::chance),
                                Codec.FLOAT.fieldOf("duration").forGetter(GlitchEffectInstance::duration)
                        )
                        .apply(i, GlitchEffectInstance::new)
        );

        @Override
        public @NotNull GlyphEffect<?> getEffect() {
            return GlyphEffects.GLITCH.get();
        }
    }
}
