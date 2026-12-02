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

package me.fallenbreath.tmcexporter.mixins.hook;

import me.fallenbreath.tmcexporter.TmcExporterHooks;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin
{
	//#if MC >= 1.16
	@Inject(method = "runServer", at = @At("HEAD"))
	//#else
	//$$ @Inject(method = "run", at = @At("HEAD"), remap = false)
	//#endif
	private void serverStartHook(CallbackInfo ci)
	{
		TmcExporterHooks.onServerStart((MinecraftServer)(Object)this);
	}

	@Inject(method = "stopServer", at = @At("RETURN"))
	private void serverStopHook(CallbackInfo ci)
	{
		TmcExporterHooks.onServerStop();
	}

	//#if MC >= 1.21.11
	//$$ @Inject(method = "processPacketsAndTick", at = @At("HEAD"))
	//#elseif MC >= 1.21.9
	//$$ @Inject(
	//$$ 		method = "runServer",
	//$$ 		at = @At(
	//$$ 				value = "INVOKE",
	//$$ 				target = "Lcom/mojang/jtracy/DiscontinuousFrame;start()V",
	//$$ 				shift = At.Shift.AFTER,
	//$$ 				remap = false
	//$$ 		)
	//$$ )
	//#else
	@Inject(method = "tickServer", at = @At("HEAD"))
	//#endif
	private void serverTickStartHook(CallbackInfo ci)
	{
		TmcExporterHooks.onServerTickStart();
	}

	@Inject(
			method = "waitUntilNextTick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/MinecraftServer;managedBlock(Ljava/util/function/BooleanSupplier;)V"
			)
	)
	private void serverTickEndHook(CallbackInfo ci)
	{
		TmcExporterHooks.onServerTickEnd();
	}
}
