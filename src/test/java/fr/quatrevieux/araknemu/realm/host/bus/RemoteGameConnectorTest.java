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

import fr.quatrevieux.araknemu.realm.authentication.AuthenticationAccount;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteGameConnectorTest {
    private ScheduledExecutorService scheduler;
    private BusLinkStub link;
    private RemoteGameConnector connector;
    private AuthenticationAccount account;
    private final List<Object> responses = new CopyOnWriteArrayList<>();

    @BeforeEach
    void setUp() {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        link = new BusLinkStub();
        connector = new RemoteGameConnector(2, link, scheduler, Duration.ofMillis(100), LogManager.getLogger(RemoteGameConnectorTest.class));
        account = mock(AuthenticationAccount.class);
        when(account.id()).thenReturn(42);
    }

    @AfterEach
    void tearDown() {
        scheduler.shutdownNow();
    }

    @Test
    void checkLogin() {
        connector.checkLogin(account, responses::add);
        connector.checkLogin(account, responses::add);

        assertEquals(List.of("LOGIN 1 42", "LOGIN 2 42"), link.sent);
        assertTrue(responses.isEmpty());

        connector.response(2, "0");
        connector.response(1, "1");

        assertEquals(List.of(false, true), responses);
    }

    @Test
    void token() {
        connector.token(account, responses::add);

        assertEquals(List.of("TOKEN 1 42"), link.sent);

        connector.response(1, "abcdef");
        connector.response(1, "ignored");

        assertEquals(List.of("abcdef"), responses);
    }

    @Test
    void timeout() throws InterruptedException {
        connector.checkLogin(account, responses::add);
        connector.token(account, responses::add);

        Thread.sleep(300);

        assertEquals(List.of(false, ""), responses);

        connector.response(1, "1");
        assertEquals(2, responses.size());
    }

    @Test
    void disconnected() {
        connector.checkLogin(account, responses::add);
        connector.token(account, responses::add);

        link.open = false;
        connector.disconnected();

        assertFalse(connector.connected());
        assertEquals(List.of(false, ""), responses);
    }

    @Test
    void requestOnClosedLinkFailsImmediately() {
        link.open = false;

        connector.checkLogin(account, responses::add);
        connector.token(account, responses::add);

        assertTrue(link.sent.isEmpty());
        assertEquals(List.of(false, ""), responses);
    }
}
