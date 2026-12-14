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

package fr.quatrevieux.araknemu.game.trace;

import fr.quatrevieux.araknemu.core.network.SessionClosed;
import fr.quatrevieux.araknemu.core.network.SessionCreated;
import fr.quatrevieux.araknemu.core.network.session.AbstractDelegatedSession;
import fr.quatrevieux.araknemu.core.network.session.Session;
import fr.quatrevieux.araknemu.core.network.session.SessionConfigurator;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

class SessionTraceTest extends GameBaseCase {
    private Logger connection;
    private Logger packets;

    static class TestSession extends AbstractDelegatedSession {
        public TestSession(Session session) {
            super(session);
        }
    }

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        connection = Mockito.mock(Logger.class);
        packets = Mockito.mock(Logger.class);
    }

    private Session session() {
        SessionConfigurator<TestSession> configurator = new SessionConfigurator<>(TestSession::new);
        configurator.add(new SessionTrace.Configurator<>(
            configuration.trace(),
            category -> category.equals("connection") ? connection : packets
        ));
        // Last middleware : the packets are handled
        configurator.add((inner, session) -> inner.addReceiveMiddleware((packet, next) -> {}));

        return configurator.create(new DummyChannel());
    }

    @Test
    void connection() {
        Session session = session();

        session.receive(new SessionCreated());
        Mockito.verify(connection).info("[{}] Session opened", session);

        session.receive(new SessionClosed());
        Mockito.verify(connection).info(ArgumentMatchers.eq("[{}] Session closed after {}s"), ArgumentMatchers.eq(session), ArgumentMatchers.anyLong());
    }

    @Test
    void packetsDisabledByDefault() {
        Session session = session();

        session.receive("my packet");
        session.send("sent packet");

        Mockito.verifyNoInteractions(packets);
        Mockito.verifyNoInteractions(connection);
    }

    @Test
    void packets() {
        setConfigValue("trace.packets", "true");
        Session session = session();

        session.receive("my packet");
        session.send("sent packet");

        Mockito.verify(packets).info("[{}] Recv << {}", session, "my packet");
        Mockito.verify(packets).info("[{}] Send >> {}", session, "sent packet");
    }

    @Test
    void allDisabled() {
        setConfigValue("trace.connection", "false");
        Session session = session();

        session.receive(new SessionCreated());
        session.receive("my packet");
        session.receive(new SessionClosed());

        Mockito.verifyNoInteractions(packets);
        Mockito.verifyNoInteractions(connection);
    }
}
