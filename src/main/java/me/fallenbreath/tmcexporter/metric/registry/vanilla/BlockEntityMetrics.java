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

public final class BlockEntityMetrics
{
	public final Counter added;
	public final Counter removed;

	public BlockEntityMetrics(MetricRegistry registry)
	{
		this.added = registry.counter("dimension_tile_entity_added", "Block entities added to loaded chunks.", "dimension", "id");
		this.removed = registry.counter("dimension_tile_entity_removed", "Block entities removed from loaded chunks.", "dimension", "id");
	}

	public static Gauge loaded(MetricRegistry batch)
	{
		return batch.gauge("dimension_block_entities", "Loaded block entities.", "dimension", "id");
	}

	public static Gauge registeredTickers(MetricRegistry batch)
	{
		return batch.gauge("dimension_block_entity_tickers", "Registered block entity tickers.", "dimension", "id");
	}
}
