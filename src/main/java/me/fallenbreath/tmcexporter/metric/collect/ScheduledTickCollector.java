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

import io.prometheus.metrics.core.datapoints.CounterDataPoint;
import io.prometheus.metrics.core.datapoints.DistributionDataPoint;
import io.prometheus.metrics.core.metrics.Gauge;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.fallenbreath.tmcexporter.metric.common.TileTickKey;
import me.fallenbreath.tmcexporter.metric.common.TileTickType;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.ScheduledTickMetrics;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.LevelChunkTicksAccessor;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.LevelTicksAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.SavedTick;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class ScheduledTickCollector
{
	private final ScheduledTickMetrics metrics;
	private final Map<ServerLevel, WorldCounters> worlds = new HashMap<>();

	private static final class TypeCounters
	{
		private final CounterDataPoint scheduled;
		private final CounterDataPoint executed;
		private final TileTickType type;

		private TypeCounters(CounterDataPoint scheduled, CounterDataPoint executed, TileTickType type)
		{
			this.scheduled = scheduled;
			this.executed = executed;
			this.type = type;
		}
	}

	private class WorldCounters
	{
		private final String dimension;
		private final Map<Object, TypeCounters> types = new IdentityHashMap<>();
		private final long[] thisTick = new long[TileTickType.values().length];
		private final DistributionDataPoint[] distributions = new DistributionDataPoint[this.thisTick.length];

		private WorldCounters(ServerLevel level)
		{
			this.dimension = level.dimension().location().toString();
			for (TileTickType type : TileTickType.values())
			{
				this.distributions[type.ordinal()] = metrics.perTick.labelValues(this.dimension, type.toString());
			}
		}

		private TypeCounters counters(Object object)
		{
			TileTickKey key = TileTickKey.ofTileTickObject(object);
			if (key == null)
			{
				return null;
			}
			String[] labels = {this.dimension, key.type.toString(), key.id.toString()};
			return new TypeCounters(metrics.scheduled.labelValues(labels), metrics.executed.labelValues(labels), key.type);
		}
	}

	public ScheduledTickCollector(MetricRegistry registry)
	{
		this.metrics = new ScheduledTickMetrics(registry);
	}

	public void record(ServerLevel level, Object type, boolean executed)
	{
		if (level == null)
		{
			return;
		}
		WorldCounters world = this.worlds.computeIfAbsent(level, WorldCounters::new);
		TypeCounters counters = world.types.computeIfAbsent(type, world::counters);
		if (counters == null)
		{
			return;
		}
		if (executed)
		{
			counters.executed.inc();
			world.thisTick[counters.type.ordinal()]++;
		}
		else
		{
			counters.scheduled.inc();
		}
	}

	public void finishGameTick(MinecraftServer server)
	{
		for (ServerLevel level : server.getAllLevels())
		{
			WorldCounters world = this.worlds.computeIfAbsent(level, WorldCounters::new);
			for (int i = 0; i < world.thisTick.length; i++)
			{
				world.distributions[i].observe(world.thisTick[i]);
				world.thisTick[i] = 0;
			}
		}
	}

	public void sample(MinecraftServer server, MetricRegistry batch)
	{
		Gauge count = ScheduledTickMetrics.pending(batch);
		Gauge byId = ScheduledTickMetrics.pendingById(batch);
		for (ServerLevel level : server.getAllLevels())
		{
			String dimension = level.dimension().location().toString();
			for (TileTickType type : TileTickType.values())
			{
				long total = 0;
				Object2IntOpenHashMap<Object> totals = new Object2IntOpenHashMap<>();
				for (LevelChunkTicks<?> container : ((LevelTicksAccessor<?>)type.getLevelTicks(level)).getAllContainers().values())
				{
					total += container.count();
					LevelChunkTicksAccessor<?> ticks = (LevelChunkTicksAccessor<?>)container;
					List<? extends SavedTick<?>> pending = ticks.getPendingTicks();
					if (pending != null)
					{
						pending.forEach(tick -> totals.addTo(tick.type(), 1));
					}
					ticks.getTickQueue().forEach(tick -> totals.addTo(tick.type(), 1));
				}
				count.labelValues(dimension, type.toString()).set(total);
				totals.forEach((object, n) -> {
					TileTickKey key = TileTickKey.ofTileTickObject(object);
					if (key != null)
					{
						byId.labelValues(dimension, type.toString(), key.id.toString()).set(n);
					}
				});
			}
		}
	}
}
