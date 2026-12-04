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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action;

import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.Item;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Map;

/**
 * Add already existing items (i.e. items with their own effects) to the player inventory
 * Unlike {@link AddItems}, the items are not generated from their template
 *
 * Used to give the loot of a defeated tax collector
 */
public final class AddLootedItems implements DropRewardAction {
    private final Map<Item, @Positive Integer> items;
    private final Logger logger;

    public AddLootedItems(Map<Item, @Positive Integer> items, Logger logger) {
        this.items = items;
        this.logger = logger;
    }

    @Override
    public void apply(DropReward reward, Fighter fighter) {
        fighter.apply(new FighterOperation() {
            @Override
            public void onPlayer(PlayerFighter fighter) {
                items.forEach((item, quantity) -> {
                    try {
                        fighter.player().inventory().add(item, quantity);
                    } catch (Exception e) {
                        logger.error("Failed to add looted item " + item.template().id(), e);
                    }
                });
            }
        });
    }
}
