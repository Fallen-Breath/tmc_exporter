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

package me.fallenbreath.tmcexporter;

import me.fallenbreath.httpmux.api.HttpMux;
import me.fallenbreath.tmcexporter.config.TmcExporterConfig;
import me.fallenbreath.tmcexporter.http.MetricsHttpHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.ModMetadata;

//#if MC >= 1.18
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//#else
//$$ import org.apache.logging.log4j.LogManager;
//$$ import org.apache.logging.log4j.Logger;
//#endif

public class TmcExporterMod implements ModInitializer
{
	public static final Logger LOGGER =
			//#if MC >= 1.18
			LoggerFactory.getLogger(TmcExporterMod.class);
			//#else
			//$$ LogManager.getLogger();
			//#endif

	public static final String MOD_ID = "tmcexporter";
	public static String MOD_VERSION = "unknown";
	public static String MOD_NAME = "unknown";

	@Override
	public void onInitialize()
	{
		ModMetadata metadata = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow(RuntimeException::new).getMetadata();
		MOD_NAME = metadata.getName();
		MOD_VERSION = metadata.getVersion().getFriendlyString();

		TmcExporterConfig.load();
		TmcExporterConfig config = TmcExporterConfig.getInstance();
		if (config.enabled)
		{
			HttpMux.register(MOD_ID, new MetricsHttpHandler(config.metricsPath, config.getIpWhitelistChecker()));
		}
	}
}
