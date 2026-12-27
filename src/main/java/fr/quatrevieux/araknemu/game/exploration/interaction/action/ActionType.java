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

package fr.quatrevieux.araknemu.game.exploration.interaction.action;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Enum for all game actions
 */
public enum ActionType {
    NONE(0),
    MOVE(1),
    CHANGE_MAP(2),
    CHANGE_POSITION(4),
    FIREWORK(228),
    USE_INTERACTIVE_OBJECT(500),
    MARRIAGE_ASK(617),
    MARRIAGE_ACCEPT(618),
    MARRIAGE_REFUSE(619),
    INTERACTIVE_OBJECT_ACTION(501),
    USE_PRISM(512),
    CHALLENGE(900),
    ACCEPT_CHALLENGE(901),
    REFUSE_CHALLENGE(902),
    JOIN_FIGHT(903),
    AGGRESS(906),
    ATTACK_TAX_COLLECTOR(909),
    ATTACK_PRISM(912);

    private static final Map<Integer, ActionType> actionsById = new HashMap<>();

    private final int id;

    static {
        for (ActionType actionType : values()) {
            actionsById.put(actionType.id, actionType);
        }
    }

    ActionType(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    /**
     * Get an action by id
     */
    public static ActionType byId(int id) {
        final ActionType type = actionsById.get(id);

        if (type == null) {
            throw new NoSuchElementException("Action " + id + " is not found");
        }

        return type;
    }
}
