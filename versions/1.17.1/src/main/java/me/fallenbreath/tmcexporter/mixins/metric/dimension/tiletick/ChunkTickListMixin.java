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
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;

/**
 *          mc >  1.17.1: subproject 1.21.4 (main project)
 * 1.15.2 < mc <= 1.17.1: subproject 1.17.1                 <--------
 *          mc <= 1.15.2: subproject 1.15.2
 */
@Mixin(ChunkTickList.class)
public abstract class ChunkTickListMixin<T>
{
	// The copyOut consumer calls destination.scheduleTick for this one packed entry.
	@ModifyArg(
			method = "copyOut",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V",
					remap = false
			)
	)
	private Consumer<ChunkTickList.ScheduledTick<T>> restorePackedTick(
			Consumer<ChunkTickList.ScheduledTick<T>> schedule, @Local(argsOnly = true) TickList<T> destination)
	{
		return tick -> TileTickScheduler.restore(destination, tick.pos, tick.type, () -> schedule.accept(tick));
	}
}
