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

package me.fallenbreath.tmcexporter.utils;

import me.fallenbreath.tmcexporter.mixins.utils.BoundTickingBlockEntityAccessor;
import me.fallenbreath.tmcexporter.mixins.utils.RebindableTickingBlockEntityWrapperAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * mc >= 1.17: subproject 1.21.4 (main project)  <--------
 * mc <  1.17: subproject 1.16.5
 */
public class BlockEntityUtils
{
	@Nullable
	public static BlockEntity getBlockEntityFromTicker(TickingBlockEntity ticker)
	{
		if (ticker instanceof BoundTickingBlockEntityAccessor)
		{
			return ((BoundTickingBlockEntityAccessor<?>) ticker).getBlockEntity();
		}
		else if (ticker instanceof RebindableTickingBlockEntityWrapperAccessor)
		{
			return getBlockEntityFromTicker(((RebindableTickingBlockEntityWrapperAccessor<?>)ticker).getTicker());
		}
		return null;
	}
}
