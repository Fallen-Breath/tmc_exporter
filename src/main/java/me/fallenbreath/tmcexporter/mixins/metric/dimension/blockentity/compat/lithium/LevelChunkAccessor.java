/*
 * This file is part of the TMC Exporter project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
 *
 * TechMetrics is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TechMetrics is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TechMetrics.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.tmcexporter.mixins.metric.dimension.blockentity.compat.lithium;

import org.spongepowered.asm.mixin.Mixin;

//#if MC >= 1.17
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tmcexporter.utils.ModIds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
//#else
//$$ import me.fallenbreath.tmcexporter.utils.mixin.DummyClass;
//#endif

//#if MC >= 1.17
@Restriction(require = @Condition(ModIds.lithium))
@Mixin(LevelChunk.class)
//#else
//$$ @Mixin(DummyClass.class)
//#endif
public interface LevelChunkAccessor
{
	//#if MC >= 1.17
	@Accessor
	Map<BlockPos, TickingBlockEntity> getTickersInLevel();
	//#endif
}
