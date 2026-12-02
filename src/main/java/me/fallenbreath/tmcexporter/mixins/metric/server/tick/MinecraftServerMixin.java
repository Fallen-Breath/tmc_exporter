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

package me.fallenbreath.tmcexporter.mixins.metric.server.tick;

import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC < 1.20.3
//$$ import me.fallenbreath.tmcexporter.utils.CarpetAccess;
//#endif

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin
{
	@Inject(method = "tickChildren", at = @At("TAIL"))
	private void onGameTick(CallbackInfo ci)
	{
		MinecraftServer server = (MinecraftServer)(Object)this;
		//#if MC >= 1.20.3
		if (server.tickRateManager().runsNormally())
		//#else
		//$$ if (CarpetAccess.checkServerRunsNormally(server))
		//#endif
		{
			MetricCollector.current().ifPresent(MetricCollector::simulationTick);
		}
	}
}
