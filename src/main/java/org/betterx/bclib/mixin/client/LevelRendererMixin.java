package org.betterx.bclib.mixin.client;

import org.betterx.bclib.interfaces.LevelRendererAccess;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.core.particles.ParticleOptions;


import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import org.jetbrains.annotations.Nullable;

@Mixin(value = LevelRenderer.class)
public abstract class LevelRendererMixin implements LevelRendererAccess {
    @Shadow
    @Final
    private RenderBuffers renderBuffers;

    @Nullable
    public Particle bcl_addParticle(
            ParticleOptions particleOptions,
            double x, double y, double z,
            double vx, double vy, double vz
    ) {
        //addParticleInternal was removed in 26.2; particle spawning now goes through the ParticleEngine
        return Minecraft.getInstance().particleEngine.createParticle(particleOptions, x, y, z, vx, vy, vz);
    }
}
