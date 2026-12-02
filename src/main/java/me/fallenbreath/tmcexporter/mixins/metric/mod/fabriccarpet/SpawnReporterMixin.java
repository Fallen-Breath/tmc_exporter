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

package me.fallenbreath.tmcexporter.mixins.metric.mod.fabriccarpet;

import carpet.utils.SpawnReporter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.utils.ModIds;
import net.minecraft.world.entity.MobCategory;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

//#if MC >= 1.16
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
//#else
//$$ import net.minecraft.world.level.dimension.DimensionType;
//#endif
//#if MC >= 1.20.2
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
//#else
//$$ import java.util.HashMap;
//#endif

@Restriction(require = @Condition(ModIds.carpet))
@Mixin(SpawnReporter.class)
public abstract class SpawnReporterMixin
{
	//#if MC >= 1.20.2
	@Shadow(remap = false) @Final @Mutable public static Object2LongOpenHashMap<Pair<ResourceKey<Level>, MobCategory>> spawn_ticks_full;
	@Shadow(remap = false) @Final @Mutable public static Object2LongOpenHashMap<Pair<ResourceKey<Level>, MobCategory>> spawn_ticks_fail;
	@Shadow(remap = false) @Final @Mutable public static Object2LongOpenHashMap<Pair<ResourceKey<Level>, MobCategory>> spawn_ticks_succ;
	@Shadow(remap = false) @Final @Mutable public static Object2LongOpenHashMap<Pair<ResourceKey<Level>, MobCategory>> spawn_ticks_spawns;
	//#elseif MC >= 1.16
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<ResourceKey<Level>, MobCategory>, Long> spawn_ticks_full;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<ResourceKey<Level>, MobCategory>, Long> spawn_ticks_fail;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<ResourceKey<Level>, MobCategory>, Long> spawn_ticks_succ;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<ResourceKey<Level>, MobCategory>, Long> spawn_ticks_spawns;
	//#else
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<DimensionType, MobCategory>, Long> spawn_ticks_full;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<DimensionType, MobCategory>, Long> spawn_ticks_fail;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<DimensionType, MobCategory>, Long> spawn_ticks_succ;
	//$$ @Shadow(remap = false) @Final @Mutable public static HashMap<Pair<DimensionType, MobCategory>, Long> spawn_ticks_spawns;
	//#endif

	@Unique
	//#if MC >= 1.20.2
	private static <K> Object2LongOpenHashMap<K> observeIncrements(BiConsumer<K, Long> callback)
	{
		return new Object2LongOpenHashMap<K>()
		{
			@Override
			public long addTo(K key, long incr)
			{
				callback.accept(key, incr);
				return super.addTo(key, incr);
			}
		};
	}
	//#else
	//$$ private static <K> HashMap<K, Long> observeIncrements(BiConsumer<K, Long> callback)
	//$$ {
	//$$ 	return new HashMap<K, Long>()
	//$$ 	{
	//$$ 		@Override
	//$$ 		public Long put(K key, Long value)
	//$$ 		{
	//$$ 			Long previous = super.put(key, value);
	//$$ 			// Carpet writes absolute totals and resets them to zero when tracking restarts.
	//$$ 			if (previous != null && value > previous)
	//$$ 			{
	//$$ 				callback.accept(key, value - previous);
	//$$ 			}
	//$$ 			return previous;
	//$$ 		}
	//$$ 	};
	//$$ }
	//#endif

	//#if MC >= 1.16
	@Inject(method = "<clinit>", at = @At("TAIL"))
	//#else
	//$$ @Inject(
	//$$ 		method = "<clinit>",
	//$$ 		at = @At(
	//$$ 				value = "INVOKE",
	//$$ 				target = "Lcarpet/utils/SpawnReporter;reset_spawn_stats(Z)V",
	//$$ 				remap = false
	//$$ 		)
	//$$ )
	//#endif
	private static void hackForRecordAdd(CallbackInfo ci)
	{
		spawn_ticks_full = observeIncrements((key, incr) ->
				MetricCollector.current().ifPresent(service -> service.carpet.recordSpawnRecorderSpawnTicksFullAdd(Dimension.of(key.getLeft()), key.getRight(), incr)));
		spawn_ticks_fail = observeIncrements((key, incr) ->
				MetricCollector.current().ifPresent(service -> service.carpet.recordSpawnRecorderSpawnTicksFailAdd(Dimension.of(key.getLeft()), key.getRight(), incr)));
		spawn_ticks_succ = observeIncrements((key, incr) ->
				MetricCollector.current().ifPresent(service -> service.carpet.recordSpawnRecorderSpawnTicksSuccAdd(Dimension.of(key.getLeft()), key.getRight(), incr)));
		spawn_ticks_spawns = observeIncrements((key, incr) ->
				MetricCollector.current().ifPresent(service -> service.carpet.recordSpawnRecorderSpawnTicksSpawnsAdd(Dimension.of(key.getLeft()), key.getRight(), incr)));
	}
}
