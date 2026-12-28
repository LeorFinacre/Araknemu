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
 * Change the skin of a living item (Obvijevan)
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Items.as#L43
 */
public final class LivingItemSkinRequest implements Packet {
    private final int id;
    private final @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position;
    private final int skin;

    public LivingItemSkinRequest(int id, @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position, int skin) {
        this.id = id;
        this.position = position;
        this.skin = skin;
    }

    public int id() {
        return id;
    }

    public @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position() {
        return position;
    }

    public int skin() {
        return skin;
    }

    public static final class Parser implements SinglePacketParser<LivingItemSkinRequest> {
        @Override
        public LivingItemSkinRequest parse(String input) throws ParsePacketException {
            final PacketTokenizer tokenizer = tokenize(input, '|');

            return new LivingItemSkinRequest(
                tokenizer.nextInt(),
                checkValidPosition(tokenizer.nextNonNegativeOrNegativeOneInt()),
                tokenizer.nextInt()
            );
        }

        @Override
        public @MinLen(2) String code() {
            return "Os";
        }

        private @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int checkValidPosition(@GTENegativeOne int position) {
            if (position > InventorySlots.SLOT_MAX) {
                throw new ParsePacketException(code(), "Invalid object position " + position);
            }

            return position;
        }
    }
}
