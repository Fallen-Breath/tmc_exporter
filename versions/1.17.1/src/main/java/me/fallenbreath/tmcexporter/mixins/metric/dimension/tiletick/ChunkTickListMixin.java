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

package me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick;

import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.tmcexporter.metric.collect.fake.TileTickScheduler;
import net.minecraft.world.level.ChunkTickList;
import net.minecraft.world.level.TickList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 *          mc >  1.17.1: subproject 1.21.4 (main project)
 * 1.15.2 < mc <= 1.17.1: subproject 1.17.1                 <--------
 *          mc <= 1.15.2: subproject 1.15.2
 */
@Mixin(ChunkTickList.class)
public abstract class ChunkTickListMixin
{
	// ChunkTickList.copyOut calls scheduleTick in its forEach lambda.
	@Inject(
			method = "method_26369",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/TickList;scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;ILnet/minecraft/world/level/TickPriority;)V"
			)
	)
	private static void markRestoredTick(CallbackInfo ci, @Local(argsOnly = true) TickList<?> destination)
	{
		TileTickScheduler.markNextTickAsRestored(destination);
	}
}
