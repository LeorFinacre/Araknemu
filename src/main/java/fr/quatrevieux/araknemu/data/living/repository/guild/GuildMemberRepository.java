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

package fr.quatrevieux.araknemu.data.living.repository.guild;

import fr.quatrevieux.araknemu.core.dbal.repository.MutableRepository;
import fr.quatrevieux.araknemu.core.dbal.repository.RepositoryException;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;

import java.util.Collection;

/**
 * Repository for guild members
 * The add method will insert or replace the membership of the character
 */
public interface GuildMemberRepository extends MutableRepository<GuildMember> {
    /**
     * Get all members of the given guild
     *
     * @param guildId The guild id
     */
    public Collection<GuildMember> byGuild(int guildId);

    /**
     * Save the mutable fields of the member (rank, rights, experience)
     *
     * @param member The member to save
     *
     * @throws RepositoryException When the member cannot be saved
     */
    public void save(GuildMember member) throws RepositoryException;
}
