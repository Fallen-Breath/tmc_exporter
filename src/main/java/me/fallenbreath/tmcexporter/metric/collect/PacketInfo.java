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

import io.netty.util.AttributeKey;
import net.minecraft.network.ConnectionProtocol;

//#if MC >= 1.20.5
import net.minecraft.network.protocol.PacketType;
//#else
//$$ import net.minecraft.network.protocol.PacketFlow;
//#endif
//#if MC >= 1.20.2
import net.minecraft.network.VarInt;
//#else
//$$ import net.minecraft.network.FriendlyByteBuf;
//#endif

/**
 * Packet identity and byte counts collected by the Netty pipeline.
 */
public final class PacketInfo
{
	public static final AttributeKey<PacketInfo> ATTR_PACKET_INFO_INBOUND = AttributeKey.valueOf("me.fallenbreath.tmcexporter/packet_info_inbound");
	public static final AttributeKey<PacketInfo> ATTR_PACKET_INFO_OUTBOUND = AttributeKey.valueOf("me.fallenbreath.tmcexporter/packet_info_outbound");

	public int headerSize = 0;  // len(varint(packetBuf))
	public int packetSize = 0;  // len(packetBuf)
	public int packetRawSize = -1;  // len(packetBufUncompressed)
	public ConnectionProtocol protocol;
	//#if MC >= 1.20.5
	public PacketType<?> type;
	//#else
	//$$ public PacketFlow flow;
	//$$ public Class<?> packetClass;
	//#endif

	public static int getVarIntSize(int value)
	{
		//#if MC >= 1.20.2
		return VarInt.getByteSize(value);
		//#else
		//$$ return FriendlyByteBuf.getVarIntSize(value);
		//#endif
	}
}
