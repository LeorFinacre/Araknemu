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
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;

/**
 * Skill "Ramasser" of the objects which are not a resource of a job (like the pile of potatoes of the Bontarian militia kitchen)
 * Like {@link OpenChest} for a chest of no house, the skill performs the action of the map trigger of the object cell
 * (i.e. {@link fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.quest.FindQuestItem} to give quest items)
 *
 * Without trigger on the cell, the skill does nothing
 */
public final class PickUp extends AbstractInstantSkill {
    public static final int SKILL_ID = 42;

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final ExplorationMapCell cell = object.cell();

        if (!(cell instanceof TriggerCell) || player.interactions().busy()) {
            return false;
        }

        ((TriggerCell) cell).onStop(player);

        return true;
    }
}
