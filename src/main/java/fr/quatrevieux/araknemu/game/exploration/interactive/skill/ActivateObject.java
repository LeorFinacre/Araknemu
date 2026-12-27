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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.MapTriggerService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.InteractiveObjectCellAction;

/**
 * Activate an object (i.e. a lever) : perform the actions of the object cell
 * The actions are defined as map triggers on the object cell (see {@link InteractiveObjectCellAction})
 */
public final class ActivateObject extends AbstractInstantSkill {
    public static final int SKILL_ID = 179;

    private final MapTriggerService service;

    public ActivateObject(MapTriggerService service) {
        this.service = service;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        if (player.interactions().busy()) {
            return false;
        }

        boolean performed = false;

        for (CellAction action : service.forMap(object.map())) {
            if (action instanceof InteractiveObjectCellAction && action.cell() == object.cell().id()) {
                action.perform(player);
                performed = true;
            }
        }

        return performed;
    }
}
