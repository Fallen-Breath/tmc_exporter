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

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SamplingConfig
{
	private static final Pattern INTERVAL = Pattern.compile("([1-9][0-9]*)\\s*(s|gt)");
	public final long length;
	public final boolean gameTicks;

	private SamplingConfig(long length, boolean gameTicks)
	{
		this.length = length;
		this.gameTicks = gameTicks;
	}

	public static SamplingConfig load()
	{
		Path path = FabricLoader.getInstance().getConfigDir().resolve("tmcexporter.properties");
		Properties properties = new Properties();
		properties.setProperty("interval", "15 s");
		try
		{
			if (Files.exists(path))
			{
				try (Reader reader = Files.newBufferedReader(path))
				{
					properties.load(reader);
				}
			}
			else
			{
				Files.createDirectories(path.getParent());
				try (Writer writer = Files.newBufferedWriter(path))
				{
					properties.store(writer, "Sampling interval in positive whole seconds (s) or simulation ticks (gt).");
				}
			}
		}
		catch (IOException e)
		{
			throw new UncheckedIOException("Cannot load " + path, e);
		}
		String value = properties.getProperty("interval");
		Matcher matcher = INTERVAL.matcher(value.trim());
		if (!matcher.matches())
		{
			throw new IllegalArgumentException("Invalid interval: " + value + " (expected e.g. 15 s or 100 gt)");
		}
		long length = Long.parseLong(matcher.group(1));
		boolean gameTicks = matcher.group(2).equals("gt");
		return new SamplingConfig(gameTicks ? length : Math.multiplyExact(length, TimeUnit.SECONDS.toNanos(1)), gameTicks);
	}
}
