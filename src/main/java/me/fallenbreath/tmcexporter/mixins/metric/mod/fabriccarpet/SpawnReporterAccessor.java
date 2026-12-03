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

package me.fallenbreath.tmcexporter.mixins.metric.mod.fabriccarpet;

import carpet.utils.SpawnReporter;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tmcexporter.utils.ModIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

//#if MC >= 1.20.2
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
//#else
//$$ import java.util.HashMap;
//#endif

@Restriction(require = @Condition(ModIds.carpet))
@Mixin(SpawnReporter.class)
public interface SpawnReporterAccessor
{
	@Mutable
	@Accessor(value = "spawn_ticks_full", remap = false)
	//#if MC >= 1.20.2
	static void setSpawnTicksFull(Object2LongOpenHashMap<?> ticks)
	//#else
	//$$ static void setSpawnTicksFull(HashMap<?, ?> ticks)
	//#endif
	{
		throw new AssertionError();
	}

	@Mutable
	@Accessor(value = "spawn_ticks_fail", remap = false)
	//#if MC >= 1.20.2
	static void setSpawnTicksFail(Object2LongOpenHashMap<?> ticks)
	//#else
	//$$ static void setSpawnTicksFail(HashMap<?, ?> ticks)
	//#endif
	{
		throw new AssertionError();
	}

	@Mutable
	@Accessor(value = "spawn_ticks_succ", remap = false)
	//#if MC >= 1.20.2
	static void setSpawnTicksSucc(Object2LongOpenHashMap<?> ticks)
	//#else
	//$$ static void setSpawnTicksSucc(HashMap<?, ?> ticks)
	//#endif
	{
		throw new AssertionError();
	}

	@Mutable
	@Accessor(value = "spawn_ticks_spawns", remap = false)
	//#if MC >= 1.20.2
	static void setSpawnTicksSpawns(Object2LongOpenHashMap<?> ticks)
	//#else
	//$$ static void setSpawnTicksSpawns(HashMap<?, ?> ticks)
	//#endif
	{
		throw new AssertionError();
	}
}
