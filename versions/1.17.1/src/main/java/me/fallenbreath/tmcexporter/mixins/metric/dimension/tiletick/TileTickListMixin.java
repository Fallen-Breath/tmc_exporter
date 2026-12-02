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
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.collect.fake.TileTickScheduler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerTickList;
import net.minecraft.world.level.TickNextTickData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * mc >  1.17.1: subproject 1.21.4 (main project)
 * mc <= 1.17.1: subproject 1.17.1                 <--------
 */
@Mixin(ServerTickList.class)
public abstract class TileTickListMixin<T> implements TileTickScheduler
{
	@Shadow @Final private ServerLevel level;
	@Shadow @Final private Set<TickNextTickData<T>> tickNextTickSet;
	@Unique private boolean nextTickIsRestored$TMCE;

	@Override
	public void markNextTickAsRestored$TMCE()
	{
		this.nextTickIsRestored$TMCE = true;
	}

	@Inject(method = "scheduleTick", at = @At("HEAD"))
	private void startScheduleTick(CallbackInfo ci, @Share("sizeBefore") LocalIntRef sizeBefore)
	{
		// Restoring a pending tick does not count as a new request.
		sizeBefore.set(this.nextTickIsRestored$TMCE ? -1 : this.tickNextTickSet.size());
		this.nextTickIsRestored$TMCE = false;
	}

	@Inject(
			method = "scheduleTick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;addTickData(Lnet/minecraft/world/level/TickNextTickData;)V",
					shift = At.Shift.AFTER
			)
	)
	private void endScheduleTick(CallbackInfo ci, @Local(argsOnly = true) T type, @Share("sizeBefore") LocalIntRef sizeBefore)
	{
		if (sizeBefore.get() >= 0 && this.tickNextTickSet.size() > sizeBefore.get())
		{
			MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.level, type, false));
		}
	}

	// /clone inserts each copy directly, bypassing scheduleTick.
	@Inject(
			method = "copy",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;addTickData(Lnet/minecraft/world/level/TickNextTickData;)V"
			)
	)
	private void startCopyTick(CallbackInfo ci, @Local TickNextTickData<T> source,
			@Share("copiedType") LocalRef<T> copiedType, @Share("sizeBefore") LocalIntRef sizeBefore)
	{
		copiedType.set(source.getType());
		sizeBefore.set(this.tickNextTickSet.size());
	}

	@Inject(
			method = "copy",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;addTickData(Lnet/minecraft/world/level/TickNextTickData;)V",
					shift = At.Shift.AFTER
			)
	)
	private void endCopyTick(CallbackInfo ci, @Share("copiedType") LocalRef<T> copiedType, @Share("sizeBefore") LocalIntRef sizeBefore)
	{
		if (this.tickNextTickSet.size() > sizeBefore.get())
		{
			MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.level, copiedType.get(), false));
		}
	}

	@Inject(
			method = "tick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;I)V"
			)
	)
	private void markRequeuedTick(CallbackInfo ci)
	{
		this.nextTickIsRestored$TMCE = true;
	}

	@Inject(
			method = "tick",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V",
					remap = false
			)
	)
	private void countExecutedTick(CallbackInfo ci, @Local TickNextTickData<T> tick)
	{
		MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.level, tick.getType(), true));
	}
}
