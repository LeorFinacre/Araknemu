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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.object;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import fr.quatrevieux.araknemu.util.Splitter;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Give an item to the player
 *
 * Arguments: [item template id],[quantity]
 * The quantity is optional, and default to 1
 */
public final class AddObject implements Action {
    private final ItemService service;
    private final int itemId;
    private final @Positive int quantity;

    public AddObject(ItemService service, int itemId, @Positive int quantity) {
        this.service = service;
        this.itemId = itemId;
        this.quantity = quantity;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return true;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        player.inventory().add(service.create(itemId), quantity);
        player.send(ItemInformation.obtained(quantity, itemId));
    }

    public static final class Factory implements ActionFactory {
        private final ItemService service;

        public Factory(ItemService service) {
            this.service = service;
        }

        @Override
        public String type() {
            return "ADD_OBJECT";
        }

        @Override
        public Action create(ResponseAction entity) {
            final Splitter splitter = new Splitter(entity.arguments(), ',');

            return new AddObject(service, splitter.nextInt(), splitter.nextPositiveIntOrDefault(1));
        }
    }
}
