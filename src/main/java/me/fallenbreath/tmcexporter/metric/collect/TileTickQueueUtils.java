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
import me.fallenbreath.tmcexporter.metric.common.TileTickType;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.ChunkTileTickListAccessor;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.TileTickListAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;

import java.util.List;

/**
 * mc >  1.17.1: subproject 1.21.4 (main project)  <--------
 * mc <= 1.17.1: subproject 1.17.1
 */
public final class TileTickQueueUtils
{
	private TileTickQueueUtils()
	{
	}

	public static Object2LongOpenHashMap<Object> countByType(ServerLevel level)
	{
		Object2LongOpenHashMap<Object> counts = new Object2LongOpenHashMap<>();
		for (TileTickType type : TileTickType.values())
		{
			for (LevelChunkTicks<?> container : ((TileTickListAccessor<?>)type.getLevelTicks(level)).getAllContainers().values())
			{
				ChunkTileTickListAccessor<?> ticks = (ChunkTileTickListAccessor<?>)container;
				List<? extends SavedTick<?>> pending = ticks.getPendingTicks();
				if (pending != null)
				{
					pending.forEach(tick -> counts.addTo(tick.type(), 1));
				}
				ticks.getTickQueue().forEach(tick -> counts.addTo(tick.type(), 1));
			}
		}
		return counts;
	}
}
