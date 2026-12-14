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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.player.spell.SpellBook;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Forget one level of a spell, and give back the upgrade points of this level, like the "Potion d'oubli" of the spells
 * The spell id is the third parameter of the effect, or the first one on some items
 */
public final class ForgetSpellLevelEffect implements UseEffectHandler {
    @Override
    public void apply(UseEffect effect, ExplorationPlayer caster) {
        final SpellBookEntry entry = caster.properties().spells().entry(spellId(effect));
        final int level = entry.spell().level();

        caster.send(Information.spellForgotten(level, entry.downgrade()));
    }

    @Override
    public boolean check(UseEffect effect, ExplorationPlayer caster) {
        final SpellBook spells = caster.properties().spells();
        final int spellId = spellId(effect);

        if (!spells.has(spellId) || !spells.entry(spellId).forgettable()) {
            caster.send(Error.cantDoOnCurrentState());

            return false;
        }

        return true;
    }

    @Override
    public boolean checkTarget(UseEffect effect, ExplorationPlayer caster, @Nullable ExplorationPlayer target, @Nullable ExplorationMapCell cell) {
        return false;
    }

    /**
     * Extract the spell id from the effect parameters
     */
    static int spellId(UseEffect effect) {
        final int[] arguments = effect.arguments();

        return arguments[2] != 0 ? arguments[2] : arguments[0];
    }
}
