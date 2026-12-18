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

import fr.quatrevieux.araknemu.core.network.bus.BusProtocol;
import fr.quatrevieux.araknemu.realm.host.GameHost;
import fr.quatrevieux.araknemu.realm.host.bus.BusLinkStub;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteRealmConnectorTest {
    private ConnectorService service;
    private RemoteRealmConnector connector;
    private BusLinkStub link;

    @BeforeEach
    void setUp() {
        service = mock(ConnectorService.class);
        connector = new RemoteRealmConnector("secret", service, LogManager.getLogger(RemoteRealmConnectorTest.class));
        link = new BusLinkStub();
    }

    @Test
    void authenticationAfterDeclare() {
        connector.declare(3, 5556, "10.0.0.2");
        connector.updateState(3, GameHost.State.ONLINE, true);
        connector.opened(link);
        connector.received(link, "CHALLENGE abcd");

        assertEquals(List.of("HELLO " + BusProtocol.sign("secret", "abcd") + " 3 5556 10.0.0.2"), link.sent);
        assertFalse(connector.authenticated());

        connector.received(link, "WELCOME");

        assertTrue(connector.authenticated());
        assertEquals("STATE ONLINE 1", link.sent.get(1));
    }

    @Test
    void declareAfterChallenge() {
        connector.opened(link);
        connector.received(link, "CHALLENGE abcd");

        assertTrue(link.sent.isEmpty());

        connector.declare(3, 5556, "10.0.0.2");

        assertEquals(List.of("HELLO " + BusProtocol.sign("secret", "abcd") + " 3 5556 10.0.0.2"), link.sent);
    }

    @Test
    void stateNotSentBeforeAuthentication() {
        connector.opened(link);
        connector.updateState(3, GameHost.State.SAVING, false);

        assertTrue(link.sent.isEmpty());
    }

    @Test
    void updateStateWhenAuthenticated() {
        authenticate();
        connector.updateState(3, GameHost.State.SAVING, false);

        assertEquals("STATE SAVING 0", link.sent.get(link.sent.size() - 1));
    }

    @Test
    void loginAndToken() {
        authenticate();
        when(service.isLogged(42)).thenReturn(true);
        when(service.isLogged(43)).thenReturn(false);
        when(service.token(42)).thenReturn("tok42");

        connector.received(link, "LOGIN 5 42");
        connector.received(link, "LOGIN 6 43");
        connector.received(link, "TOKEN 7 42");

        assertEquals(List.of("R 5 1", "R 6 0", "R 7 tok42"), link.sent.subList(link.sent.size() - 3, link.sent.size()));
    }

    @Test
    void malformedMessageIgnored() {
        authenticate();
        final int count = link.sent.size();

        connector.received(link, "LOGIN");
        connector.received(link, "TOKEN 1 notanumber");
        connector.received(link, "");

        assertEquals(count, link.sent.size());
    }

    @Test
    void closedThenReconnected() {
        authenticate();
        connector.closed(link);

        assertFalse(connector.authenticated());

        final BusLinkStub newLink = new BusLinkStub();

        connector.opened(newLink);
        connector.received(newLink, "CHALLENGE ef01");
        connector.received(newLink, "WELCOME");

        assertEquals(List.of("HELLO " + BusProtocol.sign("secret", "ef01") + " 3 5556 10.0.0.2", "STATE ONLINE 1"), newLink.sent);
    }

    private void authenticate() {
        connector.declare(3, 5556, "10.0.0.2");
        connector.updateState(3, GameHost.State.ONLINE, true);
        connector.opened(link);
        connector.received(link, "CHALLENGE abcd");
        connector.received(link, "WELCOME");
    }
}
