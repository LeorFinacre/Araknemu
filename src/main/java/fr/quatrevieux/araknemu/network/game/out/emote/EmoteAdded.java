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

/**
 * A new emote has been learned : refresh the emotes panel and display a message
 * The emote list must be sent before this packet, using {@link EmoteList}
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Emotes.as#L94
 */
public final class EmoteAdded {
    private final Emote emote;

    public EmoteAdded(Emote emote) {
        this.emote = emote;
    }

    @Override
    public String toString() {
        // The second part is the "display message" flag : 0 for a silent update
        return "eA" + emote.id() + "|1";
    }
}
