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

/**
 * Rights of a guild member
 * The value is a bit set, so rights can be combined
 * A member with {@link GuildRight#BOSS} right has all rights
 */
public enum GuildRight {
    BOSS(1),
    MANAGE_BOOST(2),
    MANAGE_RIGHTS(4),
    INVITE(8),
    BAN(16),
    MANAGE_XP_CONTRIBUTION(32),
    MANAGE_RANKS(64),
    HIRE_TAX_COLLECTOR(128),
    DEFEND_TAX_COLLECTOR(256),
    COLLECT(512),
    USE_MOUNT_PARK(4096),
    ARRANGE_MOUNT_PARK(8192),
    MANAGE_OTHER_MOUNT(16384);

    /**
     * Mask of all known rights
     */
    public static final int ALL;

    static {
        int all = 0;

        for (GuildRight right : values()) {
            all |= right.value;
        }

        ALL = all;
    }

    private final int value;

    GuildRight(int value) {
        this.value = value;
    }

    /**
     * The bit value of the right
     */
    public int value() {
        return value;
    }

    /**
     * Check if the right is present on the given bit set
     * Note: this method does not handle the boss right
     *
     * @param rights The rights bit set
     */
    public boolean in(int rights) {
        return (rights & value) == value;
    }
}
