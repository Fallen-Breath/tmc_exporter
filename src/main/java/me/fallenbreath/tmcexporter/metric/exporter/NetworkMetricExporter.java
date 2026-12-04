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

package me.fallenbreath.tmcexporter.metric.exporter;

import io.prometheus.metrics.core.datapoints.CounterDataPoint;
import me.fallenbreath.tmcexporter.metric.collect.PacketInfo;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.NetworkMetrics;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.PacketFlow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//#if MC >= 1.20.5
import net.minecraft.network.protocol.PacketType;

import java.util.EnumMap;
//#else
//$$ import me.fallenbreath.tmcexporter.metric.common.LegacyPacketNames;
//#endif
//#if MC < 1.20.2
//$$ import java.util.Locale;
//#endif

public class NetworkMetricExporter
{
	private static final class Counters
	{
		private final CounterDataPoint packets;
		private final CounterDataPoint rawBytes;
		private final CounterDataPoint transferBytes;

		private Counters(CounterDataPoint packets, CounterDataPoint rawBytes, CounterDataPoint transferBytes)
		{
			this.packets = packets;
			this.rawBytes = rawBytes;
			this.transferBytes = transferBytes;
		}
	}

	private final NetworkMetrics metrics;
	//#if MC >= 1.20.5
	private final Map<ConnectionProtocol, Map<PacketType<?>, Counters>> protocols = new EnumMap<>(ConnectionProtocol.class);
	//#else
	//$$ private final Map<ConnectionProtocol, Map<Class<?>, Counters>> inbound = new ConcurrentHashMap<>();
	//$$ private final Map<ConnectionProtocol, Map<Class<?>, Counters>> outbound = new ConcurrentHashMap<>();
	//#endif

	public NetworkMetricExporter(MetricRegistry registry)
	{
		this.metrics = new NetworkMetrics(registry);
		//#if MC >= 1.20.5
		for (ConnectionProtocol protocol : ConnectionProtocol.values())
		{
			this.protocols.put(protocol, new ConcurrentHashMap<>());
		}
		//#endif
	}

	public void record(PacketInfo info)
	{
		//#if MC >= 1.20.5
		Counters counters = this.protocols.get(info.protocol).computeIfAbsent(
				info.type,
				type -> this.createCounters(type.flow(), info.protocol, type.id().toString())
		);
		//#else
		//$$ Map<ConnectionProtocol, Map<Class<?>, Counters>> direction = info.flow == PacketFlow.SERVERBOUND ? this.inbound : this.outbound;
		//$$ Counters counters = direction.computeIfAbsent(info.protocol, protocol -> new ConcurrentHashMap<>())
		//$$ 		.computeIfAbsent(info.packetClass, type -> this.createCounters(info.flow, info.protocol, LegacyPacketNames.get(type)));
		//#endif
		counters.packets.inc();
		counters.rawBytes.inc(info.packetRawSize + info.headerSize);
		counters.transferBytes.inc(info.packetSize + info.headerSize);
	}

	private Counters createCounters(PacketFlow flow, ConnectionProtocol protocol, String name)
	{
		String direction = flow == PacketFlow.SERVERBOUND ? "inbound" : "outbound";
		//#if MC >= 1.20.2
		String protocolName = protocol.id();
		//#else
		//$$ String protocolName = protocol == ConnectionProtocol.HANDSHAKING ? "handshake" : protocol.name().toLowerCase(Locale.ROOT);
		//#endif
		String[] labels = {direction, protocolName, name};
		return new Counters(this.metrics.packets.labelValues(labels), this.metrics.rawBytes.labelValues(labels), this.metrics.transferBytes.labelValues(labels));
	}
}
