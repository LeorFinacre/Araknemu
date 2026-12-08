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

package fr.quatrevieux.araknemu.game.player.store;

import fr.quatrevieux.araknemu.data.living.entity.player.PlayerStoreItem;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerStoreItemRepository;
import fr.quatrevieux.araknemu.game.item.ItemService;

/**
 * Load the players stores
 */
public final class PlayerStoreService {
    private final PlayerStoreItemRepository repository;
    private final ItemService itemService;

    public PlayerStoreService(PlayerStoreItemRepository repository, ItemService itemService) {
        this.repository = repository;
        this.itemService = itemService;
    }

    /**
     * Load the store of the player
     *
     * @param playerId The owner of the store
     */
    public PlayerStore load(int playerId) {
        final PlayerStore store = new PlayerStore(playerId, repository);

        for (PlayerStoreItem entity : repository.byPlayer(playerId)) {
            store.load(entity, itemService.retrieve(entity.itemTemplateId(), entity.effects()));
        }

        return store;
    }
}
