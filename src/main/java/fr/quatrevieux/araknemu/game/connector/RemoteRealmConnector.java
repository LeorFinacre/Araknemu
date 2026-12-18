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

package fr.quatrevieux.araknemu.game.connector;

import fr.quatrevieux.araknemu.core.network.bus.BusLink;
import fr.quatrevieux.araknemu.core.network.bus.BusListener;
import fr.quatrevieux.araknemu.core.network.bus.BusProtocol;
import fr.quatrevieux.araknemu.realm.host.GameHost;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Connector to an authentication server running in another process, through its bus
 *
 * The declaration and the state of the game server are kept, and sent again at each (re)connection
 */
public final class RemoteRealmConnector implements RealmConnector, BusListener {
    private final String key;
    private final ConnectorService service;
    private final Logger logger;

    private volatile @Nullable String declaration;
    private volatile GameHost.State state = GameHost.State.OFFLINE;
    private volatile boolean canLog = false;
    private volatile @Nullable BusLink link;
    private volatile @Nullable String challenge;
    private volatile boolean authenticated = false;

    public RemoteRealmConnector(String key, ConnectorService service, Logger logger) {
        this.key = key;
        this.service = service;
        this.logger = logger;
    }

    @Override
    public void declare(int id, int port, String ip) {
        declaration = id + " " + port + " " + ip;
        hello();
    }

    @Override
    public void updateState(int id, GameHost.State state, boolean canLog) {
        this.state = state;
        this.canLog = canLog;

        sendState();
    }

    /**
     * Check if the game server is connected and authenticated to the authentication server
     */
    public boolean authenticated() {
        return authenticated;
    }

    @Override
    public void opened(BusLink link) {
        this.link = link;
    }

    @Override
    public void received(BusLink link, String message) {
        final String[] parts = StringUtils.split(message, ' ');

        if (parts.length == 0) {
            return;
        }

        try {
            handle(link, parts);
        } catch (RuntimeException e) {
            logger.warn("Invalid bus message from the authentication server : {}", message, e);
        }
    }

    @Override
    public void closed(BusLink link) {
        if (this.link == link) {
            this.link = null;
            this.challenge = null;

            if (authenticated) {
                logger.warn("Connection to the authentication server lost");
            }

            authenticated = false;
        }
    }

    // A malformed message raises an exception, logged by received()
    @SuppressWarnings("array.access.unsafe.high.constant")
    private void handle(BusLink link, String[] parts) {
        switch (parts[0]) {
            case BusProtocol.CHALLENGE:
                challenge = parts[1];
                hello();
                break;

            case BusProtocol.WELCOME:
                authenticated = true;
                logger.info("Connected to the authentication server");
                sendState();
                break;

            case BusProtocol.ERROR:
                logger.error("Refused by the authentication server : {}", String.join(" ", parts));
                break;

            case BusProtocol.LOGIN:
                link.send(BusProtocol.RESPONSE + " " + parts[1] + " " + (service.isLogged(Integer.parseInt(parts[2])) ? "1" : "0"));
                break;

            case BusProtocol.TOKEN:
                link.send(BusProtocol.RESPONSE + " " + parts[1] + " " + service.token(Integer.parseInt(parts[2])));
                break;

            default:
                logger.warn("Unknown bus message {} from the authentication server", parts[0]);
        }
    }

    private void hello() {
        final BusLink link = this.link;
        final String challenge = this.challenge;
        final String declaration = this.declaration;

        if (link != null && challenge != null && declaration != null && !authenticated) {
            link.send(BusProtocol.HELLO + " " + BusProtocol.sign(key, challenge) + " " + declaration);
        }
    }

    private void sendState() {
        final BusLink link = this.link;

        if (link != null && authenticated) {
            link.send(BusProtocol.STATE + " " + state.name() + " " + (canLog ? "1" : "0"));
        }
    }
}
