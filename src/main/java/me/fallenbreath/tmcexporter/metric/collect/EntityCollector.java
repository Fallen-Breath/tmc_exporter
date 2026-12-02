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

package me.fallenbreath.tmcexporter.metric.collect;

import io.prometheus.metrics.core.metrics.Gauge;
import me.fallenbreath.tmcexporter.metric.common.Dimension;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;
import me.fallenbreath.tmcexporter.metric.registry.vanilla.EntityMetrics;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.entity.PersistentEntitySectionManagerAccessor;
import me.fallenbreath.tmcexporter.mixins.metric.dimension.entity.ServerLevelAccessor;
import me.fallenbreath.tmcexporter.utils.IdentifierUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.entity.Visibility;

import java.util.HashMap;
import java.util.Map;

/**
 * mc >= 1.17: subproject 1.21.4 (main project)  <--------
 * mc <  1.17: subproject 1.16.5
 */
public class EntityCollector
{
	private final EntityMetrics metrics;

	public EntityCollector(MetricRegistry registry)
	{
		this.metrics = new EntityMetrics(registry);
	}

	public void added(Level level, Entity entity)
	{
		this.metrics.added.labelValues(Dimension.of(level).toString(), IdentifierUtils.of(entity.getType()).toString()).inc();
	}

	public void removed(Level level, Entity entity)
	{
		this.metrics.removed.labelValues(Dimension.of(level).toString(), IdentifierUtils.of(entity.getType()).toString()).inc();
	}

	@SuppressWarnings("unchecked")
	public void sample(MinecraftServer server, MetricRegistry batch)
	{
		Gauge count = EntityMetrics.count(batch);
		for (ServerLevel level : server.getAllLevels())
		{
			String dimension = Dimension.of(level).toString();
			PersistentEntitySectionManager<Entity> manager = ((ServerLevelAccessor)level).getEntityManager();
			EntitySectionStorage<Entity> sections = ((PersistentEntitySectionManagerAccessor<Entity>)manager).getSectionStorage();
			Map<EntityType<?>, int[]> totals = new HashMap<>();
			for (long pos : sections.getAllChunksWithExistingSections())
			{
				sections.getExistingSectionsInChunk(pos).forEach(section -> {
					int index = section.getStatus() == Visibility.TICKING ? 1 : 0;
					section.getEntities().forEach(entity -> totals.computeIfAbsent(entity.getType(), type -> new int[2])[index]++);
				});
			}
			totals.forEach((type, amounts) -> {
				String id = IdentifierUtils.of(type).toString();
				count.labelValues(dimension, id, "0").set(amounts[0]);
				count.labelValues(dimension, id, "1").set(amounts[1]);
			});
		}
	}
}
