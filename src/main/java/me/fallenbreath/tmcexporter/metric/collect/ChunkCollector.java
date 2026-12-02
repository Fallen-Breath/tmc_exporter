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
import me.fallenbreath.tmcexporter.metric.common.ChunkStatus;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.ChunkMetrics;
import me.fallenbreath.tmcexporter.mixins.access.ChunkMapAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;

public class ChunkCollector
{
	private final ChunkMetrics metrics;

	public ChunkCollector(MetricRegistry registry)
	{
		this.metrics = new ChunkMetrics(registry);
	}

	public void added(ServerLevel level)
	{
		this.metrics.added.labelValues(Dimension.of(level).toString()).inc();
	}

	public void removed(ServerLevel level)
	{
		this.metrics.removed.labelValues(Dimension.of(level).toString()).inc();
	}

	public void sample(MinecraftServer server, MetricRegistry batch)
	{
		Gauge count = ChunkMetrics.count(batch);
		for (ServerLevel level : server.getAllLevels())
		{
			int[] totals = new int[ChunkStatus.values().length];
			for (ChunkHolder holder : ((ChunkMapAccessor)level.getChunkSource().chunkMap).getUpdatingChunkMap().values())
			{
				totals[ChunkStatus.fromTicketLevel(holder.getTicketLevel()).ordinal()]++;
			}
			for (ChunkStatus status : ChunkStatus.values())
			{
				count.labelValues(Dimension.of(level).toString(), status.toString()).set(totals[status.ordinal()]);
			}
		}
	}
}
