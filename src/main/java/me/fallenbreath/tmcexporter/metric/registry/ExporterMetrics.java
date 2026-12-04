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

package me.fallenbreath.tmcexporter.metric.registry;

import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;

public final class ExporterMetrics
{
	private ExporterMetrics()
	{
	}

	public static Gauge exporterInformation(MetricRegistry metrics)
	{
		return metrics.gauge("exporter_information", "Exporter name and version.", "name", "version");
	}

	public static Histogram sampleDuration(MetricRegistry registry)
	{
		return registry.histogram(
				"sample_duration_seconds", "Main thread sampling time.",
				new double[]{0.0001, 0.0005, 0.001, 0.005, 0.010, 0.025, 0.050, 0.100, 0.500, 1}, "task"
		);
	}

	public static Gauge lastSampleSuccessTimestamp()
	{
		return Gauge.builder().name(MetricRegistry.PREFIX + "sample_last_success_timestamp_seconds")
				.help("Unix timestamp of the published sample.").labelNames("task").build();
	}
}
