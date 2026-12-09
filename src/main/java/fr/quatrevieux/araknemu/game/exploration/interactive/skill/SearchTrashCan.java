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
import fr.quatrevieux.araknemu.game.exploration.house.chest.ChestService;
import fr.quatrevieux.araknemu.game.exploration.house.chest.GameChest;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;

/**
 * Search a trash can : open its storage, shared by all the players
 * A trash can is a public chest (without house), which can be used by only one player at a time
 */
public final class SearchTrashCan extends AbstractInstantSkill {
    public static final int SKILL_ID = 153;

    private final ChestService service;

    public SearchTrashCan(ChestService service) {
        this.service = service;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameChest chest = service.get(object.map().id(), object.cell().id());

        if (chest == null || !chest.isPublic() || player.interactions().busy()) {
            return false;
        }

        return service.open(chest, player);
    }
}
