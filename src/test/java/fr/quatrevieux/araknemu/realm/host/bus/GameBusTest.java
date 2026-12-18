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

import fr.quatrevieux.araknemu.core.config.IniDriver;
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.connector.ConnectorService;
import fr.quatrevieux.araknemu.game.connector.RemoteRealmConnector;
import fr.quatrevieux.araknemu.game.connector.bus.RealmBusClient;
import fr.quatrevieux.araknemu.realm.RealmConfiguration;
import fr.quatrevieux.araknemu.realm.authentication.AuthenticationAccount;
import fr.quatrevieux.araknemu.realm.host.GameConnector;
import fr.quatrevieux.araknemu.realm.host.GameHost;
import fr.quatrevieux.araknemu.realm.host.HostService;
import org.apache.logging.log4j.LogManager;
import org.ini4j.Ini;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Authentication server and several game servers connected with the bus, on real sockets
 */
class GameBusTest {
    private static final int GAME_SERVERS = 5;

    private HostService hosts;
    private GameBusServer server;
    private AuthenticationAccount account;
    private final List<RealmBusClient> clients = new ArrayList<>();

    @BeforeEach
    void setUp() throws Exception {
        hosts = new HostService(mock(PlayerRepository.class), mock(Dispatcher.class));
        server = startServer(0);
        account = mock(AuthenticationAccount.class);
        when(account.id()).thenReturn(42);
    }

    @AfterEach
    void tearDown() {
        clients.forEach(RealmBusClient::shutdown);
        server.shutdown();
    }

    @Test
    void manyGameServers() throws Exception {
        final List<RealmBusClient> games = new ArrayList<>();

        for (int id = 1; id <= GAME_SERVERS; ++id) {
            games.add(startGame(id, "secret", id == 4));
        }

        awaitUntil(() -> hosts.all().size() == GAME_SERVERS && hosts.all().stream().allMatch(host -> host.state() == GameHost.State.ONLINE && host.canLog()));

        for (int id = 1; id <= GAME_SERVERS; ++id) {
            assertEquals(5000 + id, hosts.get(id).port());
            assertEquals("127.0.0.1", hosts.get(id).ip());
        }

        // The account is logged on the server 4
        assertTrue(checkLogin());

        final CompletableFuture<String> token = new CompletableFuture<>();
        hosts.get(3).connector().token(account, token::complete);
        assertEquals("token3", token.get(5, TimeUnit.SECONDS));

        // The server 4 is stopped
        games.get(3).shutdown();

        awaitUntil(() -> hosts.get(4).state() == GameHost.State.OFFLINE && !hosts.get(4).canLog());
        assertFalse(checkLogin());
        assertTrue(hosts.isAvailable(5));
        assertFalse(hosts.isAvailable(4));
    }

    @Test
    void sameServerIdIsRejectedUntilTheFirstOneIsStopped() throws Exception {
        final RealmBusClient first = startGame(1, "secret", false);
        awaitUntil(() -> hosts.isAvailable(1));
        final GameConnector firstConnector = hosts.get(1).connector();

        startGame(1, "secret", false);
        Thread.sleep(500);
        assertTrue(hosts.get(1).connector() == firstConnector);

        // The second server takes the place once the first is stopped
        first.shutdown();
        awaitUntil(() -> hosts.get(1).connector() != firstConnector && hosts.isAvailable(1));
    }

    @Test
    void badKeyIsRejected() throws Exception {
        startGame(1, "bad key", false);
        Thread.sleep(500);

        assertTrue(hosts.all().isEmpty());
    }

    @Test
    void localServerIdCannotBeTaken() throws Exception {
        final GameHost local = new GameHost(mock(GameConnector.class), 1, 5555, "127.0.0.1");
        hosts.declare(local);

        startGame(1, "secret", false);
        startGame(2, "secret", false);

        awaitUntil(() -> hosts.isAvailable(2));
        assertTrue(hosts.get(1) == local);
    }

    @Test
    void reconnectWhenTheAuthenticationServerRestarts() throws Exception {
        startGame(1, "secret", false);
        awaitUntil(() -> hosts.isAvailable(1));

        final int port = server.port();
        server.shutdown();
        awaitUntil(() -> !hosts.isAvailable(1));

        server = startServer(port);
        awaitUntil(() -> hosts.isAvailable(1));
    }

    private boolean checkLogin() throws Exception {
        final CompletableFuture<Boolean> logged = new CompletableFuture<>();

        hosts.checkLogin(account, logged::complete);

        return logged.get(5, TimeUnit.SECONDS);
    }

    private GameBusServer startServer(int port) throws Exception {
        final Ini ini = new Ini();
        ini.put("realm", "bus.enabled", "true");
        ini.put("realm", "bus.port", Integer.toString(port));
        ini.put("realm", "bus.key", "secret");
        ini.put("realm", "bus.timeout", "1s");

        final GameBusServer server = new GameBusServer(
            new RealmConfiguration(new IniDriver(ini).pool("realm")).bus(),
            hosts,
            LogManager.getLogger(GameBusServer.class)
        );

        server.boot();

        return server;
    }

    private RealmBusClient startGame(int id, String key, boolean logged) throws Exception {
        final Ini ini = new Ini();
        ini.put("game", "realm.remote", "true");
        ini.put("game", "realm.port", Integer.toString(server.port()));
        ini.put("game", "realm.key", key);
        ini.put("game", "realm.reconnectDelay", "0.1s");

        final ConnectorService service = mock(ConnectorService.class);
        when(service.isLogged(42)).thenReturn(logged);
        when(service.token(42)).thenReturn("token" + id);

        final RemoteRealmConnector connector = new RemoteRealmConnector(key, service, LogManager.getLogger(RemoteRealmConnector.class));
        connector.declare(id, 5000 + id, "127.0.0.1");
        connector.updateState(id, GameHost.State.ONLINE, true);

        final RealmBusClient client = new RealmBusClient(
            new GameConfiguration(new IniDriver(ini).pool("game")).realm(),
            connector,
            LogManager.getLogger(RealmBusClient.class)
        );

        client.boot();
        clients.add(client);

        return client;
    }

    private static void awaitUntil(BooleanSupplier condition) throws InterruptedException {
        final long end = System.currentTimeMillis() + 10_000;

        while (System.currentTimeMillis() < end) {
            if (condition.getAsBoolean()) {
                return;
            }

            Thread.sleep(20);
        }

        fail("Condition not reached in time");
    }
}
