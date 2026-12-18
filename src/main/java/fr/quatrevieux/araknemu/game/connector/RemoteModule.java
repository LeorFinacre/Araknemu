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

import fr.quatrevieux.araknemu.core.di.ContainerConfigurator;
import fr.quatrevieux.araknemu.core.di.ContainerModule;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.connector.bus.RealmBusClient;
import org.apache.logging.log4j.LogManager;

/**
 * Connect the game server to an authentication server running in another process, through its bus
 *
 * {@link RealmBusClient} must be started after the game service
 */
public final class RemoteModule implements ContainerModule {
    @Override
    public void configure(ContainerConfigurator configurator) {
        configurator.persist(
            RemoteRealmConnector.class,
            container -> new RemoteRealmConnector(
                container.get(GameConfiguration.class).realm().key(),
                container.get(ConnectorService.class),
                LogManager.getLogger(RealmBusClient.class)
            )
        );

        configurator.factory(
            RealmConnector.class,
            container -> container.get(RemoteRealmConnector.class)
        );

        configurator.persist(
            RealmBusClient.class,
            container -> new RealmBusClient(
                container.get(GameConfiguration.class).realm(),
                container.get(RemoteRealmConnector.class),
                LogManager.getLogger(RealmBusClient.class)
            )
        );
    }
}
