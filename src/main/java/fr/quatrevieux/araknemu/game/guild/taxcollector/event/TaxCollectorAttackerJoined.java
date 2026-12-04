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

import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;

/**
 * A fighter has joined the attackers of the attacked tax collector
 */
public final class TaxCollectorAttackerJoined {
    private final TaxCollectorAttack attack;
    private final Fighter fighter;

    public TaxCollectorAttackerJoined(TaxCollectorAttack attack, Fighter fighter) {
        this.attack = attack;
        this.fighter = fighter;
    }

    public TaxCollectorAttack attack() {
        return attack;
    }

    public Fighter fighter() {
        return fighter;
    }
}
