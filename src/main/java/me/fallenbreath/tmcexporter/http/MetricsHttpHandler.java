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

package me.fallenbreath.tmcexporter.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import io.prometheus.metrics.expositionformats.PrometheusTextFormatWriter;
import io.prometheus.metrics.model.snapshots.MetricSnapshots;
import me.fallenbreath.httpmux.api.HttpHandler;
import me.fallenbreath.tmcexporter.TmcExporterMod;
import me.fallenbreath.tmcexporter.config.AddressWhitelistChecker;
import me.fallenbreath.tmcexporter.metric.registry.MetricRegistry;

import java.io.IOException;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Comparator;
import java.util.Optional;

public class MetricsHttpHandler implements HttpHandler
{
	private final String metricsPath;
	private final String metricsPathWithSlash;
	private final AddressWhitelistChecker whitelist;

	public MetricsHttpHandler(String metricsPath, AddressWhitelistChecker whitelist)
	{
		this.metricsPath = URI.create(metricsPath).toASCIIString();
		this.metricsPathWithSlash = this.metricsPath.endsWith("/") ? this.metricsPath : this.metricsPath + "/";
		this.whitelist = whitelist;
	}

	@Override
	public boolean mayHandle(String method, String requestTarget)
	{
		return method.equals("GET") && (this.metricsPath.equals(requestTarget) || this.metricsPathWithSlash.equals(requestTarget));
	}

	@Override
	public Optional<FullHttpResponse> handle(SocketAddress remoteAddress, FullHttpRequest request) throws IOException
	{
		TmcExporterMod.LOGGER.debug("Received request: {} {} {}", request.method(), request.uri(), request.headers());
		FullHttpResponse response;
		if (this.whitelist.test(remoteAddress))
		{
			response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, this.createMetrics());
			response.headers().set(HttpHeaderNames.CONTENT_TYPE, PrometheusTextFormatWriter.CONTENT_TYPE);
		}
		else
		{
			response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.FORBIDDEN);
		}
		response.headers().set(HttpHeaderNames.SERVER, TmcExporterMod.MOD_NAME + " v" + TmcExporterMod.MOD_VERSION);
		return Optional.of(response);
	}

	private ByteBuf createMetrics() throws IOException
	{
		MetricSnapshots.Builder builder = MetricSnapshots.builder();
		MetricRegistry.REGISTRY.scrape().stream().
				sorted(Comparator.comparing(ms -> ms.getMetadata().getPrometheusName())).
				forEach(builder::metricSnapshot);
		MetricSnapshots metricSnapshots = builder.build();

		PrometheusTextFormatWriter writer = PrometheusTextFormatWriter.builder().setIncludeCreatedTimestamps(false).build();
		ByteBuf content = Unpooled.buffer();
		try
		{
			writer.write(new ByteBufOutputStream(content), metricSnapshots);
			return content;
		}
		catch (IOException | RuntimeException | Error e)
		{
			content.release();
			throw e;
		}
	}
}
