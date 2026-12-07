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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * List of the houses shared with the guild
 *
 * Format : gIH+[house 1]|[house 2]...
 * With house : [id];[owner pseudo];[x],[y];[skill 1],[skill 2]...;[rights]
 *
 * The skills are the actions and jobs which can be practiced inside the house, thanks to its furniture
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L490
 */
public final class GuildHouses {
    private final Collection<Entry> houses;

    public GuildHouses(Collection<Entry> houses) {
        this.houses = houses;
    }

    @Override
    public String toString() {
        return "gIH+" + houses.stream().map(Entry::toString).collect(Collectors.joining("|"));
    }

    /**
     * A house of the list
     */
    public static final class Entry {
        private final GameHouse house;
        private final Geolocation location;
        private final Collection<Integer> skills;

        /**
         * @param house The house
         * @param location The position of the house door on the world map
         * @param skills The skills which can be used inside the house
         */
        public Entry(GameHouse house, Geolocation location, Collection<Integer> skills) {
            this.house = house;
            this.location = location;
            this.skills = skills;
        }

        @Override
        public String toString() {
            return house.id() + ";" + house.ownerPseudo() + ";" + location.x() + "," + location.y() + ";"
                + (skills.isEmpty() ? "0" : skills.stream().map(String::valueOf).collect(Collectors.joining(","))) + ";"
                + house.guildRights()
            ;
        }
    }
}
