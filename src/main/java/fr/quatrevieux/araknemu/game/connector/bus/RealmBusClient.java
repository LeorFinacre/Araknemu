/*
 * This file is part of Araknemu.
 *
 * Araknemu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Araknemu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Araknemu.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.game.connector.bus;

import fr.quatrevieux.araknemu.core.BootException;
import fr.quatrevieux.araknemu.core.Service;
import fr.quatrevieux.araknemu.core.network.bus.BusListener;
import fr.quatrevieux.araknemu.core.network.bus.NettyBusLink;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.concurrent.TimeUnit;

/**
 * Client of the bus of the authentication server, for a game server running in its own process
 *
 * The connection is opened again after the configured delay when it is lost or refused,
 * so the game server and the authentication server can be started and restarted in any order
 */
public final class RealmBusClient implements Service {
    private static final long SHUTDOWN_QUIET_MILLIS = 100;
    private static final long SHUTDOWN_TIMEOUT_MILLIS = 2000;
    private static final int CONNECT_TIMEOUT_MILLIS = 5000;

    private final GameConfiguration.RealmConnectorConfiguration configuration;
    private final BusListener listener;
    private final Logger logger;

    private @MonotonicNonNull EventLoopGroup loopGroup;
    private @MonotonicNonNull Bootstrap bootstrap;
    private volatile @Nullable Channel channel;
    private volatile boolean running = false;

    public RealmBusClient(GameConfiguration.RealmConnectorConfiguration configuration, BusListener listener, Logger logger) {
        this.configuration = configuration;
        this.listener = listener;
        this.logger = logger;
    }

    @Override
    public void boot() throws BootException {
        if (configuration.key().isEmpty()) {
            throw new BootException("The bus key must be configured ([game] realm.key) to connect to the authentication server");
        }

        bootstrap = new Bootstrap()
            .group(loopGroup = new NioEventLoopGroup(1))
            .channel(NioSocketChannel.class)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, CONNECT_TIMEOUT_MILLIS)
            .handler(NettyBusLink.initializer(() -> listener))
        ;

        running = true;
        logger.info("Connecting to the authentication server {}:{}", configuration.host(), configuration.port());
        connect();
    }

    @Override
    public void shutdown() {
        if (!running) {
            return;
        }

        running = false;

        final Channel channel = this.channel;

        if (channel != null) {
            channel.close().syncUninterruptibly();
        }

        if (loopGroup != null) {
            loopGroup.shutdownGracefully(SHUTDOWN_QUIET_MILLIS, SHUTDOWN_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS).syncUninterruptibly();
        }
    }

    private void connect() {
        final Bootstrap bootstrap = this.bootstrap;

        if (!running || bootstrap == null) {
            return;
        }

        final ChannelFuture future = bootstrap.connect(configuration.host(), configuration.port());

        channel = future.channel();
        future.addListener(result -> {
            if (!result.isSuccess()) {
                logger.warn("Cannot connect to the authentication server {}:{}, retry in {}", configuration.host(), configuration.port(), configuration.reconnectDelay());
            }
        });
        future.channel().closeFuture().addListener(closed -> reconnectLater());
    }

    private void reconnectLater() {
        final EventLoopGroup loopGroup = this.loopGroup;

        if (running && loopGroup != null && !loopGroup.isShuttingDown()) {
            loopGroup.schedule(this::connect, configuration.reconnectDelay().toMillis(), TimeUnit.MILLISECONDS);
        }
    }
}
