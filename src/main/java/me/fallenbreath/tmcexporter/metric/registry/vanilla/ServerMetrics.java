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

import io.prometheus.metrics.core.metrics.Gauge;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

public final class ServerMetrics
{
	private ServerMetrics()
	{
	}

	public static Gauge information(MetricRegistry metrics)
	{
		return metrics.gauge("server_information", "Server world name.", "world_name");
	}

	public static Gauge startTime(MetricRegistry metrics)
	{
		return metrics.gauge("server_start_time_seconds", "Server start time in Unix seconds.");
	}

	public static Gauge playerCount(MetricRegistry batch)
	{
		return batch.gauge("player_count", "Online players.");
	}

	public static Gauge playerMax(MetricRegistry batch)
	{
		return batch.gauge("player_max", "Player limit.");
	}

	public static Gauge gameTime(MetricRegistry batch)
	{
		return batch.gauge("game_game_time", "Overworld game time in ticks.");
	}

	public static Gauge dayTime(MetricRegistry batch)
	{
		return batch.gauge("game_day_time", "Overworld day time in ticks.");
	}
}
