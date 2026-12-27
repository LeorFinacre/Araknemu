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

package fr.quatrevieux.araknemu.game.item.gift;

import fr.quatrevieux.araknemu.data.world.entity.item.ItemGift;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemGiftRepository;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Open the gifts (ex: the "Cadeaux de Nowel") : the gift is replaced by an item drawn among its items
 * The items of the gifts are stored on the table ITEM_GIFT
 */
public final class GiftService {
    private final ItemGiftRepository repository;
    private final ItemService itemService;
    private final Random random;

    private @Nullable Map<Integer, List<ItemGift>> gifts;

    public GiftService(ItemGiftRepository repository, ItemService itemService, Random random) {
        this.repository = repository;
        this.itemService = itemService;
        this.random = random;
    }

    /**
     * Check if the item is a gift which can be opened
     *
     * @param itemTemplateId The item template id
     */
    public boolean isGift(int itemTemplateId) {
        return gifts().containsKey(itemTemplateId);
    }

    /**
     * Open the gift : an item is drawn and added to the inventory of the player, who is informed of the obtained item
     * The gift is not removed
     *
     * @param player The player
     * @param giftId The item template id of the gift
     *
     * @return The item template id of the obtained item, or -1 if the item is not a gift
     */
    public int open(ExplorationPlayer player, int giftId) {
        final ItemGift drawn = draw(gifts().getOrDefault(giftId, Collections.emptyList()));

        if (drawn == null) {
            return -1;
        }

        player.inventory().add(itemService.create(drawn.itemTemplateId()), 1);
        player.send(Information.itemObtained(1, drawn.itemTemplateId()));

        return drawn.itemTemplateId();
    }

    /**
     * Draw an item of the gift, the chance of each item being given by its weight
     */
    private @Nullable ItemGift draw(List<ItemGift> items) {
        int total = 0;

        for (ItemGift item : items) {
            total += item.weight();
        }

        if (total <= 0) {
            return null;
        }

        int value = random.nextInt(total);

        for (ItemGift item : items) {
            value -= item.weight();

            if (value < 0) {
                return item;
            }
        }

        return null;
    }

    private Map<Integer, List<ItemGift>> gifts() {
        Map<Integer, List<ItemGift>> gifts = this.gifts;

        if (gifts == null) {
            gifts = new HashMap<>();

            for (ItemGift item : repository.all()) {
                gifts.computeIfAbsent(item.giftId(), id -> new ArrayList<>()).add(item);
            }

            this.gifts = gifts;
        }

        return gifts;
    }
}
