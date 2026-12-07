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

package fr.quatrevieux.araknemu.game.exploration.house;

/**
 * Rights given to the guild which shares a house
 * The rights are stored as a bit set
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/datacenter/House.as
 */
public final class GuildHouseRight {
    /**
     * The house is displayed on the guild houses list
     */
    public static final int VISIBLE_GUILD_BRIEF = 1;

    /**
     * The guild emblem is displayed on the door for the guild members
     */
    public static final int DOORSIGN_GUILD = 2;

    /**
     * The guild emblem is displayed on the door for the other players
     */
    public static final int DOORSIGN_OTHERS = 4;

    /**
     * The guild members can enter the house without the code
     */
    public static final int ALLOW_DOOR_GUILD = 8;

    /**
     * The players who are not member of the guild cannot enter the house
     */
    public static final int FORBID_DOOR_OTHERS = 16;

    /**
     * The guild members can open the chests without the code
     */
    public static final int ALLOW_CHESTS_GUILD = 32;

    /**
     * The players who are not member of the guild cannot open the chests
     */
    public static final int FORBID_CHESTS_OTHERS = 64;

    /**
     * The guild members can teleport into the house, using a guild hearth potion
     */
    public static final int TELEPORT = 128;

    /**
     * The guild members can rest into the house (faster energy recovery)
     */
    public static final int RESPAWN = 256;

    /**
     * All the rights
     */
    public static final int ALL = 511;

    private GuildHouseRight() {
        // Constants class
    }
}
