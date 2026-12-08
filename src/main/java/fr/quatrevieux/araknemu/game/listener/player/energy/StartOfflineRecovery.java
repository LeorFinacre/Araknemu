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

package fr.quatrevieux.araknemu.game.listener.player.energy;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.player.GamePlayer;

import java.time.Instant;

/**
 * Save the disconnection instant, to compute the energy recovered while offline
 * Must be registered before {@link fr.quatrevieux.araknemu.game.listener.player.SavePlayer}
 */
public final class StartOfflineRecovery implements Listener<Disconnected> {
    private final GamePlayer player;

    public StartOfflineRecovery(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(Disconnected event) {
        player.properties().energy().setOfflineSince(Instant.now());
    }

    @Override
    public Class<Disconnected> event() {
        return Disconnected.class;
    }
}
