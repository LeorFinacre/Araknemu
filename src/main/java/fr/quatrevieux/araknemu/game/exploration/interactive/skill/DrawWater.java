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

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;

/**
 * Draw water on a well
 * The player gains between 1 and 10 water, and the well is empty until its respawn
 */
public final class DrawWater implements Skill {
    public static final int SKILL_ID = 102;
    public static final int WATER_ITEM_ID = 311;
    public static final int MIN_QUANTITY = 1;
    public static final int MAX_QUANTITY = 10;

    private final ItemService itemService;
    private final RandomUtil random;

    public DrawWater(ItemService itemService, RandomUtil random) {
        this.itemService = itemService;
        this.random = random;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        return object.use(InteractiveObject.STATE_IN_USE);
    }

    @Override
    @SuppressWarnings("argument") // quantity is always positive
    public void end(ExplorationPlayer player, InteractiveObject object) {
        object.change(InteractiveObject.STATE_USED, false);
        object.respawn(InteractiveObject.STATE_RESPAWNING);

        final int quantity = random.rand(MIN_QUANTITY, MAX_QUANTITY);

        try {
            player.inventory().add(itemService.create(WATER_ITEM_ID), quantity);
        } catch (InventoryException e) {
            return;
        }

        player.send(new QuantityGained(player.id(), quantity));
    }

    @Override
    public void cancel(ExplorationPlayer player, InteractiveObject object) {
        object.reset(InteractiveObject.STATE_AVAILABLE);
    }
}
