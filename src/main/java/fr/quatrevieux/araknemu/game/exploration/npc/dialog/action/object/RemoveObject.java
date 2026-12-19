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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.object;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import fr.quatrevieux.araknemu.util.Splitter;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.index.qual.Positive;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Remove the object from inventory, and inform the player of the lost quantity
 *
 * Arguments : [itemId],[quantity],[required]
 *
 * With :
 * - itemId   : The item template id to remove {@link fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate#id()}
 * - quantity : The required quantity (default value is 1)
 * - required : Does the item is needed to get the response ?
 *              If set to 1 (or not given) the quantity of the item is checked before display the response
 *              If set to 0, the response is always displayed
 *
 * Several items can be removed by the same response, separated by a semicolon : [itemId],[quantity];[itemId],[quantity]
 * The response is displayed only if all the required items are present
 */
public final class RemoveObject implements Action {
    private final int itemId;
    private final @Positive int quantity;
    private final boolean required;

    public RemoveObject(int itemId, @Positive int quantity, boolean required) {
        this.itemId = itemId;
        this.quantity = quantity;
        this.required = required;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        if (!required) {
            return true;
        }

        if (quantity == 1) {
            return player.player().inventory()
                .stream()
                .anyMatch(entry -> entry.item().template().id() == itemId)
            ;
        }

        return player.player().inventory()
            .stream()
            .filter(entry -> entry.item().template().id() == itemId)
            .mapToInt(InventoryEntry::quantity)
            .sum() >= quantity
        ;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final Collection<InventoryEntry> entries = player.player().inventory()
            .stream()
            .filter(entry -> entry.item().template().id() == itemId)
            .collect(Collectors.toList())
        ;

        int currentQuantity = quantity;

        for (InventoryEntry entry : entries) {
            final int toRemove = Math.min(entry.quantity(), currentQuantity);

            // Should not occur: entry.quantity() is == 0 only temporary on entry deletion
            if (toRemove <= 0) {
                continue;
            }

            entry.remove(toRemove);
            currentQuantity -= toRemove;

            if (currentQuantity <= 0) {
                break;
            }
        }

        final int removed = quantity - currentQuantity;

        if (removed > 0) {
            player.send(ItemInformation.lost(removed, itemId));
        }
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "REM_OBJECT";
        }

        @Override
        public Action create(ResponseAction entity) {
            final String[] items = StringUtils.split(entity.arguments(), ';');

            if (items.length <= 1) {
                return parse(entity.arguments());
            }

            final List<RemoveObject> actions = new ArrayList<>();

            for (String item : items) {
                actions.add(parse(item));
            }

            return new Several(actions);
        }

        private static RemoveObject parse(String arguments) {
            final Splitter splitter = new Splitter(arguments.trim(), ',');

            return new RemoveObject(
                splitter.nextInt(),
                splitter.nextPositiveIntOrDefault(1),
                !splitter.hasNext() || "1".equals(splitter.nextPart())
            );
        }
    }

    /**
     * Remove several items with the same response
     */
    public static final class Several implements Action {
        private final List<RemoveObject> actions;

        public Several(List<RemoveObject> actions) {
            this.actions = actions;
        }

        @Override
        public boolean check(ExplorationPlayer player) {
            for (RemoveObject action : actions) {
                if (!action.check(player)) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public void apply(ExplorationPlayer player) {
            for (RemoveObject action : actions) {
                action.apply(player);
            }
        }
    }
}
