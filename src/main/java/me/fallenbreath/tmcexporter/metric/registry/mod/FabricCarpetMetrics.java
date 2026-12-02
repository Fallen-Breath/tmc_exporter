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

package me.fallenbreath.tmcexporter.metric.registry.mod;

import io.prometheus.metrics.core.metrics.Counter;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

public final class FabricCarpetMetrics
{
	public final Counter hopper;
	public final Counter hopperItems;
	public final Counter full;
	public final Counter failed;
	public final Counter succeeded;
	public final Counter spawned;

	public FabricCarpetMetrics(MetricRegistry registry)
	{
		this.hopper = registry.counter("carpet_hopper_counter", "Items counted by Carpet.", "color");
		this.hopperItems = registry.counter("carpet_hopper_items", "Items counted by color and item.", "color", "id");
		this.full = registry.counter("carpet_spawn_tick_full", "Carpet mobcap-full rounds.", "dimension", "category");
		this.failed = registry.counter("carpet_spawn_tick_fail", "Failed Carpet spawning rounds.", "dimension", "category");
		this.succeeded = registry.counter("carpet_spawn_tick_succ", "Successful Carpet spawning rounds.", "dimension", "category");
		this.spawned = registry.counter("carpet_spawn_tick_spawn", "Mobs reported spawned by Carpet.", "dimension", "category");
	}
}
