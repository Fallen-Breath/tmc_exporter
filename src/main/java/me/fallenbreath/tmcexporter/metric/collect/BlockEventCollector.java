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
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.BlockEventMetrics;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.blockevent.ServerLevelAccessor;
import me.fallenbreath.tmcexporter.utils.IdentifierUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.block.Block;

public class BlockEventCollector
{
	private final BlockEventMetrics metrics;

	public BlockEventCollector(MetricRegistry registry)
	{
		this.metrics = new BlockEventMetrics(registry);
	}

	public void added(ServerLevel level, Block block)
	{
		this.metrics.added.labelValues(Dimension.of(level).toString(), IdentifierUtils.of(block).toString()).inc();
	}

	public void removed(ServerLevel level, Block block, boolean success)
	{
		String dimension = Dimension.of(level).toString();
		String id = IdentifierUtils.of(block).toString();
		this.metrics.removed.labelValues(dimension, id).inc();
		if (success)
		{
			this.metrics.succeeded.labelValues(dimension, id).inc();
		}
	}

	public void sample(MinecraftServer server, MetricRegistry batch)
	{
		Gauge count = BlockEventMetrics.count(batch);
		for (ServerLevel level : server.getAllLevels())
		{
			Object2IntOpenHashMap<Block> totals = new Object2IntOpenHashMap<>();
			for (BlockEventData event : ((ServerLevelAccessor)level).getBlockEvents())
			{
				totals.addTo(event.block(), 1);
			}
			String dimension = Dimension.of(level).toString();
			totals.forEach((block, amount) -> count.labelValues(dimension, IdentifierUtils.of(block).toString()).set(amount));
		}
	}
}
