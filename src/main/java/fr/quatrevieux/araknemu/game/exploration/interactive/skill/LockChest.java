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

/**
 * Change the code of a house chest
 * The same dialog is used for lock (skill 105) and unlock (skill 106): the "no code" choice removes the lock
 * Only the house owner can change the code
 */
public final class LockChest extends AbstractInstantSkill {
    public static final int LOCK = 105;
    public static final int UNLOCK = 106;

    private final int id;
    private final ChestService service;

    public LockChest(int id, ChestService service) {
        this.id = id;
        this.service = service;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameChest chest = service.get(object.map().id(), object.cell().id());

        if (chest == null) {
            return false;
        }

        final GameHouse house = chest.house();

        if (house == null || !house.ownedBy(player.account().id()) || player.interactions().busy()) {
            return false;
        }

        player.interactions().start(new ChestCodeDialog(player, chest, service, HouseCodeDialog.Mode.CHANGE));

        return true;
    }
}
