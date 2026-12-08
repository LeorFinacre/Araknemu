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

package fr.quatrevieux.araknemu.game.fight.fighter.taxcollector;

import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.SpellLevels;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.util.NullnessUtil;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Spells of a tax collector: the guild spells, with the level bought by the guild
 * Spells which are not bought (i.e. level 0) are not available
 */
public final class TaxCollectorSpellList implements SpellList {
    private final Map<Integer, Spell> spells;

    public TaxCollectorSpellList(Map<Integer, Spell> spells) {
        this.spells = spells;
    }

    @Override
    public Spell get(int spellId) {
        return NullnessUtil.castNonNull(spells.get(spellId));
    }

    @Override
    public boolean has(int spellId) {
        return spells.containsKey(spellId);
    }

    @Override
    public Iterator<Spell> iterator() {
        return spells.values().iterator();
    }

    /**
     * Create the spell list of the guild tax collectors
     *
     * @param guild The guild
     * @param service The spell service, used to load the spells
     */
    public static TaxCollectorSpellList create(GameGuild guild, SpellService service) {
        final Map<Integer, Spell> spells = new LinkedHashMap<>();

        for (Map.Entry<Integer, Integer> entry : guild.spells().entrySet()) {
            final int level = entry.getValue();

            if (level <= 0) {
                continue;
            }

            final SpellLevels levels = service.get(entry.getKey());

            spells.put(entry.getKey(), levels.level(Asserter.castPositive(Math.min(level, levels.max()))));
        }

        return new TaxCollectorSpellList(spells);
    }
}
