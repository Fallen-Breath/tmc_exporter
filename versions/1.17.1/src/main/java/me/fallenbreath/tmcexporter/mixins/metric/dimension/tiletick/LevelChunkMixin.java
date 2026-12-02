/*
 * This file is part of the TMC Exporter project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Fallen_Breath and contributors
 *
 * TMC Exporter is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TMC Exporter is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TMC Exporter.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick;

import me.fallenbreath.tmcexporter.metric.collect.fake.ChunksWithLocalTileTicks;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoTickList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * mc >  1.17.1: subproject 1.21.4 (main project)
 * mc <= 1.17.1: subproject 1.17.1                 <--------
 */
@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin
{
	@Shadow private boolean loaded;

	// A downgraded chunk can hold packed ticks until setLoaded(false) on actual unload.
	@Inject(method = {"setLoaded", "packTicks", "unpackTicks"}, at = @At("RETURN"))
	private void updateChunksWithLocalTileTicks(CallbackInfo ci)
	{
		LevelChunk chunk = (LevelChunk)(Object)this;
		if (chunk.getLevel() instanceof ChunksWithLocalTileTicks)
		{
			Set<LevelChunk> chunks = ((ChunksWithLocalTileTicks)chunk.getLevel()).getChunksWithLocalTileTicks$TMCE();
			if (this.loaded && (isLocalTickList$TMCE(chunk.getBlockTicks()) || isLocalTickList$TMCE(chunk.getLiquidTicks())))
			{
				chunks.add(chunk);
			}
			else
			{
				chunks.remove(chunk);
			}
		}
	}

	@Unique
	private static boolean isLocalTickList$TMCE(TickList<?> ticks)
	{
		return ticks instanceof ChunkTickList || ticks instanceof ProtoTickList;
	}
}
