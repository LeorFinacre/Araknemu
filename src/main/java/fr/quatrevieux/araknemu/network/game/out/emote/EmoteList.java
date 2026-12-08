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

import fr.quatrevieux.araknemu.game.player.emote.EmoteBook;

/**
 * Send the emotes known by the player, as bit set
 *
 * The second bit set is unused : always 0
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Emotes.as#L62
 */
public final class EmoteList {
    private final EmoteBook emotes;

    public EmoteList(EmoteBook emotes) {
        this.emotes = emotes;
    }

    @Override
    public String toString() {
        return "eL" + emotes.toBitSet() + "|0";
    }
}
