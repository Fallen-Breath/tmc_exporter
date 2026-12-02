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
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

public final class BlockEventMetrics
{
	public final Counter added;
	public final Counter removed;
	public final Counter succeeded;

	public BlockEventMetrics(MetricRegistry registry)
	{
		this.added = registry.counter("dimension_block_event_added", "New block events queued.", "dimension", "id");
		this.removed = registry.counter("dimension_block_event_removed", "Block events dequeued for processing or discarded.", "dimension", "id");
		this.succeeded = registry.counter("dimension_block_event_ticked", "Successfully handled block events.", "dimension", "id");
	}

	public static Gauge count(MetricRegistry batch)
	{
		return batch.gauge("dimension_block_event_count", "Queued block events.", "dimension", "id");
	}
}
