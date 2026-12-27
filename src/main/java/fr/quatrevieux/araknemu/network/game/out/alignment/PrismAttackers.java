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

package fr.quatrevieux.araknemu.network.game.out.alignment;

import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * List of the attackers of a prism
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L260
 */
public final class PrismAttackers {
    private final boolean add;
    private final GamePrism prism;
    private final Collection<? extends Fighter> attackers;

    private PrismAttackers(boolean add, GamePrism prism, Collection<? extends Fighter> attackers) {
        this.add = add;
        this.prism = prism;
        this.attackers = attackers;
    }

    @Override
    public String toString() {
        return "Cp" + (add ? "+" : "-") + Integer.toString(prism.id(), 36) +
            attackers.stream().map(fighter -> "|" + (add ? format(fighter) : Integer.toString(fighter.id(), 36))).collect(Collectors.joining())
        ;
    }

    /**
     * Add the attackers to the list
     */
    public static PrismAttackers add(GamePrism prism, Collection<? extends Fighter> attackers) {
        return new PrismAttackers(true, prism, attackers);
    }

    /**
     * Remove one attacker from the list
     */
    public static PrismAttackers remove(GamePrism prism, Fighter attacker) {
        return new PrismAttackers(false, prism, Collections.singleton(attacker));
    }

    private static String format(Fighter fighter) {
        return Integer.toString(fighter.id(), 36) + ";" + fighter.sprite().name() + ";" + fighter.level();
    }
}
