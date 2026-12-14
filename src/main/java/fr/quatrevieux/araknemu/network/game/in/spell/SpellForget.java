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

package fr.quatrevieux.araknemu.network.game.in.spell;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import fr.quatrevieux.araknemu.util.ParseUtils;
import org.checkerframework.checker.index.qual.GTENegativeOne;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Choose the spell to forget on the spell forget dialog
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Spells.as#L27
 */
public final class SpellForget implements Packet {
    private final @GTENegativeOne int spellId;

    public SpellForget(@GTENegativeOne int spellId) {
        this.spellId = spellId;
    }

    /**
     * The spell to forget, or -1 if the dialog is cancelled
     */
    public @GTENegativeOne int spellId() {
        return spellId;
    }

    /**
     * Does the dialog is cancelled ?
     */
    public boolean cancelled() {
        return spellId == -1;
    }

    public static final class Parser implements SinglePacketParser<SpellForget> {
        @Override
        public SpellForget parse(String input) throws ParsePacketException {
            return new SpellForget(ParseUtils.parseNonNegativeOrNegativeOneInt(input));
        }

        @Override
        public @MinLen(2) String code() {
            return "SF";
        }
    }
}
