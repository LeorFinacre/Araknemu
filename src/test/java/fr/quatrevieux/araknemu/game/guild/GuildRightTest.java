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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildRightTest {
    @Test
    void values() {
        assertEquals(1, GuildRight.BOSS.value());
        assertEquals(2, GuildRight.MANAGE_BOOST.value());
        assertEquals(16, GuildRight.BAN.value());
        assertEquals(16384, GuildRight.MANAGE_OTHER_MOUNT.value());
        assertEquals(29695, GuildRight.ALL);
    }

    @Test
    void in() {
        assertTrue(GuildRight.BAN.in(16 | 8));
        assertTrue(GuildRight.INVITE.in(16 | 8));
        assertFalse(GuildRight.BOSS.in(16 | 8));
        assertFalse(GuildRight.MANAGE_BOOST.in(GuildRight.BOSS.value()));
    }
}
