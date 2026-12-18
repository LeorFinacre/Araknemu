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

package fr.quatrevieux.araknemu.data.world.entity.fight;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.dataflow.qual.Pure;

/**
 * Template of a fight challenge
 * The name and the description are given by the client lang file "fightChallenge"
 */
public final class ChallengeTemplate {
    /**
     * The challenge needs several enemies
     */
    public static final int SEVERAL_ENEMIES = 1;

    /**
     * The challenge needs several allies
     */
    public static final int SEVERAL_ALLIES = 2;

    /**
     * The challenge needs characters of both genders
     */
    public static final int BOTH_GENDERS = 4;

    /**
     * The challenge needs an even number of enemies
     */
    public static final int EVEN_ENEMIES = 8;

    /**
     * The challenge needs at least as many enemies as allies
     */
    public static final int MORE_ENEMIES = 16;

    private final @NonNegative int id;
    private final String name;
    private final @NonNegative int experienceBonus;
    private final @NonNegative int dropBonus;
    private final @NonNegative int bonusPerMonster;
    private final int conditions;

    public ChallengeTemplate(@NonNegative int id, String name, @NonNegative int experienceBonus, @NonNegative int dropBonus, @NonNegative int bonusPerMonster, int conditions) {
        this.id = id;
        this.name = name;
        this.experienceBonus = experienceBonus;
        this.dropBonus = dropBonus;
        this.bonusPerMonster = bonusPerMonster;
        this.conditions = conditions;
    }

    /**
     * The challenge id, as given by the client lang
     */
    @Pure
    public @NonNegative int id() {
        return id;
    }

    /**
     * The challenge name. Used only for documentation purpose
     */
    @Pure
    public String name() {
        return name;
    }

    /**
     * The experience bonus, in percent, given when the challenge succeed
     */
    @Pure
    public @NonNegative int experienceBonus() {
        return experienceBonus;
    }

    /**
     * The drop bonus, in percent, given when the challenge succeed
     */
    @Pure
    public @NonNegative int dropBonus() {
        return dropBonus;
    }

    /**
     * Bonus, in percent, added to the experience and drop bonuses for each enemy of the fight
     */
    @Pure
    public @NonNegative int bonusPerMonster() {
        return bonusPerMonster;
    }

    /**
     * The fight conditions needed by the challenge, as bit mask
     *
     * @see #SEVERAL_ENEMIES
     * @see #SEVERAL_ALLIES
     * @see #BOTH_GENDERS
     * @see #EVEN_ENEMIES
     * @see #MORE_ENEMIES
     */
    @Pure
    public int conditions() {
        return conditions;
    }

    /**
     * Check if the challenge needs the given condition
     *
     * @param condition The condition flag
     */
    @Pure
    public boolean needs(int condition) {
        return (conditions & condition) == condition;
    }
}
