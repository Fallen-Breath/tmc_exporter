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

package me.fallenbreath.tmcexporter.mixins.metric.dimension.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC < 1.16
//$$ import net.minecraft.world.entity.global.LightningBolt;
//#endif

/**
 * mc >= 1.17: subproject 1.21.4 (main project)
 * mc <  1.17: subproject 1.16.5                 <--------
 * <p>
 * ServerLevel registers and unregisters entities in its UUID map.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin
{
	@Inject(
			method = "add",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerChunkCache;addEntity(Lnet/minecraft/world/entity/Entity;)V"
			)
	)
	private void countEntityAdd(Entity entity, CallbackInfo ci)
	{
		MetricCollector.current().ifPresent(service -> service.entities.added((ServerLevel)(Object)this, entity));
	}

	@ModifyExpressionValue(
			method = "onEntityRemoved",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;",
					remap = false
			)
	)
	private Object countEntityRemove(Object previous)
	{
		if (previous instanceof Entity)
		{
			MetricCollector.current().ifPresent(service -> service.entities.removed((ServerLevel)(Object)this, (Entity)previous));
		}
		return previous;
	}

	//#if MC < 1.16
	//$$ @Inject(method = "addGlobalEntity", at = @At("RETURN"))
	//$$ private void countGlobalEntityAdd(LightningBolt entity, CallbackInfo ci)
	//$$ {
	//$$ 	MetricCollector.current().ifPresent(service -> service.entities.added((ServerLevel)(Object)this, entity));
	//$$ }

	//$$ @ModifyExpressionValue(
	//$$ 		method = "tick",
	//$$ 		at = @At(
	//$$ 				value = "INVOKE",
	//$$ 				target = "Ljava/util/List;remove(I)Ljava/lang/Object;",
	//$$ 				remap = false
	//$$ 		)
	//$$ )
	//$$ private Object countGlobalEntityRemove(Object entity)
	//$$ {
	//$$ 	MetricCollector.current().ifPresent(service -> service.entities.removed((ServerLevel)(Object)this, (Entity)entity));
	//$$ 	return entity;
	//$$ }
	//#endif
}
