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

import io.prometheus.metrics.core.datapoints.DistributionDataPoint;
import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import me.fallenbreath.tmcexporter.TmcExporterMod;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

import java.util.function.Consumer;

public final class SamplingTask
{
	private final String name;
	private final Consumer<MetricRegistry> sampler;
	private final DistributionDataPoint duration;
	private MetricSnapshots latest;
	private double timestampSeconds;

	public SamplingTask(String name, Histogram duration, Consumer<MetricRegistry> sampler)
	{
		this.name = name;
		this.sampler = sampler;
		this.duration = duration.labelValues(name);
	}

	public void sample(MetricSnapshots.Builder result, Gauge timestamps)
	{
		long startNs = System.nanoTime();
		try
		{
			MetricRegistry batch = new MetricRegistry();
			this.sampler.accept(batch);
			this.latest = batch.scrape();
			this.timestampSeconds = System.currentTimeMillis() / 1000.0;
		}
		catch (RuntimeException e)
		{
			TmcExporterMod.LOGGER.error("Failed to sample " + this.name, e);
		}
		finally
		{
			this.duration.observe((System.nanoTime() - startNs) / 1e9);
		}
		if (this.latest != null)
		{
			this.latest.forEach(result::metricSnapshot);
			timestamps.labelValues(this.name).set(this.timestampSeconds);
		}
	}
}
