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

import fr.quatrevieux.araknemu.game.guild.GameGuildMember;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Add or update guild members
 *
 * Format: gIM+[member]|[member]...
 * With member: [id];[name];[level];[gfxId];[rank];[given xp];[xp percent];[rights];[online];[alignment];[hours since last connection]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L183
 */
public final class GuildMembers {
    private final Collection<GameGuildMember> members;

    public GuildMembers(Collection<GameGuildMember> members) {
        this.members = members;
    }

    public GuildMembers(GameGuildMember member) {
        this(Collections.singleton(member));
    }

    @Override
    public String toString() {
        return "gIM+" + members.stream().map(GuildMembers::format).collect(Collectors.joining("|"));
    }

    private static String format(GameGuildMember member) {
        return member.id() + ";" +
            member.name() + ";" +
            member.level() + ";" +
            member.gfxId() + ";" +
            member.rank() + ";" +
            member.givenExperience() + ";" +
            member.experiencePercent() + ";" +
            member.rights() + ";" +
            (member.isOnline() ? "1" : "0") + ";" +
            member.alignment().id() + ";" +
            member.hoursSinceLastConnection()
        ;
    }
}
