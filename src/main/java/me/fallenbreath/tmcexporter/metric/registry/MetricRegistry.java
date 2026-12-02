/*
 * This file is part of the TMC Exporter project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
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

import io.prometheus.metrics.core.metrics.Counter;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.model.registry.PrometheusRegistry;

public class MetricRegistry extends PrometheusRegistry
{
	public static final String PREFIX = "tmcexporter_";

	// HTTP readers keep the registry for the duration of one scrape.
	public static volatile MetricRegistry REGISTRY = new MetricRegistry();

	public Gauge gauge(String name, String help, String... labels)
	{
		return Gauge.builder().name(PREFIX + name).help(help).labelNames(labels).register(this);
	}

	public Counter counter(String name, String help, String... labels)
	{
		return Counter.builder().name(PREFIX + name).help(help).labelNames(labels).register(this);
	}

	public Histogram histogram(String name, String help, double[] bounds, String... labels)
	{
		return Histogram.builder().name(PREFIX + name).help(help).labelNames(labels)
				.classicUpperBounds(bounds).classicOnly().register(this);
	}
}
