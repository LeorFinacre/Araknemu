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

package fr.quatrevieux.araknemu.game.guild.taxcollector.event;

import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;

/**
 * The attack of a tax collector is terminated
 */
public final class TaxCollectorAttackFinished {
    private final TaxCollectorAttack attack;
    private final boolean survived;

    public TaxCollectorAttackFinished(TaxCollectorAttack attack, boolean survived) {
        this.attack = attack;
        this.survived = survived;
    }

    public TaxCollectorAttack attack() {
        return attack;
    }

    /**
     * Does the tax collector survive the attack ?
     * If false, the tax collector is dead and removed
     */
    public boolean survived() {
        return survived;
    }
}
