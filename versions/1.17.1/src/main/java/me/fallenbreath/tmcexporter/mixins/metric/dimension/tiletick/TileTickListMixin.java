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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.collect.fake.TileTickScheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerTickList;
import net.minecraft.world.level.TickNextTickData;
import net.minecraft.world.level.TickPriority;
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
	@Unique private BlockPos restoringPos$TMCE;
	@Unique private Object restoringType$TMCE;

	@Override
	public void restoreTileTick$TMCE(BlockPos pos, Object type, Runnable schedule)
	{
		BlockPos previousPos = this.restoringPos$TMCE;
		Object previousType = this.restoringType$TMCE;
		this.restoringPos$TMCE = pos;
		this.restoringType$TMCE = type;
		try
		{
			schedule.run();
		}
		finally
		{
			this.restoringPos$TMCE = previousPos;
			this.restoringType$TMCE = previousType;
		}
	}

	// Consume the marker on entry, so a schedule nested inside this call counts independently.
	@Inject(method = "scheduleTick", at = @At("HEAD"))
	private void identifyRestoredTick(BlockPos pos, T type, int delay, TickPriority priority, CallbackInfo ci,
			@Share("restoring") LocalBooleanRef restoring)
	{
		if (this.restoringPos$TMCE == pos && this.restoringType$TMCE == type)
		{
			this.restoringPos$TMCE = null;
			this.restoringType$TMCE = null;
			restoring.set(true);
		}
	}

	// /clone calls addTickData directly. Each invocation adds at most one entry after deduplication.
	@WrapOperation(
			method = {"scheduleTick", "copy"},
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;addTickData(Lnet/minecraft/world/level/TickNextTickData;)V"
			)
	)
	private void countAcceptedTick(ServerTickList<T> scheduler, TickNextTickData<T> tick, Operation<Void> add,
			@Share("restoring") LocalBooleanRef restoring)
	{
		int before = this.tickNextTickSet.size();
		add.call(scheduler, tick);
		if (!restoring.get() && this.tickNextTickSet.size() > before)
		{
			MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.level, tick.getType(), false));
		}
	}

	@WrapOperation(
			method = "tick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/ServerTickList;scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;I)V"
			)
	)
	private void requeueCollectedTick(ServerTickList<T> scheduler, BlockPos pos, T type, int delay, Operation<Void> schedule)
	{
		this.restoreTileTick$TMCE(pos, type, () -> schedule.call(scheduler, pos, type, delay));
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
