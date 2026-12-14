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

package fr.quatrevieux.araknemu.game.guild;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GuildBoostTest {
    @Test
    void byCode() {
        assertSame(GuildBoost.PROSPECTING, GuildBoost.byCode('p'));
        assertSame(GuildBoost.WISDOM, GuildBoost.byCode('x'));
        assertSame(GuildBoost.PODS, GuildBoost.byCode('o'));
        assertSame(GuildBoost.TAX_COLLECTORS, GuildBoost.byCode('k'));
        assertNull(GuildBoost.byCode('z'));
    }

    @Test
    void values() {
        assertEquals(1, GuildBoost.PODS.cost());
        assertEquals(20, GuildBoost.PODS.gain());
        assertEquals(5000, GuildBoost.PODS.max());
        assertEquals(10, GuildBoost.TAX_COLLECTORS.cost());
        assertEquals(50, GuildBoost.TAX_COLLECTORS.max());

        assertEquals(100, GuildBoost.PROSPECTING.initial());
        assertEquals(100, GuildBoost.WISDOM.initial());
        assertEquals(1000, GuildBoost.PODS.initial());
        assertEquals(1, GuildBoost.TAX_COLLECTORS.initial());
        assertEquals(500, GuildBoost.PROSPECTING.max());
        assertEquals(400, GuildBoost.WISDOM.max());
    }

    @Test
    void getAndSet() {
        Guild guild = new Guild(1, 1, "Guild", new GuildEmblem(1, 2, 3, 4), 1, 0, 0, 1000, 100, 110, 1, new HashMap<>());

        assertEquals(1000, GuildBoost.PODS.get(guild));
        assertEquals(100, GuildBoost.PROSPECTING.get(guild));
        assertEquals(110, GuildBoost.WISDOM.get(guild));
        assertEquals(1, GuildBoost.TAX_COLLECTORS.get(guild));

        GuildBoost.PODS.set(guild, 1020);
        GuildBoost.PROSPECTING.set(guild, 101);
        GuildBoost.WISDOM.set(guild, 111);
        GuildBoost.TAX_COLLECTORS.set(guild, 2);

        assertEquals(1020, guild.taxCollectorPods());
        assertEquals(101, guild.taxCollectorProspecting());
        assertEquals(111, guild.taxCollectorWisdom());
        assertEquals(2, guild.maxTaxCollectors());
    }
}
