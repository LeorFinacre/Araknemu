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

package fr.quatrevieux.araknemu.realm.host.bus;

import fr.quatrevieux.araknemu.core.BootException;
import fr.quatrevieux.araknemu.core.Service;
import fr.quatrevieux.araknemu.core.network.bus.NettyBusLink;
import fr.quatrevieux.araknemu.realm.RealmConfiguration;
import fr.quatrevieux.araknemu.realm.host.GameHost;
import fr.quatrevieux.araknemu.realm.host.HostService;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Bus server of the realm : the game servers running in other processes connect to it
 *
 * Any number of game servers can be connected at the same time, each one with its own server id.
 * A server id can be used by only one connected game server, or by the local game server.
 */
public final class GameBusServer implements Service {
    private static final long SHUTDOWN_QUIET_MILLIS = 100;
    private static final long SHUTDOWN_TIMEOUT_MILLIS = 2000;

    private final RealmConfiguration.Bus configuration;
    private final HostService hosts;
    private final Logger logger;

    private @MonotonicNonNull EventLoopGroup loopGroup;
    private @MonotonicNonNull Channel channel;
    private @MonotonicNonNull ScheduledExecutorService scheduler;

    public GameBusServer(RealmConfiguration.Bus configuration, HostService hosts, Logger logger) {
        this.configuration = configuration;
        this.hosts = hosts;
        this.logger = logger;
    }

    @Override
    public void boot() throws BootException {
        if (configuration.key().isEmpty()) {
            throw new BootException("The bus key must be configured ([realm] bus.key) to enable the bus");
        }

        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            final Thread thread = new Thread(runnable, "realm-bus");

            thread.setDaemon(true);

            return thread;
        });

        try {
            channel = new ServerBootstrap()
                .group(loopGroup = new NioEventLoopGroup(1))
                .channel(NioServerSocketChannel.class)
                .childHandler(NettyBusLink.initializer(() -> new GameBusSession(this)))
                .bind(configuration.ip(), configuration.port())
                .sync()
                .channel()
            ;
        } catch (Exception e) {
            throw new BootException("Cannot start the bus on " + configuration.ip() + ":" + configuration.port(), e);
        }

        logger.info("Bus for the game servers listening on {}:{}", configuration.ip(), port());
    }

    @Override
    public void shutdown() {
        if (loopGroup == null || loopGroup.isShuttingDown()) {
            return;
        }

        if (channel != null) {
            channel.close().syncUninterruptibly();
        }

        loopGroup.shutdownGracefully(SHUTDOWN_QUIET_MILLIS, SHUTDOWN_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS).syncUninterruptibly();

        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    /**
     * Get the listened port
     * Useful when the configured port is 0 (i.e. any free port)
     */
    public int port() {
        if (channel == null) {
            return configuration.port();
        }

        return ((InetSocketAddress) channel.localAddress()).getPort();
    }

    RealmConfiguration.Bus configuration() {
        return configuration;
    }

    Logger logger() {
        return logger;
    }

    ScheduledExecutorService scheduler() {
        if (scheduler == null) {
            throw new IllegalStateException("The bus is not started");
        }

        return scheduler;
    }

    /**
     * Declare a game server which is authenticated
     *
     * @return false if the server id is already used by another game server
     */
    synchronized boolean register(int id, RemoteGameConnector connector, int port, String ip) {
        final @Nullable GameHost current = hosts.find(id);

        if (current != null) {
            final boolean replaceable = current.connector() instanceof RemoteGameConnector
                && !((RemoteGameConnector) current.connector()).connected()
            ;

            if (!replaceable) {
                return false;
            }
        }

        hosts.declare(new GameHost(connector, id, port, ip));

        return true;
    }

    /**
     * Update the state of a connected game server
     */
    void updateState(int id, GameHost.State state, boolean canLog) {
        hosts.updateHost(id, state, canLog);
    }

    /**
     * The connection of a game server is lost
     */
    synchronized void disconnected(int id, RemoteGameConnector connector) {
        final @Nullable GameHost current = hosts.find(id);

        if (current != null && current.connector() == connector) {
            hosts.updateHost(id, GameHost.State.OFFLINE, false);
            logger.info("Game server {} disconnected", id);
        }
    }
}
