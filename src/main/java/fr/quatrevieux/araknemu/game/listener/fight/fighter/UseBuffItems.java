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

package fr.quatrevieux.araknemu.game.listener.fight.fighter;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.event.FightLeaved;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.inventory.slot.BuffSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import org.checkerframework.common.value.qual.IntRange;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;

/**
 * Decrease the remaining fights of the buff items (boost food, blessings and curses) of the player at the end of the fight
 * The item is destroyed when its remaining fights reaches 0
 *
 * Like the breakable weapons, the counter is decreased when the fight is finished, or when the player has left the fight with a penalty
 */
public final class UseBuffItems implements EventsSubscriber {
    private final PlayerFighter fighter;
    private final ItemService service;

    public UseBuffItems(PlayerFighter fighter, ItemService service) {
        this.fighter = fighter;
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] { new OnFinish(), new OnLeave() };
    }

    private void use() {
        final PlayerInventory inventory = fighter.player().inventory();
        final List<InventoryEntry> entries = new ArrayList<>();

        for (@IntRange(from = 0, to = InventorySlots.SLOT_MAX) int slotId : BuffSlot.SLOT_IDS) {
            final Optional<InventoryEntry> entry = inventory.bySlot(slotId);

            entry.ifPresent(entries::add);
        }

        for (InventoryEntry entry : entries) {
            if (entry.item() instanceof BuffItem buff) {
                final OptionalInt remaining = buff.remainingFights();

                if (remaining.isPresent()) {
                    decrease(inventory, entry, remaining.getAsInt() - 1);
                }
            }
        }
    }

    private void decrease(PlayerInventory inventory, InventoryEntry entry, int remaining) {
        if (remaining <= 0) {
            inventory.delete(entry.id());
            return;
        }

        final List<ItemTemplateEffectEntry> effects = entry.effects().stream()
            .map(effect -> effect.effect() == Effect.REMAINING_TURNS ? BuffItem.remainingFightsEffect(remaining) : effect)
            .collect(Collectors.toList())
        ;

        entry.replace(service.retrieve(entry.templateId(), effects));
    }

    public final class OnFinish implements Listener<FightFinished> {
        @Override
        public void on(FightFinished event) {
            use();
        }

        @Override
        public Class<FightFinished> event() {
            return FightFinished.class;
        }
    }

    public final class OnLeave implements Listener<FightLeaved> {
        @Override
        public void on(FightLeaved event) {
            // Leaving without reward means that the fight has not started, or has been cancelled
            if (event.reward().isPresent()) {
                use();
            }
        }

        @Override
        public Class<FightLeaved> event() {
            return FightLeaved.class;
        }
    }
}
