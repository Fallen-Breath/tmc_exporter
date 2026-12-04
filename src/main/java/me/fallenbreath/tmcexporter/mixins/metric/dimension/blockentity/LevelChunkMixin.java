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

package me.fallenbreath.tmcexporter.mixins.metric.dimension.blockentity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin
{
	@Shadow private boolean loaded;
	@Shadow public abstract Level getLevel();
	@Shadow public abstract Map<BlockPos, BlockEntity> getBlockEntities();

	@Inject(method = "setLoaded", at = @At("HEAD"))
	private void countChunkTransition(boolean loading, CallbackInfo ci)
	{
		if (this.loaded != loading)
		{
			MetricCollector.current().ifPresent(service -> {
				for (BlockEntity entity : this.getBlockEntities().values())
				{
					if (loading)
					{
						service.blockEntities.added(this.getLevel(), entity);
					}
					else
					{
						service.blockEntities.removed(this.getLevel(), entity);
					}
				}
			});
		}
	}

	@ModifyExpressionValue(
			method = "setBlockEntity",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
					remap = false
			)
	)
	private Object countBlockEntityAdded(Object previous, @Local(argsOnly = true) BlockEntity entity)
	{
		if (this.loaded && previous != entity)
		{
			MetricCollector.current().ifPresent(service -> {
				if (previous instanceof BlockEntity)
				{
					service.blockEntities.removed(this.getLevel(), (BlockEntity)previous);
				}
				service.blockEntities.added(this.getLevel(), entity);
			});
		}
		return previous;
	}

	@ModifyExpressionValue(
			method = "removeBlockEntity",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;",
					remap = false
			)
	)
	private Object countBlockEntityRemoved(Object previous)
	{
		if (this.loaded && previous instanceof BlockEntity)
		{
			MetricCollector.current().ifPresent(service -> service.blockEntities.removed(this.getLevel(), (BlockEntity)previous));
		}
		return previous;
	}
}
