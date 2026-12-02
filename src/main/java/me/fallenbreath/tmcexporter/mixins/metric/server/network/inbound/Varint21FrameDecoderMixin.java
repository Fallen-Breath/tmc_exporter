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
import me.fallenbreath.tmcexporter.metric.collect.PacketInfo;
import net.minecraft.network.Varint21FrameDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//#if MC >= 1.20.2
import org.spongepowered.asm.mixin.injection.ModifyVariable;
//#else
//$$ import org.spongepowered.asm.mixin.injection.ModifyArg;
//#endif

@Mixin(Varint21FrameDecoder.class)
public abstract class Varint21FrameDecoderMixin
{
	//#if MC >= 1.20.2
	@ModifyVariable(
			method = "decode",
			at = @At(
					value = "FIELD",
					target = "Lnet/minecraft/network/Varint21FrameDecoder;monitor:Lnet/minecraft/network/BandwidthDebugMonitor;",
					ordinal = 0
			)
	)
	//#else
	//$$ @ModifyArg(
	//$$ 		method = "decode",
	//$$ 		at = @At(
	//$$ 				value = "INVOKE",
	//$$ 				target = "Lio/netty/buffer/ByteBuf;readBytes(I)Lio/netty/buffer/ByteBuf;",
	//$$ 				remap = false
	//$$ 		)
	//$$ )
	//#endif
	private int network_recordInboundTrafficSize(int packetSize, @Local(argsOnly = true) ChannelHandlerContext ctx)
	{
		PacketInfo info = new PacketInfo();
		int headerSize = PacketInfo.getVarIntSize(packetSize);
		info.headerSize = headerSize;
		info.packetSize = packetSize;
		info.packetRawSize = packetSize;  // fallback value
		ctx.channel().attr(PacketInfo.ATTR_PACKET_INFO_INBOUND).set(info);
		return packetSize;
	}
}
