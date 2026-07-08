package org.betterx.bclib.api.v2.levelgen.structures.templatesystem;

import org.betterx.bclib.util.BlocksHelper;
import org.betterx.bclib.util.MHelper;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import org.jetbrains.annotations.Nullable;

public class DestructionStructureProcessor implements StructureProcessor {
    public static final MapCodec<DestructionStructureProcessor> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.INT.optionalFieldOf("chance", 4).forGetter(p -> p.chance))
            .apply(instance, DestructionStructureProcessor::new));

    private int chance;

    public DestructionStructureProcessor() {
        this(4);
    }

    public DestructionStructureProcessor(int chance) {
        this.chance = chance;
    }

    public void setChance(int chance) {
        this.chance = chance;
    }

    @Override
    public StructureBlockInfo process(
            LevelReader worldView,
            BlockPos pos,
            BlockPos blockPos,
            StructureBlockInfo structureBlockInfo,
            StructureBlockInfo structureBlockInfo2,
            StructurePlaceSettings structurePlacementData,
            @Nullable StructureTemplate template
    ) {
        if (!BlocksHelper.isInvulnerable(
                structureBlockInfo2.state(),
                worldView,
                structureBlockInfo2.pos()
        ) && MHelper.RANDOM.nextInt(chance) == 0) {
            return null;
        }
        return structureBlockInfo2;
    }

    @Override
    public MapCodec<? extends StructureProcessor> codec() {
        return CODEC;
    }
}
