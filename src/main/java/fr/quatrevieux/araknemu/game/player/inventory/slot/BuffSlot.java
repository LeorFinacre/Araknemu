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

package fr.quatrevieux.araknemu.game.player.inventory.slot;

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.inventory.ItemStorage;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.item.type.BuffItem;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.event.BuffChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.constraint.ItemClassConstraint;
import fr.quatrevieux.araknemu.game.player.inventory.slot.constraint.ItemTypeConstraint;
import fr.quatrevieux.araknemu.game.player.inventory.slot.constraint.SingleItemConstraint;
import fr.quatrevieux.araknemu.game.player.inventory.slot.constraint.SlotConstraint;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.value.qual.IntRange;

import java.util.Optional;

/**
 * Slot of the "Buff" panel of the client, which contains the boost food, the blessings and the curses
 * The slot ids are defined by the client (key "I.ss" of the items lang file)
 */
public final class BuffSlot implements InventorySlot {
    public static final int BOOST = 21;
    public static final @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] BLESSINGS = new int[] {22, 23};
    public static final @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] CURSES = new int[] {24, 25};
    private static final @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] BOOSTS = new int[] {BOOST};
    private static final @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] NONE = new int[0];

    /**
     * All the buff slot ids
     */
    public static final @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] SLOT_IDS = new int[] {BOOST, 22, 23, 24, 25};

    private final Dispatcher dispatcher;
    private final InventorySlot slot;

    public BuffSlot(Dispatcher dispatcher, ItemStorage<InventoryEntry> storage, @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int id, SuperType type) {
        this.dispatcher = dispatcher;
        this.slot = new SimpleSlot(
            id,
            new SlotConstraint[] {
                new SingleItemConstraint(),
                new ItemClassConstraint(BuffItem.class),
                new ItemTypeConstraint(type),
            },
            storage
        );
    }

    @Override
    public @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int id() {
        return slot.id();
    }

    @Override
    public Optional<InventoryEntry> entry() {
        return slot.entry();
    }

    @Override
    public void check(Item item, int quantity) throws InventoryException {
        slot.check(item, quantity);
    }

    @Override
    public InventoryEntry set(InventoryEntry entry) throws InventoryException {
        final InventoryEntry newEntry = slot.set(entry);

        dispatcher.dispatch(new BuffChanged(newEntry, id(), true));

        return newEntry;
    }

    @Override
    public InventoryEntry set(Item item, @Positive int quantity) throws InventoryException {
        final InventoryEntry entry = slot.set(item, quantity);

        dispatcher.dispatch(new BuffChanged(entry, id(), true));

        return entry;
    }

    @Override
    public void unset() {
        entry().ifPresent(entry -> {
            slot.unset();
            dispatcher.dispatch(new BuffChanged(entry, id(), false));
        });
    }

    @Override
    public void uncheckedSet(@Nullable InventoryEntry entry) {
        slot.uncheckedSet(entry);
    }

    @Override
    public Optional<BuffItem> buff() {
        return entry().map(InventoryEntry::item).map(BuffItem.class::cast);
    }

    /**
     * Get the slot ids which can contain an item of the given super type
     *
     * @return The slot ids, or an empty array if the super type is not a buff. The returned array must not be modified.
     */
    public static @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int[] slotIds(SuperType type) {
        switch (type) {
            case BOOST:
                return BOOSTS;

            case BLESSING:
                return BLESSINGS;

            case CURSE:
                return CURSES;

            default:
                return NONE;
        }
    }
}
