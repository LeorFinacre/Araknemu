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

package fr.quatrevieux.araknemu.network.game.out.spell;

import fr.arakne.utils.encoding.Base64;
import fr.quatrevieux.araknemu.game.spell.Spell;

/**
 * Send the spells of an incarnation, in the order of the spell bar
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Spells.as#L43
 */
public final class IncarnationSpellList {
    private final fr.quatrevieux.araknemu.game.player.incarnation.IncarnationSpellList spells;

    public IncarnationSpellList(fr.quatrevieux.araknemu.game.player.incarnation.IncarnationSpellList spells) {
        this.spells = spells;
    }

    @Override
    @SuppressWarnings("argument") // The position is between 1 and 20
    public String toString() {
        final StringBuilder sb = new StringBuilder("SL");
        int position = 0;

        for (Spell spell : spells) {
            if (position > 0) {
                sb.append(';');
            }

            ++position;
            sb.append(spell.id()).append('~').append(spell.level()).append('~').append(Base64.chr(position));
        }

        return sb.toString();
    }
}
