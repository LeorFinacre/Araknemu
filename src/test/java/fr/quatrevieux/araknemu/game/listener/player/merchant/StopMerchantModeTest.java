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

package fr.quatrevieux.araknemu.game.listener.player.merchant;

import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.data.living.repository.player.MerchantRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.merchant.MerchantService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class StopMerchantModeTest extends GameBaseCase {
    @Test
    void onGameJoined() throws Exception {
        dataSet.pushItemTemplates();
        ExplorationPlayer player = explorationPlayer();
        MerchantService service = container.get(MerchantService.class);

        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 3, 1000);
        service.start(player);

        StopMerchantMode listener = new StopMerchantMode(service, player.player());

        assertEquals(GameJoined.class, listener.event());

        listener.on(new GameJoined());

        assertNull(service.get(player.id()));
        assertFalse(container.get(MerchantRepository.class).has(new Merchant(player.id())));

        // The store is kept
        assertEquals(1, container.get(PlayerStoreService.class).load(player.id()).size());
    }
}
