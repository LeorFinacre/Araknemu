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

package fr.quatrevieux.araknemu.network.game.out.chat;

import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.util.Escape;

/**
 * Message said by a npc on the map channel
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Chat.as#L225
 */
public final class NpcMessage {
    private final int npcId;
    private final String name;
    private final String message;

    /**
     * @param npcId The npc sprite id
     * @param name The displayed name of the npc
     * @param message The message
     */
    public NpcMessage(int npcId, String name, String message) {
        this.npcId = npcId;
        this.name = name;
        this.message = message;
    }

    @Override
    public String toString() {
        return "cMK" + ChannelType.MESSAGES.identifier() + "|" + npcId + "|" + Escape.html(name) + "|" + Escape.html(message) + "|";
    }
}
