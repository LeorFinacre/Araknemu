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
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;

/**
 * Lock the house with a code, or unlock it
 * The code dialog is opened : the owner can enter a new code, or choose to not use a code to unlock the house
 * Only the owner can use this skill
 */
public final class LockHouse extends AbstractInstantSkill {
    public static final int LOCK = 81;
    public static final int UNLOCK = 100;

    private final int id;
    private final HouseService service;

    /**
     * @param id The skill id. Should be {@link LockHouse#LOCK} or {@link LockHouse#UNLOCK}
     * @param service The house service
     */
    public LockHouse(int id, HouseService service) {
        this.id = id;
        this.service = service;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameHouse house = service.byDoor(object.map().id(), object.cell().id());

        if (house == null || player.interactions().busy() || !house.ownedBy(player.account().id())) {
            return false;
        }

        player.interactions().start(new HouseCodeDialog(player, house, service, HouseCodeDialog.Mode.CHANGE));

        return true;
    }
}
