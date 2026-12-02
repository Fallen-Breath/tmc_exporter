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

package me.fallenbreath.tmcexporter.metric.registry.jvm;

import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.GaugeWithCallback;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

import java.util.function.LongSupplier;

public final class JvmMetrics
{
	private JvmMetrics()
	{
	}

	public static Gauge information(MetricRegistry metrics)
	{
		return metrics.gauge("jvm_information", "Java runtime name and version.", "name", "version");
	}

	public static void heapUsed(MetricRegistry metrics, LongSupplier bytes)
	{
		memoryGauge(metrics, "heap_used", bytes);
	}

	public static void heapCommitted(MetricRegistry metrics, LongSupplier bytes)
	{
		memoryGauge(metrics, "heap_committed", bytes);
	}

	public static void heapMax(MetricRegistry metrics, LongSupplier bytes)
	{
		memoryGauge(metrics, "heap_max", bytes);
	}

	public static void nonHeapUsed(MetricRegistry metrics, LongSupplier bytes)
	{
		memoryGauge(metrics, "non_heap_used", bytes);
	}

	private static void memoryGauge(MetricRegistry metrics, String kind, LongSupplier bytes)
	{
		GaugeWithCallback.builder().name(MetricRegistry.PREFIX + "jvm_" + kind + "_bytes")
				.help("JVM " + kind + " memory in bytes.").callback(cb -> cb.call(bytes.getAsLong())).register(metrics);
	}
}
