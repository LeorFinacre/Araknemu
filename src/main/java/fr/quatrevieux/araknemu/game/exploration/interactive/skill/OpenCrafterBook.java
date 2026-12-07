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
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.job.craft.CrafterBookDialog;

/**
 * Read the craftsmen book
 */
public final class OpenCrafterBook extends AbstractInstantSkill {
    public static final int SKILL_ID = 170;

    private final CraftPublicModeService service;

    public OpenCrafterBook(CraftPublicModeService service) {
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

        player.interactions().start(new CrafterBookDialog(player, service.book()));

        return true;
    }
}
