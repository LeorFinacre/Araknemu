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
     * Go back to see a NPC. Parameters : npc template
     */
    public static final int TALK_AGAIN = 9;

    private final int id;
    private final int type;
    private final String[] parameters;

    public QuestObjective(int id, int type, String[] parameters) {
        this.id = id;
        this.type = type;
        this.parameters = parameters;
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
}
