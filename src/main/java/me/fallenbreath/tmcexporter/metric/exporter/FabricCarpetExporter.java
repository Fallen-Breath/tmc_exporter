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

import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.mod.FabricCarpetMetrics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

public class FabricCarpetExporter
{
	private final FabricCarpetMetrics metrics;

	public FabricCarpetExporter(MetricRegistry registry)
	{
		this.metrics = new FabricCarpetMetrics(registry);
	}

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
