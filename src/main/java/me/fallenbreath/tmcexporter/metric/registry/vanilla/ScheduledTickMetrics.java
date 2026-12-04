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

package me.fallenbreath.tmcexporter.metric.registry.vanilla;

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

public final class ScheduledTickMetrics
{
	public final Counter scheduled;
	public final Counter executed;
	public final Histogram perTick;

	public ScheduledTickMetrics(MetricRegistry registry)
	{
		this.scheduled = registry.counter("dimension_tile_tick_scheduled", "Accepted scheduled ticks.", "dimension", "type", "id");
		this.executed = registry.counter("dimension_tile_tick_ticked", "Executed scheduled ticks.", "dimension", "type", "id");
		this.perTick = registry.histogram(
				"scheduled_ticks_per_game_tick", "Scheduled ticks executed per simulation tick.",
				new double[]{0, 1, 5, 10, 50, 100, 500, 1000, 10000, 65536}, "dimension", "type"
		);
	}

	public static Gauge pending(MetricRegistry batch)
	{
		return batch.gauge("scheduled_ticks_pending", "Queued scheduled ticks.", "dimension", "type");
	}

	public static Gauge pendingById(MetricRegistry batch)
	{
		return batch.gauge("dimension_tile_tick_count", "Queued scheduled ticks by registry id.", "dimension", "type", "id");
	}
}
