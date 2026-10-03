package com.hhunter.stardredger.registry;

import com.hhunter.stardredger.StarDredger;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Particle types added by StarDredger.
 *
 * Atributes:
 *     PARTICLE_TYPES: Deferred register of the mod's particle types.
 *     FISHING_SPOT_GLOW: Rising sparkle that marks fishing spots.
 *     HALLUCINATED_EYE: Glowing eye staring from the water at a maddened player.
 */
public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, StarDredger.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> FISHING_SPOT_GLOW =
            PARTICLE_TYPES.register("fishing_spot_glow", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HALLUCINATED_EYE =
            PARTICLE_TYPES.register("hallucinated_eye", () -> new SimpleParticleType(true));

    private ModParticles() {
    }
}
