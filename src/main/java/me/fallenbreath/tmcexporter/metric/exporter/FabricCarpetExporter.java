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

package me.fallenbreath.tmcexporter.metric.exporter;

import carpet.utils.SpawnReporter;
import me.fallenbreath.tmcexporter.metric.collect.MetricCollector;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.mod.FabricCarpetMetrics;
import me.fallenbreath.tmcexporter.mixins.metric.mod.fabriccarpet.SpawnReporterAccessor;
import me.fallenbreath.tmcexporter.utils.ModIds;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;

//#if MC >= 1.20.2
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
//#else
//$$ import java.util.HashMap;
//#endif

public class FabricCarpetExporter
{
	private final FabricCarpetMetrics metrics;

	public FabricCarpetExporter(MetricRegistry registry)
	{
		this.metrics = new FabricCarpetMetrics(registry);
	}

	public static void installSpawnTracking()
	{
		if (!FabricLoader.getInstance().isModLoaded(ModIds.carpet))
		{
			return;
		}
		SpawnReporterAccessor.setSpawnTicksFull(observeIncrements(SpawnReporter.spawn_ticks_full, (key, incr) ->
				MetricCollector.current().ifPresent(service ->
						service.carpet.recordSpawnRecorderSpawnTicksFullAdd(Dimension.of(key.getLeft()), key.getRight(), incr)
				)
		));
		SpawnReporterAccessor.setSpawnTicksFail(observeIncrements(SpawnReporter.spawn_ticks_fail, (key, incr) ->
				MetricCollector.current().ifPresent(service ->
						service.carpet.recordSpawnRecorderSpawnTicksFailAdd(Dimension.of(key.getLeft()), key.getRight(), incr)
				)
		));
		SpawnReporterAccessor.setSpawnTicksSucc(observeIncrements(SpawnReporter.spawn_ticks_succ, (key, incr) ->
				MetricCollector.current().ifPresent(service ->
						service.carpet.recordSpawnRecorderSpawnTicksSuccAdd(Dimension.of(key.getLeft()), key.getRight(), incr)
				)
		));
		SpawnReporterAccessor.setSpawnTicksSpawns(observeIncrements(SpawnReporter.spawn_ticks_spawns, (key, incr) ->
				MetricCollector.current().ifPresent(service ->
						service.carpet.recordSpawnRecorderSpawnTicksSpawnsAdd(Dimension.of(key.getLeft()), key.getRight(), incr)
				)
		));
	}

	//#if MC >= 1.20.2
	private static <K> Object2LongOpenHashMap<K> observeIncrements(Object2LongOpenHashMap<K> counts, BiConsumer<K, Long> callback)
	{
		return new Object2LongOpenHashMap<K>(counts)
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
	//$$ private static <K> HashMap<K, Long> observeIncrements(HashMap<K, Long> counts, BiConsumer<K, Long> callback)
	//$$ {
	//$$ 	return new HashMap<K, Long>(counts)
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

	public void recordHopperCounterAdd(String color, ItemStack stack)
	{
		this.metrics.hopper.labelValues(color).inc(stack.getCount());
		this.metrics.hopperItems.labelValues(color, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()).inc(stack.getCount());
	}

	public void recordSpawnRecorderSpawnTicksFullAdd(Dimension dimension, MobCategory category, long delta)
	{
		this.metrics.full.labelValues(dimension.toString(), category.getName()).inc(delta);
	}

	public void recordSpawnRecorderSpawnTicksFailAdd(Dimension dimension, MobCategory category, long delta)
	{
		this.metrics.failed.labelValues(dimension.toString(), category.getName()).inc(delta);
	}

	public void recordSpawnRecorderSpawnTicksSuccAdd(Dimension dimension, MobCategory category, long delta)
	{
		this.metrics.succeeded.labelValues(dimension.toString(), category.getName()).inc(delta);
	}

	public void recordSpawnRecorderSpawnTicksSpawnsAdd(Dimension dimension, MobCategory category, long delta)
	{
		this.metrics.spawned.labelValues(dimension.toString(), category.getName()).inc(delta);
	}
}
