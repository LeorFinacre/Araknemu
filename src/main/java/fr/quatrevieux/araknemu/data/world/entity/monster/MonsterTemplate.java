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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.data.world.entity.monster;

import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.Characteristics;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Map;

/**
 * Template for monster
 * Store characteristics for create real monsters
 */
public final class MonsterTemplate {
    /**
     * The race of the archmonsters
     */
    public static final int ARCHMONSTER_RACE = 78;

    /**
     * The race of the wanted monsters (like Fouduglen)
     */
    public static final int WANTED_RACE = 32;

    private final int id;
    private final String name;
    private final int gfxId;
    private final Colors colors;
    private final String ai;
    private final Grade[] grades;
    private final int[] aggressionDistances;
    private final int race;
    private final Alignment alignment;

    public MonsterTemplate(int id, String name, int gfxId, Colors colors, String ai, Grade[] grades, @NonNegative int aggressionDistance) {
        this(id, name, gfxId, colors, ai, grades, aggressionDistance, 0);
    }

    public MonsterTemplate(int id, String name, int gfxId, Colors colors, String ai, Grade[] grades, @NonNegative int aggressionDistance, int race) {
        this(id, name, gfxId, colors, ai, grades, aggressionDistance, race, Alignment.NONE);
    }

    public MonsterTemplate(int id, String name, int gfxId, Colors colors, String ai, Grade[] grades, @NonNegative int aggressionDistance, int race, Alignment alignment) {
        this(id, name, gfxId, colors, ai, grades, new int[] {aggressionDistance}, race, alignment);
    }

    /**
     * @param aggressionDistances The aggression distance of each grade. The last value is used by the next grades
     */
    public MonsterTemplate(int id, String name, int gfxId, Colors colors, String ai, Grade[] grades, int[] aggressionDistances, int race, Alignment alignment) {
        this.alignment = alignment;
        this.race = race;
        this.id = id;
        this.name = name;
        this.gfxId = gfxId;
        this.colors = colors;
        this.ai = ai;
        this.grades = grades;
        this.aggressionDistances = aggressionDistances.length > 0 ? aggressionDistances : new int[] {0};
    }

    /**
     * The monster template id (primary key)
     * The value corresponds with `monsters_xx.swf` file, into variable M[id]
     */
    public int id() {
        return id;
    }

    /**
     * The monster name
     * Not used : this is a human readable comment
     */
    public String name() {
        return name;
    }

    /**
     * The monster sprite
     * Must corresponds with file sprites/[id].swf
     */
    public int gfxId() {
        return gfxId;
    }

    /**
     * The monster sprite colors
     */
    public Colors colors() {
        return colors;
    }

    /**
     * The monster AI type to use on fight
     *
     * This value is case-insensitive (prefer uppercase), with at most 12 characters,
     * and must not be empty.
     */
    public String ai() {
        return ai;
    }

    /**
     * List of available grades (level, characteristics, spells...)
     */
    @Pure
    public Grade[] grades() {
        return grades;
    }

    /**
     * The distance, in cells, from which the monster attacks the players
     * A value of 0 means that the monster is not aggressive
     *
     * @return The aggression distance of the first grade
     * @see MonsterTemplate#aggressionDistance(int) For the distance of a given grade
     */
    public @NonNegative int aggressionDistance() {
        return aggressionDistance(0);
    }

    /**
     * The distance, in cells, from which the monster of the given grade attacks the players
     * The distance can change with the grade (ex: the militiamen of Bonta attack from 4 cells at level 20, and from 8 cells at level 100)
     *
     * @param grade The grade index, starting at 0
     *
     * @return The distance. 0 if the monster is not aggressive
     */
    public @NonNegative int aggressionDistance(@NonNegative int grade) {
        final int[] distances = aggressionDistances;

        if (grade < distances.length) {
            return Math.max(0, distances[grade]);
        }

        // The last distance is used by the next grades
        return distances.length > 0 ? Math.max(0, distances[distances.length - 1]) : 0;
    }

    /**
     * The race of the monster
     * The value corresponds with `monsters_xx.swf` file, into variable M[id].b
     */
    public int race() {
        return race;
    }

    /**
     * The alignment of the monster, like the guards of the cities and of the conquest villages
     * An aligned monster only attacks the players of the enemy alignment
     * The value corresponds with `monsters_xx.swf` file, into variable M[id].a
     */
    public Alignment alignment() {
        return alignment;
    }

    /**
     * Check if the monster is an archmonster
     * Only one archmonster of each species can be alive on the server
     */
    public boolean archmonster() {
        return race == ARCHMONSTER_RACE;
    }

    /**
     * Check if only one monster of this template can be alive on the server : archmonsters and wanted monsters
     */
    public boolean unique() {
        return archmonster() || race == WANTED_RACE;
    }

    public static final class Grade {
        private final @Positive int level;
        private final @Positive int life;
        private final int initiative;
        private final Characteristics characteristics;
        private final Map<Integer, @Positive Integer> spells;

        public Grade(@Positive int level, @Positive int life, int initiative, Characteristics characteristics, Map<Integer, @Positive Integer> spells) {
            this.level = level;
            this.life = life;
            this.initiative = initiative;
            this.characteristics = characteristics;
            this.spells = spells;
        }

        /**
         * The monster level
         * Will be displayed on the sprite (information for the player), but has no more effects
         */
        public @Positive int level() {
            return level;
        }

        /**
         * The monster max life
         */
        public @Positive int life() {
            return life;
        }

        /**
         * The monster initiative
         * Unlike characters, only this value is considered for initiative (i.e. not changed by other stats, or life)
         */
        public int initiative() {
            return initiative;
        }

        /**
         * Get the monster characteristics (including resistances, action and movement points)
         */
        public Characteristics characteristics() {
            return characteristics;
        }

        /**
         * Get the monster spells
         * The response is a map with spell id as key and spell level as value
         */
        public Map<Integer, @Positive Integer> spells() {
            return spells;
        }
    }
}
