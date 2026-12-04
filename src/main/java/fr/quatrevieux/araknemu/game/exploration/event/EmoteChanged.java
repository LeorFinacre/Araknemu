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

package fr.quatrevieux.araknemu.game.exploration.event;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;

/**
 * An emote has been played or stopped by the player
 * This event is dispatched on the player and on its map
 */
public final class EmoteChanged {
    private final ExplorationPlayer player;
    private final Emote emote;
    private final boolean active;

    public EmoteChanged(ExplorationPlayer player, Emote emote, boolean active) {
        this.player = player;
        this.emote = emote;
        this.active = active;
    }

    public ExplorationPlayer player() {
        return player;
    }

    public Emote emote() {
        return emote;
    }

    /**
     * true if the emote is played, false if a static emote is stopped
     */
    public boolean active() {
        return active;
    }
}
