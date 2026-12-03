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

import io.prometheus.metrics.core.metrics.Gauge;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.BlockEntityMetrics;
import me.fallenbreath.tmcexporter.mixins.access.ChunkMapAccessor;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.blockentity.LevelAccessor;
import me.fallenbreath.tmcexporter.utils.IdentifierUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.HashMap;
import java.util.Map;

//#if MC >= 1.17
import me.fallenbreath.tmcexporter.mixins.metric.dimension.blockentity.compat.lithium.LevelChunkAccessor;
import me.fallenbreath.tmcexporter.utils.BlockEntityUtils;
import net.minecraft.world.level.block.entity.TickingBlockEntity;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
//#else
//$$ import java.util.HashSet;
//$$ import java.util.Set;
//#endif

public class BlockEntityCollector
{
	private final BlockEntityMetrics metrics;

	public BlockEntityCollector(MetricRegistry registry)
	{
		this.metrics = new BlockEntityMetrics(registry);
	}

	public void added(Level level, BlockEntity entity)
	{
		this.metrics.added.labelValues(Dimension.of(level).toString(), IdentifierUtils.of(entity.getType()).toString()).inc();
	}

	public void removed(Level level, BlockEntity entity)
	{
		this.metrics.removed.labelValues(Dimension.of(level).toString(), IdentifierUtils.of(entity.getType()).toString()).inc();
	}

	public void sample(MinecraftServer server, MetricRegistry batch)
	{
		Gauge loaded = BlockEntityMetrics.loaded(batch);
		Gauge registered = BlockEntityMetrics.registeredTickers(batch);
		for (ServerLevel level : server.getAllLevels())
		{
			Map<BlockEntityType<?>, int[]> totals = new HashMap<>();
			//#if MC >= 1.17
			Set<TickingBlockEntity> unboundTickers = Collections.newSetFromMap(new IdentityHashMap<>());
			for (TickingBlockEntity ticker : ((LevelAccessor)level).getBlockEntityTickers())
			{
				if (ticker.isRemoved())
				{
					continue;
				}
				BlockEntity entity = BlockEntityUtils.getBlockEntityFromTicker(ticker);
				if (entity != null)
				{
					totals.computeIfAbsent(entity.getType(), type -> new int[2])[1]++;
				}
				else
				{
					unboundTickers.add(ticker);
				}
			}
			//#endif
			for (ChunkHolder holder : ((ChunkMapAccessor)level.getChunkSource().chunkMap).getUpdatingChunkMap().values())
			{
				//#if MC >= 1.20.5
				LevelChunk chunk = holder.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).orElse(null);
				//#else
				//$$ LevelChunk chunk = holder.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).left().orElse(null);
				//#endif
				if (chunk != null)
				{
					for (BlockEntity entity : chunk.getBlockEntities().values())
					{
						totals.computeIfAbsent(entity.getType(), type -> new int[2])[0]++;
					}
					//#if MC >= 1.17
					if (!unboundTickers.isEmpty() && chunk instanceof LevelChunkAccessor)
					{
						((LevelChunkAccessor)chunk).getTickersInLevel().forEach((pos, ticker) -> {
							if (unboundTickers.remove(ticker))
							{
								BlockEntity entity = chunk.getBlockEntities().get(pos);
								if (entity != null && !entity.isRemoved())
								{
									totals.computeIfAbsent(entity.getType(), type -> new int[2])[1]++;
								}
							}
						});
					}
					//#endif
				}
			}
			//#if MC < 1.17
			//$$ // Level.tickBlockEntities() clears unloaded entries at its next invocation.
			//$$ Set<BlockEntity> unloading = new HashSet<>(((LevelAccessor)level).getBlockEntitiesToUnload());
			//$$ for (BlockEntity entity : level.tickableBlockEntities)
			//$$ {
			//$$ 	if (!entity.isRemoved() && !unloading.contains(entity))
			//$$ 	{
			//$$ 		totals.computeIfAbsent(entity.getType(), type -> new int[2])[1]++;
			//$$ 	}
			//$$ }
			//#endif
			String dimension = Dimension.of(level).toString();
			totals.forEach((type, counts) -> {
				String id = IdentifierUtils.of(type).toString();
				loaded.labelValues(dimension, id).set(counts[0]);
				registered.labelValues(dimension, id).set(counts[1]);
			});
		}
	}
}
