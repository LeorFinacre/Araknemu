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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.group.generator;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.monster.Monster;

import java.util.List;

/**
 * Generate a monster list from a group data
 */
public interface MonsterListGenerator {
    /**
     * Generates the monsters list
     */
    public List<Monster> generate(MonsterGroupData data);

    /**
     * Generates the monsters list of a group spawned into a territory
     * By default, the alignment of the territory is ignored
     *
     * @param data The group data
     * @param territory The alignment of the subarea of the group (owner of the conquest village, or conqueror of the territory)
     */
    public default List<Monster> generate(MonsterGroupData data, Alignment territory) {
        return generate(data);
    }

    /**
     * Release the monsters of a group which has left the world without being captured (i.e. killed)
     * This method is used to make the archmonsters available again
     *
     * @param monsters The monsters of the group
     */
    public default void release(List<Monster> monsters) {
        // Do nothing by default
    }
}
