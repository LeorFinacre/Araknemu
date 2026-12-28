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

package fr.quatrevieux.araknemu.network.game.in.object;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.PacketTokenizer;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import org.checkerframework.checker.index.qual.GTENegativeOne;
import org.checkerframework.common.value.qual.IntRange;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Feed the living item (Obvijevan) associated to an item
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Items.as#L47
 */
public final class LivingItemFeedRequest implements Packet {
    private final int id;
    private final @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position;
    private final int food;

    public LivingItemFeedRequest(int id, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position, int food) {
        this.id = id;
        this.position = position;
        this.food = food;
    }

    public int id() {
        return id;
    }

    public @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position() {
        return position;
    }

    public int food() {
        return food;
    }

    public static final class Parser implements SinglePacketParser<LivingItemFeedRequest> {
        @Override
        public LivingItemFeedRequest parse(String input) throws ParsePacketException {
            final PacketTokenizer tokenizer = tokenize(input, '|');

            return new LivingItemFeedRequest(
                tokenizer.nextInt(),
                checkValidPosition(tokenizer.nextNonNegativeOrNegativeOneInt()),
                tokenizer.nextInt()
            );
        }

        @Override
        public @MinLen(2) String code() {
            return "Of";
        }

        private @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int checkValidPosition(@GTENegativeOne int position) {
            if (position > InventorySlots.SLOT_MAX) {
                throw new ParsePacketException(code(), "Invalid object position " + position);
            }

            return position;
        }
    }
}
