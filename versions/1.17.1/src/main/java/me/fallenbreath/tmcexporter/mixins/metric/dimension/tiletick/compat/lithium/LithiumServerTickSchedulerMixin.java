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

package me.fallenbreath.tmcexporter.mixins.metric.dimension.tiletick.compat.lithium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.collect.TileTickQueueUtils;
import me.fallenbreath.tmcexporter.metric.collect.fake.TileTickScheduler;
import me.fallenbreath.tmcexporter.utils.ModIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.TickNextTickData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

//#if MC >= 1.17
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
//#else
//$$ import java.util.Map;
//#endif

/**
 *          mc >  1.17.1: subproject 1.21.4 (main project)
 * 1.14.4 < mc <= 1.17.1: subproject 1.17.1                 <--------
 *          mc <= 1.14.4: subproject 1.14.4
 */
//#if MC >= 1.17
@Restriction(require = @Condition(value = ModIds.lithium, versionPredicates = ">=0.7.4"))
//#elseif MC >= 1.16
//$$ @Restriction(require = @Condition(value = ModIds.lithium, versionPredicates = ">=0.6.0"))
//#else
//$$ @Restriction(require = @Condition(value = ModIds.lithium, versionPredicates = ">=0.4.1"))
//#endif
@Mixin(targets = "me.jellysquid.mods.lithium.common.world.scheduler.LithiumServerTickScheduler")
public abstract class LithiumServerTickSchedulerMixin<T> implements TileTickQueueUtils.LithiumPendingTicks
{
	@Shadow(remap = false) @Final private ServerLevel world;
	//#if MC >= 1.17
	@Shadow(remap = false) @Final private ObjectOpenHashSet<TickNextTickData<T>> scheduledTicks;
	//#else
	//$$ @Shadow(remap = false) @Final private Map<?, TickNextTickData<T>> scheduledTicks;
	//#endif

	@Unique private boolean insertionSucceeded$TMCE;

	@Override
	public void forEachPendingTickType$TMCE(Consumer<Object> consumer)
	{
		//#if MC >= 1.17
		for (TickNextTickData<T> tick : this.scheduledTicks)
		//#else
		//$$ for (TickNextTickData<T> tick : this.scheduledTicks.values())
		//#endif
		{
			//#if MC < 1.16
			//$$ // Lithium 0.4.6 retains inactive entries after packing ticks into a chunk.
			//$$ if (!((TickEntryAccessor)tick).isScheduled())
			//$$ {
			//$$ 	continue;
			//$$ }
			//#endif
			consumer.accept(tick.getType());
		}
	}

	// Without Lithium on the compile classpath, Loom cannot remap its overrides of scheduleTick and copy.
	@Inject(
			method = {"scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;ILnet/minecraft/world/level/TickPriority;)V", "method_8675"},
			at = @At("HEAD")
	)
	private void startScheduleTick(CallbackInfo ci, @Share("restored") LocalBooleanRef restored)
	{
		restored.set(((TileTickScheduler)this).consumeRestoredTick$TMCE());
	}

	@ModifyExpressionValue(
			//#if MC >= 1.17
			method = "scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;JLnet/minecraft/world/level/TickPriority;)V",
			at = @At(
					value = "INVOKE",
					target = "Lit/unimi/dsi/fastutil/objects/ObjectOpenHashSet;add(Ljava/lang/Object;)Z",
					remap = false
			)
			//#else
			//$$ method = "addScheduledTick",
			//$$ at = @At(
			//$$ 		value = "FIELD",
			//$$ 		target = "Lme/jellysquid/mods/lithium/common/world/scheduler/TickEntry;scheduled:Z",
			//$$ 		ordinal = 0,
			//$$ 		remap = false
			//$$ )
			//#endif
	)
	//#if MC >= 1.17
	private boolean checkInsertion(boolean added)
	{
		this.insertionSucceeded$TMCE = added;
		return added;
	}
	//#else
	//$$ private boolean checkInsertion(boolean scheduled)
	//$$ {
	//$$ 	this.insertionSucceeded$TMCE = !scheduled;
	//$$ 	return scheduled;
	//$$ }
	//#endif

	@Inject(
			method = {"scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;ILnet/minecraft/world/level/TickPriority;)V", "method_8675"},
			at = @At(
					value = "INVOKE",
					//#if MC >= 1.17
					target = "Lme/jellysquid/mods/lithium/common/world/scheduler/LithiumServerTickScheduler;scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;JLnet/minecraft/world/level/TickPriority;)V",
					//#else
					//$$ target = "Lme/jellysquid/mods/lithium/common/world/scheduler/LithiumServerTickScheduler;addScheduledTick(Lnet/minecraft/world/level/TickNextTickData;)V",
					//#endif
					shift = At.Shift.AFTER
			)
	)
	private void countScheduledTick(CallbackInfo ci, @Local(argsOnly = true) T type, @Share("restored") LocalBooleanRef restored)
	{
		if (!restored.get() && this.insertionSucceeded$TMCE)
		{
			MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.world, type, false));
		}
	}

	@Inject(
			method = {"copy", "method_8666"},
			at = @At(
					value = "INVOKE",
					//#if MC >= 1.17
					target = "Lme/jellysquid/mods/lithium/common/world/scheduler/LithiumServerTickScheduler;scheduleTick(Lnet/minecraft/core/BlockPos;Ljava/lang/Object;JLnet/minecraft/world/level/TickPriority;)V",
					//#else
					//$$ target = "Lme/jellysquid/mods/lithium/common/world/scheduler/LithiumServerTickScheduler;addScheduledTick(Lnet/minecraft/world/level/TickNextTickData;)V",
					//#endif
					shift = At.Shift.AFTER
			)
	)
	private void countCopiedTick(CallbackInfo ci, @Local TickNextTickData<T> source)
	{
		if (this.insertionSucceeded$TMCE)
		{
			MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.world, source.getType(), false));
		}
	}

	@ModifyArg(
			method = "executeTicks",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V",
					remap = false
			),
			index = 0
	)
	private Object countExecutedTick(Object argument)
	{
		TickNextTickData<?> tick = (TickNextTickData<?>)argument;
		MetricCollector.current().ifPresent(service -> service.scheduledTicks.record(this.world, tick.getType(), true));
		return argument;
	}
}
