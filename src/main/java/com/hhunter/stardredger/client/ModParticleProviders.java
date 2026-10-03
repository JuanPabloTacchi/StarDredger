package com.hhunter.stardredger.client;

import com.hhunter.stardredger.registry.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * Client-side behaviour and looks of StarDredger's particles.
 */
public final class ModParticleProviders {
    private static final int FULL_BRIGHT = 0xF000F0;

    private ModParticleProviders() {
    }

    /**
     * Registers the providers that create each particle.
     *
     * Args:
     *     event: Particle provider registration event.
     */
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.FISHING_SPOT_GLOW.get(), sprites -> (type, level, x, y, z, dx, dy, dz) ->
                new SpotGlowParticle(level, x, y, z, dy, sprites));
        event.registerSpriteSet(ModParticles.HALLUCINATED_EYE.get(), sprites -> (type, level, x, y, z, dx, dy, dz) ->
                new EyeParticle(level, x, y, z, sprites));
    }

    /**
     * Sparkle that drifts up from a fishing spot, glowing even in daylight, and fades out.
     */
    static class SpotGlowParticle extends TextureSheetParticle {
        SpotGlowParticle(ClientLevel level, double x, double y, double z, double upwardSpeed, SpriteSet sprites) {
            super(level, x, y, z);
            pickSprite(sprites);
            lifetime = 20 + random.nextInt(15);
            quadSize = 0.12F + random.nextFloat() * 0.06F;
            xd = (random.nextDouble() - 0.5) * 0.01;
            yd = upwardSpeed;
            zd = (random.nextDouble() - 0.5) * 0.01;
            gravity = 0.0F;
            hasPhysics = false;
        }

        @Override
        public void tick() {
            super.tick();
            alpha = 1.0F - Mth.square((float) age / lifetime);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        protected int getLightColor(float partialTick) {
            return FULL_BRIGHT;
        }
    }

    /**
     * Unmoving glowing eye; short-lived, so the caller keeps re-spawning it while the eye stays open.
     */
    static class EyeParticle extends TextureSheetParticle {
        EyeParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            pickSprite(sprites);
            lifetime = 5;
            quadSize = 0.14F;
            gravity = 0.0F;
            hasPhysics = false;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        protected int getLightColor(float partialTick) {
            return FULL_BRIGHT;
        }
    }
}
