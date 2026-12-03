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

package me.fallenbreath.tmcexporter.metric.collect;

import io.prometheus.metrics.core.metrics.Gauge;
import io.prometheus.metrics.core.metrics.Histogram;
import io.prometheus.metrics.model.registry.MultiCollector;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import me.fallenbreath.tmcexporter.config.TmcExporterConfig;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.common.GamePhase;
import me.fallenbreath.tmcexporter.metric.exporter.FabricCarpetExporter;
import me.fallenbreath.tmcexporter.metric.exporter.NetworkMetricExporter;
import me.fallenbreath.tmcexporter.metric.registry.ExporterMetrics;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.TickMetrics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class MetricCollector
{
	private static volatile MetricCollector instance;
	private final MinecraftServer server;
	private final MetricRegistry metrics = new MetricRegistry();
	private final SamplingTask[] tasks;
	private final long samplingIntervalNanos;
	private Long lastSampleStart;
	private volatile MetricSnapshots latestSample = MetricSnapshots.builder().build();
	public final ChunkCollector chunks;
	public final EntityCollector entities;
	public final BlockEntityCollector blockEntities;
	public final BlockEventCollector blockEvents;
	public final ScheduledTickCollector scheduledTicks;
	public final NetworkMetricExporter network;
	public final FabricCarpetExporter carpet;

	private final TimeCostRecorder<GamePhase> serverPhases = new TimeCostRecorder<>();
	private final Map<Level, TimeCostRecorder<GamePhase>> worldPhases = new HashMap<>();
	private final TickMetrics tickMetrics;
	private long tickStartNs;
	private boolean ticking;

	private MetricCollector(MinecraftServer server, int samplingIntervalSeconds)
	{
		this.server = server;
		this.samplingIntervalNanos = TimeUnit.SECONDS.toNanos(samplingIntervalSeconds);
		this.chunks = new ChunkCollector(this.metrics);
		this.entities = new EntityCollector(this.metrics);
		this.blockEntities = new BlockEntityCollector(this.metrics);
		this.blockEvents = new BlockEventCollector(this.metrics);
		this.scheduledTicks = new ScheduledTickCollector(this.metrics);
		this.network = new NetworkMetricExporter(this.metrics);
		this.carpet = new FabricCarpetExporter(this.metrics);
		ServerMetricsCollector basic = new ServerMetricsCollector(server, this.metrics);

		this.tickMetrics = new TickMetrics(this.metrics);
		Histogram duration = ExporterMetrics.sampleDuration(this.metrics);
		this.tasks = new SamplingTask[]{
				new SamplingTask("server", duration, basic::sample),
				new SamplingTask("chunks", duration, batch -> this.chunks.sample(server, batch)),
				new SamplingTask("entities", duration, batch -> this.entities.sample(server, batch)),
				new SamplingTask("block_entities", duration, batch -> this.blockEntities.sample(server, batch)),
				new SamplingTask("scheduled_ticks", duration, batch -> this.scheduledTicks.sample(server, batch)),
				new SamplingTask("block_events", duration, batch -> this.blockEvents.sample(server, batch))
		};
		this.metrics.register((MultiCollector)() -> this.latestSample);
	}

	private void sampleIfDue()
	{
		long clock = System.nanoTime();
		if (this.lastSampleStart != null && clock - this.lastSampleStart < this.samplingIntervalNanos)
		{
			return;
		}
		this.lastSampleStart = clock;

		MetricSnapshots.Builder result = MetricSnapshots.builder();
		Gauge timestamps = ExporterMetrics.lastSampleSuccessTimestamp();
		for (SamplingTask task : this.tasks)
		{
			task.sample(result, timestamps);
		}
		this.latestSample = result.metricSnapshot(timestamps.collect()).build();
	}

	public static void start(MinecraftServer server)
	{
		if (!TmcExporterConfig.isEnabled())
		{
			return;
		}
		MetricCollector service = new MetricCollector(server, TmcExporterConfig.getInstance().samplingIntervalSeconds);
		FabricCarpetExporter.installSpawnTracking();
		instance = service;
		MetricRegistry.REGISTRY = service.metrics;
	}

	public static void stop()
	{
		if (instance == null)
		{
			return;
		}
		instance = null;
		MetricRegistry.REGISTRY = new MetricRegistry();
	}

	public static Optional<MetricCollector> current()
	{
		return Optional.ofNullable(instance);
	}

	public static Optional<TimeCostRecorder<GamePhase>> serverPhases()
	{
		return current().map(service -> service.serverPhases);
	}

	public static Optional<TimeCostRecorder<GamePhase>> worldPhases(Level world)
	{
		return current().map(service -> service.worldPhases.computeIfAbsent(world, unused -> new TimeCostRecorder<>()));
	}

	public void tickStart()
	{
		this.tickStartNs = System.nanoTime();
		this.ticking = true;
	}

	public void simulationTick()
	{
		this.tickMetrics.gameTicks.inc();
		this.scheduledTicks.finishGameTick(this.server);
	}

	public void tickEnd()
	{
		if (!this.ticking)
		{
			return;
		}
		this.ticking = false;
		this.tickMetrics.serverTicks.inc();
		this.flushPhases("", this.serverPhases);
		this.worldPhases.forEach((world, phases) -> this.flushPhases(Dimension.of(world).toString(), phases));
		this.sampleIfDue();
		this.tickMetrics.tickDuration.observe((System.nanoTime() - this.tickStartNs) / 1e9);
	}

	private void flushPhases(String dimension, TimeCostRecorder<GamePhase> phases)
	{
		phases.forEach((phase, nanos) -> this.tickMetrics.phaseSeconds.labelValues(dimension, phase.toString()).inc(nanos / 1e9));
		phases.timeCost.clear();
	}
}
