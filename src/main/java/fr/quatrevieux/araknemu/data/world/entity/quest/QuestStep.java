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

package fr.quatrevieux.araknemu.data.world.entity.quest;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Map;

/**
 * A step of a quest : the objectives to validate, and the rewards given when all of them are validated
 * The step names and descriptions are stored in the client lang files
 */
public final class QuestStep {
    private final int id;
    private final int[] objectives;
    private final @NonNegative long experience;
    private final @NonNegative long kamas;
    private final Map<Integer, @Positive Integer> items;
    private final int[] emotes;
    private final int[] jobs;
    private final int[] spells;
    private final boolean sequential;

    public QuestStep(int id, int[] objectives, @NonNegative long experience, @NonNegative long kamas, Map<Integer, @Positive Integer> items, int[] emotes, int[] jobs, int[] spells, boolean sequential) {
        this.id = id;
        this.sequential = sequential;
        this.objectives = objectives;
        this.experience = experience;
        this.kamas = kamas;
        this.items = items;
        this.emotes = emotes;
        this.jobs = jobs;
        this.spells = spells;
    }

    public QuestStep(int id, int[] objectives, @NonNegative long experience, @NonNegative long kamas, Map<Integer, @Positive Integer> items, int[] emotes, int[] jobs, int[] spells) {
        this(id, objectives, experience, kamas, items, emotes, jobs, spells, false);
    }

    public int id() {
        return id;
    }

    /**
     * Check if the objectives must be validated in order : only the first objective not yet validated can be validated
     */
    public boolean sequential() {
        return sequential;
    }

    /**
     * The objectives ids of the step
     */
    public int[] objectives() {
        return objectives;
    }

    /**
     * The experience given to the player
     */
    public @NonNegative long experience() {
        return experience;
    }

    /**
     * The kamas given to the player
     */
    public @NonNegative long kamas() {
        return kamas;
    }

    /**
     * The items given to the player : the key is the item template id, and the value the quantity
     */
    public Map<Integer, @Positive Integer> items() {
        return items;
    }

    /**
     * The emotes learned by the player
     */
    public int[] emotes() {
        return emotes;
    }

    /**
     * The jobs learned by the player
     */
    public int[] jobs() {
        return jobs;
    }

    /**
     * The spells learned by the player
     */
    public int[] spells() {
        return spells;
    }
}
