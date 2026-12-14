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
import fr.quatrevieux.araknemu.core.network.session.ConfigurableSession;
import fr.quatrevieux.araknemu.core.network.session.Session;
import fr.quatrevieux.araknemu.core.network.session.SessionConfigurator;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Trace the opening and closing of the sessions ("connection" category), and the packets ("packets" category)
 *
 * The session is described with its IP address, and its account and player when logged
 */
public final class SessionTrace implements ConfigurableSession.ReceivePacketMiddleware, ConfigurableSession.SendPacketTransformer {
    private final Session session;
    private final @Nullable Logger connectionLogger;
    private final @Nullable Logger packetsLogger;
    private long openedAt = System.currentTimeMillis();

    public SessionTrace(Session session, @Nullable Logger connectionLogger, @Nullable Logger packetsLogger) {
        this.session = session;
        this.connectionLogger = connectionLogger;
        this.packetsLogger = packetsLogger;
    }

    @Override
    public void handlePacket(Object packet, Consumer<Object> next) {
        if (packet instanceof SessionCreated) {
            openedAt = System.currentTimeMillis();

            if (connectionLogger != null) {
                connectionLogger.info("[{}] Session opened", session);
            }
        } else if (packet instanceof SessionClosed) {
            // Log before handling the packet : the account and the player are detached by the handler
            if (connectionLogger != null) {
                connectionLogger.info("[{}] Session closed after {}s", session, (System.currentTimeMillis() - openedAt) / 1000);
            }
        } else if (packetsLogger != null) {
            packetsLogger.info("[{}] Recv << {}", session, packet);
        }

        next.accept(packet);
    }

    @Override
    public Object transformPacket(Object packet) {
        if (packetsLogger != null) {
            packetsLogger.info("[{}] Send >> {}", session, packet);
        }

        return packet;
    }

    public static final class Configurator<S extends Session> implements SessionConfigurator.Configurator<S> {
        private final @Nullable Logger connectionLogger;
        private final @Nullable Logger packetsLogger;

        public Configurator(GameConfiguration.TraceConfiguration configuration, Function<String, Logger> loggers) {
            this.connectionLogger = configuration.connection() ? loggers.apply("connection") : null;
            this.packetsLogger = configuration.packets() ? loggers.apply("packets") : null;
        }

        public Configurator(GameConfiguration.TraceConfiguration configuration) {
            this(configuration, GameTrace::logger);
        }

        @Override
        public void configure(ConfigurableSession inner, S session) {
            if (connectionLogger == null && packetsLogger == null) {
                return;
            }

            final SessionTrace trace = new SessionTrace(session, connectionLogger, packetsLogger);

            inner.addReceiveMiddleware(trace);

            if (packetsLogger != null) {
                inner.addSendTransformer(trace);
            }
        }
    }
}
