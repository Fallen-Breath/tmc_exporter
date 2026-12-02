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

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import me.fallenbreath.tmcexporter.metric.collect.PacketInfo;
import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin
{
	@ModifyExpressionValue(
			method = "decode",
			at = @At(
					value = "INVOKE",
					//#if MC >= 1.20.2
					target = "Lnet/minecraft/network/VarInt;read(Lio/netty/buffer/ByteBuf;)I",
					//#else
					//$$ target = "Lnet/minecraft/network/FriendlyByteBuf;readVarInt()I",
					//#endif
					ordinal = 0
			)
	)
	private int network_recordInboundRawSize(
			int uncompressedSize,
			@Local(argsOnly = true) ChannelHandlerContext ctx,
			@Local(argsOnly = true) ByteBuf buf
	)
	{
		Optional.ofNullable(ctx.channel().attr(PacketInfo.ATTR_PACKET_INFO_INBOUND).get()).ifPresent(info -> {
			int compressHeaderSize = PacketInfo.getVarIntSize(uncompressedSize);
			if (uncompressedSize == 0)
			{
				info.packetRawSize = compressHeaderSize + buf.readableBytes();
			}
			else
			{
				info.packetRawSize = compressHeaderSize + uncompressedSize;
			}
		});
		return uncompressedSize;
	}
}
