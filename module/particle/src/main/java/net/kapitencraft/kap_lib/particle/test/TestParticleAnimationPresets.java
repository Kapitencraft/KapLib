package net.kapitencraft.kap_lib.particle.test;

import net.kapitencraft.kap_lib.core.LibConstants;
import net.kapitencraft.kap_lib.particle.animation.AnimationUtils;
import net.kapitencraft.kap_lib.particle.animation.core.ParticleAnimation;
import net.kapitencraft.kap_lib.particle.animation.elements.MoveAwayElement;
import net.kapitencraft.kap_lib.particle.animation.elements.RotateElement;
import net.kapitencraft.kap_lib.particle.animation.finalizers.RemoveParticleFinalizer;
import net.kapitencraft.kap_lib.particle.animation.spawners.RingSpawner;
import net.kapitencraft.kap_lib.particle.animation.target.pos.PositionTarget;
import net.kapitencraft.kap_lib.particle.animation.terminators.TimedTerminator;
import net.kapitencraft.kap_lib.particle.data.ParticlePresetProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.PackOutput;
import org.joml.Vector3f;

public class TestParticleAnimationPresets extends ParticlePresetProvider {
    public TestParticleAnimationPresets(PackOutput output) {
        super(output, PackOutput.Target.RESOURCE_PACK);
    }

    @Override
    public void register() {
        add(LibConstants.testRes("galaxy"), ParticleAnimation.builder()
                .spawn(RingSpawner.noHeight()
                        .setParticle(new DustParticleOptions(new Vector3f(0.2f, 0.2f, 0.4f), 1f))
                        .axis(Direction.Axis.Y)
                        .radius(0.01f)
                        .spawnCount(3)
                        .setTarget(PositionTarget.fixed("origin"))
                        .rotPerTick(2)
                )
                .spawnTime(ParticleAnimation.SpawnTime.always())
                .then(MoveAwayElement.builder().speed(.1f).target(PositionTarget.fixed("origin")).time(40))
                .finalizes(RemoveParticleFinalizer.builder())
                .terminatedWhen(TimedTerminator.seconds(10))
        );
        add(LibConstants.testRes("star"), AnimationUtils.star(5, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.FLAME, .25f, 5f, PositionTarget.fixed("origin"))
                .terminatedWhen(TimedTerminator.ticks(600))
                .finalizes(RemoveParticleFinalizer.builder())
                //.then(KeepAliveElement.forDuration(200))
                .then(RotateElement.builder()
                        .angle(1)
                        .axis(Direction.Axis.Y)
                        .pivot(PositionTarget.fixed("origin"))
                        .duration(600)
                )
        );
    }

    //sides : edges
    //20 : 12
    //12 : 20
    //4 : 8
}
