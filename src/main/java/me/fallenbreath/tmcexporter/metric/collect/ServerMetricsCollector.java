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

import me.fallenbreath.tmcexporter.TmcExporterMod;
import me.fallenbreath.tmcexporter.metric.registry.ExporterMetrics;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.jvm.JvmMetrics;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.ServerMetrics;
import net.minecraft.server.MinecraftServer;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;

public final class ServerMetricsCollector
{
	private final MinecraftServer server;

	public ServerMetricsCollector(MinecraftServer server, MetricRegistry metrics)
	{
		this.server = server;
		ServerMetrics.information(metrics)
				.labelValues(server.getWorldData().getLevelName()).set(1);
		ExporterMetrics.exporterInformation(metrics)
				.labelValues(TmcExporterMod.MOD_NAME, TmcExporterMod.MOD_VERSION).set(1);
		ServerMetrics.startTime(metrics).set(System.currentTimeMillis() / 1000.0);
		JvmMetrics.information(metrics)
				.labelValues(System.getProperty("java.runtime.name", ""), System.getProperty("java.runtime.version", "")).set(1);

		MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
		JvmMetrics.heapUsed(metrics, () -> memory.getHeapMemoryUsage().getUsed());
		JvmMetrics.heapCommitted(metrics, () -> memory.getHeapMemoryUsage().getCommitted());
		JvmMetrics.heapMax(metrics, () -> memory.getHeapMemoryUsage().getMax());
		JvmMetrics.nonHeapUsed(metrics, () -> memory.getNonHeapMemoryUsage().getUsed());
	}

	public void sample(MetricRegistry batch)
	{
		ServerMetrics.playerCount(batch).set(this.server.getPlayerCount());
		ServerMetrics.playerMax(batch).set(this.server.getMaxPlayers());
		ServerMetrics.gameTime(batch).set(this.server.overworld().getGameTime());
		ServerMetrics.dayTime(batch).set(this.server.overworld().getDayTime());
	}
}
