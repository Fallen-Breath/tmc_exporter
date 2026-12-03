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

package me.fallenbreath.tmcexporter.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import me.fallenbreath.tmcexporter.TmcExporterMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;

public final class TmcExporterConfig
{
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static TmcExporterConfig instance = new TmcExporterConfig();

	public boolean enabled = true;
	public String metricsPath = "/metrics";
	private List<String> ipWhitelist = Arrays.asList("127.0.0.1", "::1");
	public int samplingIntervalSeconds = 15;
	private transient AddressWhitelistChecker ipWhitelistChecker;

	private TmcExporterConfig()
	{
	}

	public static TmcExporterConfig getInstance()
	{
		return instance;
	}

	public static boolean isEnabled()
	{
		return instance.enabled;
	}

	public AddressWhitelistChecker getIpWhitelistChecker()
	{
		return this.ipWhitelistChecker;
	}

	public static void load()
	{
		Path path = FabricLoader.getInstance().getConfigDir().resolve(TmcExporterMod.MOD_ID).resolve("config.json");
		instance = load(path);
	}

	private static TmcExporterConfig load(Path path)
	{
		try
		{
			if (Files.notExists(path))
			{
				TmcExporterConfig config = new TmcExporterConfig();
				config.validate();
				config.save(path);
				return config;
			}

			try (Reader reader = Files.newBufferedReader(path))
			{
				TmcExporterConfig config = GSON.fromJson(reader, TmcExporterConfig.class);
				if (config == null)
				{
					throw new IllegalArgumentException("Expected a JSON object");
				}
				config.validate();
				return config;
			}
		}
		catch (IOException e)
		{
			throw new UncheckedIOException("Cannot load " + path, e);
		}
		catch (JsonParseException | IllegalArgumentException e)
		{
			throw new IllegalArgumentException("Invalid config " + path + ": " + e.getMessage(), e);
		}
	}

	private void save(Path path) throws IOException
	{
		Files.createDirectories(path.getParent());
		try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE))
		{
			writer.write(GSON.toJson(this));
			writer.newLine();
		}
	}

	private void validate()
	{
		if (this.metricsPath == null || !this.metricsPath.startsWith("/") || !this.metricsPath.equals(URI.create(this.metricsPath).getRawPath()))
		{
			throw new IllegalArgumentException("metricsPath must be an absolute path without a query or fragment");
		}
		if (this.samplingIntervalSeconds <= 0)
		{
			throw new IllegalArgumentException("samplingIntervalSeconds must be positive");
		}
		if (this.ipWhitelist == null)
		{
			throw new IllegalArgumentException("ipWhitelist must be an array");
		}
		this.ipWhitelistChecker = new AddressWhitelistChecker(this.ipWhitelist.toArray(new String[0]));
	}
}
