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
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.network.game.in.guild.BoostGuildCharacteristicRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildBoosts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoostGuildCharacteristicTest extends GuildHandlerTestCase {
    @Test
    void success() throws Exception {
        GameGuild guild = createGuild();
        guild.addExperience(15000);

        handlePacket(new BoostGuildCharacteristicRequest('o'));

        assertEquals(1020, guild.characteristic(GuildBoost.PODS));
        assertEquals(14, guild.boostPoints());
        requestStack.assertLast(new GuildBoosts(guild, 0));
    }

    @Test
    void notEnoughPointsShouldRefreshClient() throws Exception {
        GameGuild guild = createGuild();

        handlePacket(new BoostGuildCharacteristicRequest('o'));

        assertEquals(1000, guild.characteristic(GuildBoost.PODS));
        requestStack.assertLast(new GuildBoosts(guild, 0));
    }

    @Test
    void invalidCharacteristic() throws Exception {
        GameGuild guild = createGuild();
        guild.addExperience(15000);

        handlePacket(new BoostGuildCharacteristicRequest('z'));

        assertEquals(15, guild.boostPoints());
        requestStack.assertLast(new GuildBoosts(guild, 0));
    }

    @Test
    void withoutGuild() throws Exception {
        handlePacket(new BoostGuildCharacteristicRequest('o'));

        requestStack.assertEmpty();
    }
}
