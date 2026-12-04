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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.network.game.in.guild.BoostGuildSpellRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoostGuildSpellTest extends GuildHandlerTestCase {
    @Test
    void success() throws Exception {
        GameGuild guild = createGuild();
        guild.addExperience(15000);

        handlePacket(new BoostGuildSpellRequest(462));

        assertEquals(1, guild.spells().get(462));
        assertEquals(10, guild.boostPoints());
        requestStack.assertLast(new GuildBoosts(guild, 0));
    }

    @Test
    void invalidSpellShouldRefreshClient() throws Exception {
        GameGuild guild = createGuild();
        guild.addExperience(15000);

        handlePacket(new BoostGuildSpellRequest(404));

        assertEquals(15, guild.boostPoints());
        requestStack.assertLast(new GuildBoosts(guild, 0));
    }

    @Test
    void withoutGuild() throws Exception {
        handlePacket(new BoostGuildSpellRequest(462));

        requestStack.assertEmpty();
    }
}
