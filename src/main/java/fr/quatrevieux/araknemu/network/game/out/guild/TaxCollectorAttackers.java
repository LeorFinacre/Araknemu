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

package fr.quatrevieux.araknemu.network.game.out.guild;

import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Add or remove attackers of a tax collector, on the guild panel
 *
 * Format:
 * - add: gITp+[taxCollectorId]|[fighterId];[name];[level]|...
 * - remove: gITp-[taxCollectorId]|[fighterId]|...
 * Ids are in base 36
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L444
 */
public final class TaxCollectorAttackers {
    private final boolean add;
    private final GameTaxCollector taxCollector;
    private final Collection<? extends Fighter> attackers;

    private TaxCollectorAttackers(boolean add, GameTaxCollector taxCollector, Collection<? extends Fighter> attackers) {
        this.add = add;
        this.taxCollector = taxCollector;
        this.attackers = attackers;
    }

    @Override
    public String toString() {
        return "gITp" + (add ? "+" : "-") + Integer.toString(taxCollector.taxCollectorId(), 36) +
            attackers.stream().map(fighter -> "|" + (add ? format(fighter) : Integer.toString(fighter.id(), 36))).collect(Collectors.joining())
        ;
    }

    /**
     * Add the attackers to the list
     */
    public static TaxCollectorAttackers add(GameTaxCollector taxCollector, Collection<? extends Fighter> attackers) {
        return new TaxCollectorAttackers(true, taxCollector, attackers);
    }

    /**
     * Remove one attacker from the list
     */
    public static TaxCollectorAttackers remove(GameTaxCollector taxCollector, Fighter attacker) {
        return new TaxCollectorAttackers(false, taxCollector, Collections.singleton(attacker));
    }

    private static String format(Fighter fighter) {
        return Integer.toString(fighter.id(), 36) + ";" + fighter.sprite().name() + ";" + fighter.level();
    }
}
