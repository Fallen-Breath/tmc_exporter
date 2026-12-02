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

package me.fallenbreath.tmcexporter.mixins.metric.dimension.blockevent;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 1.15
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;
//#endif

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin
{
	@Shadow @Final
	private ObjectLinkedOpenHashSet<BlockEventData> blockEvents;

	@Inject(method = "blockEvent", at = @At("HEAD"))
	private void countBlockEventAdd_storeSizeBefore(CallbackInfo ci, @Share("") LocalIntRef sizeBeforeAdd)
	{
		sizeBeforeAdd.set(this.blockEvents.size());
	}

	@Inject(method = "blockEvent", at = @At("TAIL"))
	private void countBlockEventAdd_compareSizeAndRecord(CallbackInfo ci, @Local(argsOnly = true) Block block, @Share("") LocalIntRef sizeBeforeAdd)
	{
		if (sizeBeforeAdd.get() + 1 == this.blockEvents.size())
		{
			MetricCollector.current().ifPresent(service -> service.blockEvents.added((ServerLevel)(Object)this, block));
		}
	}

	@ModifyExpressionValue(
			method = "runBlockEvents",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerLevel;doBlockEvent(Lnet/minecraft/world/level/BlockEventData;)Z"
			)
	)
	private boolean countBlockEventTicked(boolean tickOk, @Local BlockEventData blockEvent)
	{
		MetricCollector.current().ifPresent(service -> service.blockEvents.removed((ServerLevel)(Object)this, blockEvent.block(), tickOk));
		return tickOk;
	}

	//#if MC >= 1.15
	@ModifyArg(
			method = "clearBlockEvents",
			at = @At(
					value = "INVOKE",
					target = "Lit/unimi/dsi/fastutil/objects/ObjectLinkedOpenHashSet;removeIf(Ljava/util/function/Predicate;)Z",
					remap = false
			)
	)
	private Predicate<BlockEventData> countDiscardedEvents(Predicate<BlockEventData> predicate)
	{
		return event -> {
			boolean discard = predicate.test(event);
			if (discard)
			{
				MetricCollector.current().ifPresent(service -> service.blockEvents.removed((ServerLevel)(Object)this, event.block(), false));
			}
			return discard;
		};
	}
	//#endif
}
