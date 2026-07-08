package org.betterx.bclib.mixin.common;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = SurfaceRules.Context.class)
public interface SurfaceRulesContextAccessor {
    @Accessor(value = "blockX")
    int getBlockX();

    @Accessor(value = "blockY")
    int getBlockY();

    @Accessor(value = "blockZ")
    int getBlockZ();

    @Accessor(value = "surfaceDepth")
    int getSurfaceDepth();

    //In 26.2 the "biome" field is a lazily computed Holder<Biome> instead of a Supplier;
    //Context#getBiome() performs the lazy lookup, so invoke it to keep the old on-demand behavior.
    //remap = false: NeoForge runs with mojang mappings, and getBiome is new in 26.2
    @Invoker(value = "getBiome", remap = false)
    Holder<Biome> callGetBiome();

    @Accessor(value = "chunk")
    ChunkAccess getChunk();

    @Accessor(value = "noiseChunk")
    NoiseChunk getNoiseChunk();

    @Accessor(value = "stoneDepthAbove")
    int getStoneDepthAbove();

    @Accessor(value = "stoneDepthBelow")
    int getStoneDepthBelow();

    @Accessor(value = "lastUpdateY")
    long getLastUpdateY();

    @Accessor(value = "lastUpdateXZ")
    long getLastUpdateXZ();

    @Accessor(value = "randomState")
    RandomState getRandomState();
}
