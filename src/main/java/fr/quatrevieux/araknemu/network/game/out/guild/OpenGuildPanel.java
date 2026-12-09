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

package fr.quatrevieux.araknemu.network.game.out.guild;

/**
 * Open the guild panel on a tab, like when a guild potion is used
 * If the player has no guild, the client displays an error instead
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L775
 */
public final class OpenGuildPanel {
    /**
     * The houses shared with the guild
     */
    public static final OpenGuildPanel HOUSES = new OpenGuildPanel('T');

    /**
     * The mount parks of the guild
     */
    public static final OpenGuildPanel MOUNT_PARKS = new OpenGuildPanel('F');

    private final char tab;

    private OpenGuildPanel(char tab) {
        this.tab = tab;
    }

    @Override
    public String toString() {
        return "gU" + tab;
    }
}
