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

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;

/**
 * Send the guild of the player, with its rights
 *
 * Format: gS[name]|[backgroundId]|[backgroundColor]|[symbolId]|[symbolColor]|[rights]
 * All numbers are encoded in base 36
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L155
 */
public final class GuildStats {
    private final GameGuildMember member;

    public GuildStats(GameGuildMember member) {
        this.member = member;
    }

    @Override
    public String toString() {
        final GuildEmblem emblem = member.guild().emblem();

        return "gS" + member.guild().name() + "|" +
            Integer.toString(emblem.backgroundId(), 36) + "|" +
            Integer.toString(emblem.backgroundColor(), 36) + "|" +
            Integer.toString(emblem.symbolId(), 36) + "|" +
            Integer.toString(emblem.symbolColor(), 36) + "|" +
            Integer.toString(member.rights(), 36)
        ;
    }
}
