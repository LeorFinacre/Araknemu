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
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.ChestCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;

/**
 * Open a house chest
 * If the chest is locked, and the player is not the house owner, the code is asked
 * If the chest does not belong to a house, the action of its cell is performed (like finding a quest item)
 */
public final class OpenChest extends AbstractInstantSkill {
    public static final int SKILL_ID = 104;

    private final ChestService service;

    public OpenChest(ChestService service) {
        this.service = service;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameChest chest = service.get(object.map().id(), object.cell().id());

        if (chest == null) {
            return performCellAction(player, object.cell());
        }

        final GameHouse house = chest.house();

        if ((house != null && !house.owned()) || player.interactions().busy() || service.forbidden(chest, player)) {
            return false;
        }

        if (service.canOpenWithoutCode(chest, player)) {
            return service.open(chest, player);
        }

        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.UNLOCK));

        return true;
    }

    private static boolean performCellAction(ExplorationPlayer player, ExplorationMapCell cell) {
        if (!(cell instanceof TriggerCell) || player.interactions().busy()) {
            return false;
        }

        ((TriggerCell) cell).onStop(player);

        return true;
    }
}
