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

package fr.quatrevieux.araknemu.network.game.out.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;

/**
 * Display (or stop) the emote of a player
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Emotes.as#L36
 */
public final class EmoteUsed {
    private final ExplorationPlayer player;
    private final Emote emote;
    private final boolean active;

    /**
     * @param player The player who plays the emote
     * @param emote The emote
     * @param active true to play the emote, false to stop it (go back to the static animation)
     */
    public EmoteUsed(ExplorationPlayer player, Emote emote, boolean active) {
        this.player = player;
        this.emote = emote;
        this.active = active;
    }

    @Override
    public String toString() {
        return "eUK" + player.id() + "|" + (active ? emote.id() : 0);
    }
}
