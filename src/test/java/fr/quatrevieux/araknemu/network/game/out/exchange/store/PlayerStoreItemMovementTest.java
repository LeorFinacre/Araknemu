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

package fr.quatrevieux.araknemu.network.game.out.exchange.store;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStore;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerStoreItemMovementTest extends GameBaseCase {
    @Test
    void updated() throws Exception {
        dataSet.pushItemTemplates();

        PlayerStore store = container.get(PlayerStoreService.class).load(1);

        assertEquals("EiK+1|5|40|64#1#7#0#1d7+0|100", PlayerStoreItemMovement.updated(store.add(container.get(ItemService.class).create(40), 5, 100)).toString());
    }

    @Test
    void removed() {
        assertEquals("EiK-3", PlayerStoreItemMovement.removed(3).toString());
    }
}
