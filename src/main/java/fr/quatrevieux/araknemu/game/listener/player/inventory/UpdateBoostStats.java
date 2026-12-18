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

package fr.quatrevieux.araknemu.game.listener.player.inventory;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.event.BuffChanged;

/**
 * Rebuild the boost stats of the player when a buff item is added or removed
 */
public final class UpdateBoostStats implements Listener<BuffChanged> {
    private final GamePlayer player;

    public UpdateBoostStats(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(BuffChanged event) {
        player.properties().characteristics().rebuildBoostStats();
    }

    @Override
    public Class<BuffChanged> event() {
        return BuffChanged.class;
    }
}
