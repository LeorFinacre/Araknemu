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

import fr.quatrevieux.araknemu.game.fight.fighter.AbstractFighterCharacteristics;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.Characteristics;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Characteristics of the tax collector fighter
 */
public final class TaxCollectorFighterCharacteristics extends AbstractFighterCharacteristics {
    public TaxCollectorFighterCharacteristics(Fighter fighter, Characteristics base) {
        super(fighter, base);
    }

    @Override
    public int initiative() {
        return 0;
    }

    @Override
    public @NonNegative int discernment() {
        return 0; // The tax collector do not drop items
    }

    @Override
    public void alterDiscernment(int value) {
        // No-op: tax collector can't have discernment
    }
}
