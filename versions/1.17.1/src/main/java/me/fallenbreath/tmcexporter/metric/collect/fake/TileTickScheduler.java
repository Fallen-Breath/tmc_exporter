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

package me.fallenbreath.tmcexporter.metric.collect.fake;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.TickList;

/**
 * mc >  1.17.1: subproject 1.21.4 (main project)
 * mc <= 1.17.1: subproject 1.17.1                 <--------
 */
public interface TileTickScheduler
{
	void restoreTileTick$TMCE(BlockPos pos, Object type, Runnable schedule);

	static void restore(TickList<?> destination, BlockPos pos, Object type, Runnable schedule)
	{
		if (destination instanceof TileTickScheduler)
		{
			((TileTickScheduler)destination).restoreTileTick$TMCE(pos, type, schedule);
		}
		else
		{
			schedule.run();
		}
	}
}
