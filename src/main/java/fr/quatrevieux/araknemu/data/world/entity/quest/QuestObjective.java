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

/**
 * An objective of a quest step
 * The objective texts are built by the client from its type and its parameters
 */
public final class QuestObjective {
    /**
     * Free objective, validated by a script or an action
     */
    public static final int FREE = 0;

    /**
     * Go to see a NPC. Parameters : npc template
     */
    public static final int TALK = 1;

    /**
     * Show an item to a NPC. Parameters : npc template, item template, quantity
     */
    public static final int SHOW_ITEM = 2;

    /**
     * Bring items to a NPC. Parameters : npc template, item template, quantity
     */
    public static final int BRING_ITEM = 3;

    /**
     * Discover a map. Parameters : map id
     */
    public static final int DISCOVER_MAP = 4;

    /**
     * Discover a sub area. Parameters : sub area id
     */
    public static final int DISCOVER_AREA = 5;

    /**
     * Defeat monsters in a single fight. Parameters : monster template, quantity
     */
    public static final int KILL_MONSTERS_IN_FIGHT = 6;

    /**
     * Go back to see a NPC, once all the other objectives of the step are validated. Parameters : npc template
     */
    public static final int TALK_AGAIN = 9;

    /**
     * Bring the souls of a monster, captured into full soul stones, to a NPC. Parameters : npc template, monster template, quantity
     */
    public static final int BRING_SOUL = 12;

    /**
     * Fight monsters, whether the fight is won or lost. Parameters : monster template, quantity
     * This type exists only on the server : the client uses the objective type of its lang files
     */
    public static final int FIGHT_MONSTERS = 100;

    private final int id;
    private final int type;
    private final String[] parameters;
    private final String condition;

    public QuestObjective(int id, int type, String[] parameters, String condition) {
        this.id = id;
        this.type = type;
        this.parameters = parameters;
        this.condition = condition;
    }

    public QuestObjective(int id, int type, String[] parameters) {
        this(id, type, parameters, "");
    }

    public int id() {
        return id;
    }

    /**
     * The objective type, like {@link QuestObjective#TALK}
     */
    public int type() {
        return type;
    }

    /**
     * The raw objective parameters (npc, item, monster, quantity...), depending on the type
     */
    public String[] parameters() {
        return parameters;
    }

    /**
     * The condition the player must satisfy for the objective to be part of its quest step, like the player race
     * An empty condition is always satisfied
     *
     * @see fr.quatrevieux.araknemu.game.condition.ConditionParser
     */
    public String condition() {
        return condition;
    }
}
