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

package me.fallenbreath.tmcexporter.mixins.metric.server.network.inbound;

import com.llamalad7.mixinextras.sugar.Local;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import me.fallenbreath.tmcexporter.metric.collect.stats.server.NetworkStats;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

//#if MC >= 1.20.5
import net.minecraft.network.ProtocolInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//#else
//$$ import net.minecraft.network.ConnectionProtocol;
//#endif

@Mixin(PacketDecoder.class)
public abstract class PacketDecoderMixin
{
	//#if MC >= 1.20.5
	@Shadow @Final
	private ProtocolInfo<?> protocolInfo;
	//#endif

	@Inject(
			method = "decode",
			at = @At(
					value = "INVOKE",
					//#if MC >= 1.20.5
					target = "Lnet/minecraft/network/ProtocolSwapHandler;handleInboundTerminalPacket(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V"
					//#else
					//$$ target = "Lnet/minecraft/network/ProtocolSwapHandler;swapProtocolIfNeeded(Lio/netty/util/Attribute;Lnet/minecraft/network/protocol/Packet;)V"
					//#endif
			)
	)
	private void network_recordInboundTrafficId(
			CallbackInfo ci,
			@Local(argsOnly = true) ChannelHandlerContext ctx,
			//#if MC < 1.20.5
			//$$ @Local ConnectionProtocol.CodecData<?> codec,
			//#endif
			@Local Packet<?> packet)
	{
		Attribute<NetworkStats.PacketInfo> attr = ctx.channel().attr(NetworkStats.ATTR_PACKET_INFO_INBOUND);
		Optional.ofNullable(attr.get()).ifPresent(info -> {
			//#if MC >= 1.20.5
			info.protocol = this.protocolInfo.id();
			info.type = packet.type();
			//#else
			//$$ info.codec = codec;
			//$$ info.packetClass = packet.getClass();
			//#endif
			NetworkStats.record(info);
		});
		attr.set(null);
	}
}
