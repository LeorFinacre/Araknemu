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

package fr.quatrevieux.araknemu.game.listener.player.alignment;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.event.AlignmentUpdated;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.game.RefreshSprite;

/**
 * Send the new alignment to the player, and refresh its sprite on the map if needed (wings, grade)
 */
public final class SendAlignmentUpdate implements Listener<AlignmentUpdated> {
    private final GamePlayer player;

    public SendAlignmentUpdate(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(AlignmentUpdated event) {
        player.send(new Stats(player.scope().properties()));

        if (!event.spriteChanged() || !player.isExploring()) {
            return;
        }

        final ExplorationPlayer exploration = player.exploration();
        final ExplorationMap map = exploration.map();

        if (map != null) {
            map.send(new RefreshSprite(exploration.sprite()));
        }
    }

    @Override
    public Class<AlignmentUpdated> event() {
        return AlignmentUpdated.class;
    }
}
