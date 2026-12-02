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

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

//#if MC >= 1.20
import carpet.fakes.MinecraftServerInterface;
//#else
//$$ import carpet.helpers.TickSpeed;
//#endif

/**
 * {@code mc <= 1.20.2: subproject 1.20.2  <--------}
 * <p>
 * Starting in 1.20.3, the server exposes its own tick rate manager.
 */
public final class CarpetAccess
{
	private static final boolean CARPET_LOADED = FabricLoader.getInstance().isModLoaded(ModIds.carpet);

	private CarpetAccess()
	{
	}

	public static boolean checkServerRunsNormally(MinecraftServer server)
	{
		return !CARPET_LOADED || WithCarpet.checkServerRunsNormally(server);
	}

	private static final class WithCarpet
	{
		private static boolean checkServerRunsNormally(MinecraftServer server)
		{
			//#if MC >= 1.20
			return ((MinecraftServerInterface)server).getTickRateManager().runsNormally();
			//#else
			//$$ return TickSpeed.process_entities;
			//#endif
		}
	}
}
