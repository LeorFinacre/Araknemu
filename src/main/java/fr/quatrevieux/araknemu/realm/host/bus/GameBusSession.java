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

import fr.quatrevieux.araknemu.core.network.bus.BusLink;
import fr.quatrevieux.araknemu.core.network.bus.BusListener;
import fr.quatrevieux.araknemu.core.network.bus.BusProtocol;
import fr.quatrevieux.araknemu.realm.host.GameHost;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.concurrent.TimeUnit;

/**
 * Bus connection of one game server, on the realm side
 *
 * The game server must authenticate with the challenge, then it is declared to the hosts,
 * with a {@link RemoteGameConnector}
 */
public final class GameBusSession implements BusListener {
    private final GameBusServer server;
    private final String challenge = BusProtocol.challenge();

    private volatile @Nullable RemoteGameConnector connector;
    private volatile int serverId;

    public GameBusSession(GameBusServer server) {
        this.server = server;
    }

    @Override
    public void opened(BusLink link) {
        link.send(BusProtocol.CHALLENGE + " " + challenge);
        server.scheduler().schedule(
            () -> {
                if (connector == null && link.isOpen()) {
                    server.logger().warn("Bus connection {} not authenticated in time", link);
                    link.close();
                }
            },
            server.configuration().timeout().toMillis(),
            TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void received(BusLink link, String message) {
        final String[] parts = StringUtils.split(message, ' ');

        if (parts.length == 0) {
            return;
        }

        try {
            if (connector == null) {
                authenticate(link, parts);
            } else {
                handle(connector, parts);
            }
        } catch (RuntimeException e) {
            server.logger().warn("Invalid bus message from {} : {}", link, message, e);
        }
    }

    @Override
    public void closed(BusLink link) {
        final RemoteGameConnector connector = this.connector;

        if (connector == null) {
            return;
        }

        this.connector = null;
        connector.disconnected();
        server.disconnected(serverId, connector);
    }

    @SuppressWarnings("array.access.unsafe.high.constant") // The length is checked
    private void authenticate(BusLink link, String[] parts) {
        if (parts.length != 5 || !BusProtocol.HELLO.equals(parts[0])) {
            reject(link, "authentication required");
            return;
        }

        if (!BusProtocol.verify(server.configuration().key(), challenge, parts[1])) {
            reject(link, "bad key");
            return;
        }

        final int id = Integer.parseInt(parts[2]);
        final RemoteGameConnector connector = new RemoteGameConnector(
            id,
            link,
            server.scheduler(),
            server.configuration().timeout(),
            server.logger()
        );

        if (!server.register(id, connector, Integer.parseInt(parts[3]), parts[4])) {
            reject(link, "server " + id + " is already connected");
            return;
        }

        this.connector = connector;
        this.serverId = id;

        link.send(BusProtocol.WELCOME);
        server.logger().info("Game server {} connected from {}", id, link);
    }

    // A malformed message raises an exception, logged by received()
    @SuppressWarnings("array.access.unsafe.high.constant")
    private void handle(RemoteGameConnector connector, String[] parts) {
        switch (parts[0]) {
            case BusProtocol.STATE:
                server.updateState(serverId, GameHost.State.valueOf(parts[1]), "1".equals(parts[2]));
                break;

            case BusProtocol.RESPONSE:
                connector.response(Integer.parseInt(parts[1]), parts.length > 2 ? parts[2] : "");
                break;

            default:
                server.logger().warn("Unknown bus message {} from game server {}", parts[0], serverId);
        }
    }

    private void reject(BusLink link, String reason) {
        server.logger().warn("Bus connection {} rejected : {}", link, reason);
        link.send(BusProtocol.ERROR + " " + reason);
        link.close();
    }
}
