/*
 * This file is part of the TMC Exporter project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
 *
 * TechMetrics is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TechMetrics is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TechMetrics.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.tmcexporter.mixins.metric.server.timecost;

import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.common.GamePhase;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin
{
	@Inject(
			method = "tickServer", at = {
					@At("HEAD"),
					@At("TAIL")
			}
	)
	private void timeCost_clearPhase(CallbackInfo ci)
	{
		// ensure the recorder state is correct, in case something bad happened
		MetricCollector.serverPhases().ifPresent(phases -> phases.reset());
	}

	@Inject(
			//#if MC >= 1.21.3
			method = "autoSave",
			//#else
			//$$ method = "tickServer",
			//#endif
			at = @At(
					value = "CONSTANT",
					args = "stringValue=Autosave started"
			)
	)
	private void timeCost_autoSaveStart(CallbackInfo ci)
	{
		MetricCollector.serverPhases().ifPresent(phases -> phases.push(GamePhase.AUTO_SAVE));
	}

	@Inject(
			//#if MC >= 1.21.3
			method = "autoSave",
			//#else
			//$$ method = "tickServer",
			//#endif
			at = @At(
					value = "CONSTANT",
					args = "stringValue=Autosave finished"
			)
	)
	private void timeCost_autoSaveEnd(CallbackInfo ci)
	{
		MetricCollector.serverPhases().ifPresent(phases -> phases.pop(GamePhase.AUTO_SAVE));
	}

	@Inject(
			//#if MC >= 1.21.11
			//$$ method = {"processPacketsAndTick", "waitUntilNextTick"},
			//#elseif MC >= 1.21.9
			//$$ method = {"runServer", "waitUntilNextTick"},
			//#else
			method = "waitUntilNextTick",
			//#endif
			//#if MC >= 1.21.9
			//$$ at = {
			//$$ 		@At(
			//$$ 				value = "INVOKE",
			//$$ 				target = "Lnet/minecraft/network/PacketProcessor;processQueuedPackets()V"
			//$$ 		),
			//$$ 		@At(
			//$$ 				value = "INVOKE",
			//$$ 				target = "Lnet/minecraft/server/MinecraftServer;runAllTasks()V"
			//$$ 		)
			//$$ }
			//#else
			at = @At("HEAD")
			//#endif
	)
	private void timeCost_asyncTaskStart(CallbackInfo ci)
	{
		MetricCollector.serverPhases().ifPresent(phases -> phases.push(GamePhase.ASYNC_TASK));
	}

	@Inject(
			//#if MC >= 1.21.11
			//$$ method = {"processPacketsAndTick", "waitUntilNextTick"},
			//#elseif MC >= 1.21.9
			//$$ method = {"runServer", "waitUntilNextTick"},
			//#else
			method = "waitUntilNextTick",
			//#endif
			//#if MC >= 1.21.9
			//$$ at = {
			//$$ 		@At(
			//$$ 				value = "INVOKE",
			//$$ 				target = "Lnet/minecraft/network/PacketProcessor;processQueuedPackets()V",
			//$$ 				shift = At.Shift.AFTER
			//$$ 		),
			//$$ 		@At(
			//$$ 				value = "INVOKE",
			//$$ 				target = "Lnet/minecraft/server/MinecraftServer;runAllTasks()V",
			//$$ 				shift = At.Shift.AFTER
			//$$ 		)
			//$$ }
			//#else
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/MinecraftServer;runAllTasks()V",
					shift = At.Shift.AFTER
			)
			//#endif
	)
	private void timeCost_asyncTaskEnd(CallbackInfo ci)
	{
		MetricCollector.serverPhases().ifPresent(phases -> phases.pop(GamePhase.ASYNC_TASK));
	}
}
