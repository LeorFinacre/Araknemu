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

package fr.quatrevieux.araknemu.game.player.incarnation;

import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.checkerframework.checker.index.qual.Positive;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The spells of an incarnation, all of the same level
 * The order of the list is the order of the spell bar
 */
public final class IncarnationSpellList implements SpellList {
    private final Map<Integer, Spell> spells = new LinkedHashMap<>();

    public IncarnationSpellList(Incarnation incarnation, @Positive int spellLevel, SpellService service) {
        for (int spellId : incarnation.spells()) {
            spells.put(spellId, service.get(spellId).level(spellLevel));
        }
    }

    @Override
    public Spell get(int spellId) {
        final Spell spell = spells.get(spellId);

        if (spell == null) {
            throw new IllegalArgumentException("The spell " + spellId + " is not a spell of the incarnation");
        }

        return spell;
    }

    @Override
    public boolean has(int spellId) {
        return spells.containsKey(spellId);
    }

    @Override
    public Iterator<Spell> iterator() {
        return Collections.unmodifiableCollection(spells.values()).iterator();
    }
}
