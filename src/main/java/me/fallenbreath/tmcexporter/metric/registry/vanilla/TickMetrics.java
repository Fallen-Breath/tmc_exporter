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
import io.prometheus.metrics.core.metrics.Histogram;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

public final class TickMetrics
{
	public final Counter serverTicks;
	public final Counter gameTicks;
	public final Counter phaseSeconds;
	public final Histogram tickDuration;

	public TickMetrics(MetricRegistry registry)
	{
		this.serverTicks = registry.counter("server_tick_count", "Completed server loop ticks.");
		this.gameTicks = registry.counter("game_tick_count", "Completed simulation ticks.");
		this.phaseSeconds = registry.counter("game_phase_seconds", "Time spent in each tick phase.", "dimension", "phase");
		this.tickDuration = registry.histogram(
				"game_tick_cost", "Server tick work duration in seconds.",
				new double[]{0.002, 0.005, 0.010, 0.015, 0.020, 0.030, 0.040, 0.050, 0.060, 0.080, 0.100, 0.150, 0.200, 0.300, 0.500, 1, 2, 5, 10}
		);
	}
}
