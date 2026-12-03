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

package me.fallenbreath.tmcexporter.metric.collect;

import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.shorts.ShortList;
import me.fallenbreath.tmcexporter.metric.collect.fake.ChunksWithLocalTileTicks;
import me.fallenbreath.tmcexporter.metric.common.TileTickType;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.ProtoTickListAccessor;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.TileTickListAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.ServerTickList;
import net.minecraft.world.level.TickList;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.ProtoTickList;

import java.util.function.Consumer;

//#if MC >= 1.16
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.ChunkTileTickListAccessor;
//#endif

/**
 * mc >  1.17.1: subproject 1.21.4 (main project)
 * mc <= 1.17.1: subproject 1.17.1                 <--------
 * <p>
 * Loaded chunks can hold ticks outside the dimension queue until {@link LevelChunk#unpackTicks()}.
 */
public final class TileTickQueueUtils
{
	public interface LithiumPendingTicks
	{
		void forEachPendingTickType$TMCE(Consumer<Object> consumer);
	}

	private TileTickQueueUtils()
	{
	}

	public static Object2LongOpenHashMap<Object> countByType(ServerLevel level)
	{
		Object2LongOpenHashMap<Object> counts = new Object2LongOpenHashMap<>();
		for (TileTickType type : TileTickType.values())
		{
			ServerTickList<?> scheduler = type.getLevelTicks(level);
			if (scheduler instanceof LithiumPendingTicks)
			{
				((LithiumPendingTicks)scheduler).forEachPendingTickType$TMCE(target -> counts.addTo(target, 1));
			}
			else
			{
				((TileTickListAccessor<?>)scheduler).getTickNextTickSet().forEach(tick -> counts.addTo(tick.getType(), 1));
			}
		}
		for (LevelChunk chunk : ((ChunksWithLocalTileTicks)level).getChunksWithLocalTileTicks$TMCE())
		{
			countLocalTicks(chunk.getBlockTicks(), chunk, TileTickType.BLOCK, counts);
			countLocalTicks(chunk.getLiquidTicks(), chunk, TileTickType.FLUID, counts);
		}
		return counts;
	}

	private static void countLocalTicks(TickList<?> list, LevelChunk chunk, TileTickType type, Object2LongOpenHashMap<Object> counts)
	{
		if (list instanceof ChunkTickList<?>)
		{
			//#if MC >= 1.16
			((ChunkTileTickListAccessor<?>)list).getTicks().forEach(tick -> counts.addTo(tick.type, 1));
			//#else
			//$$ ((ChunkTickList<?>)list).ticks().forEach(tick -> counts.addTo(tick.getType(), 1));
			//#endif
		}
		else if (list instanceof ProtoTickList<?>)
		{
			// ProtoTickList stores positions. LevelChunk.unpackTicks() looks up their types in the chunk.
			ShortList[] sections = ((ProtoTickListAccessor)list).getToBeTicked();
			for (int i = 0; i < sections.length; i++)
			{
				ShortList offsets = sections[i];
				if (offsets != null)
				{
					//#if MC >= 1.17
					int sectionY = chunk.getSectionYFromSectionIndex(i);
					//#else
					//$$ int sectionY = i;
					//#endif
					for (int j = 0; j < offsets.size(); j++)
					{
						BlockPos pos = ProtoChunk.unpackOffsetCoordinates(offsets.getShort(j), sectionY, chunk.getPos());
						Object target = type == TileTickType.BLOCK ? chunk.getBlockState(pos).getBlock() : chunk.getFluidState(pos).getType();
						counts.addTo(target, 1);
					}
				}
			}
		}
	}
}
