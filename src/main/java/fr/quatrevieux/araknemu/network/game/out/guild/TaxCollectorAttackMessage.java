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

import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;

/**
 * Guild message about an attack of a tax collector
 * When the tax collector is attacked, the client displays a link to the tax collectors panel, and plays the attack sound
 *
 * Format: gA[type][firstName],[lastName]|[mapId]|[x]|[y]
 * With type: A = attacked, S = survived, D = died
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L704
 */
public final class TaxCollectorAttackMessage {
    private final char type;
    private final GameTaxCollector taxCollector;
    private final Geolocation geolocation;

    private TaxCollectorAttackMessage(char type, GameTaxCollector taxCollector, Geolocation geolocation) {
        this.type = type;
        this.taxCollector = taxCollector;
        this.geolocation = geolocation;
    }

    @Override
    public String toString() {
        return "gA" + type +
            taxCollector.firstName() + "," + taxCollector.lastName() + "|" +
            taxCollector.position().map() + "|" +
            geolocation.x() + "|" +
            geolocation.y()
        ;
    }

    /**
     * The tax collector is attacked
     */
    public static TaxCollectorAttackMessage attacked(GameTaxCollector taxCollector, Geolocation geolocation) {
        return new TaxCollectorAttackMessage('A', taxCollector, geolocation);
    }

    /**
     * The tax collector has survived the attack
     */
    public static TaxCollectorAttackMessage survived(GameTaxCollector taxCollector, Geolocation geolocation) {
        return new TaxCollectorAttackMessage('S', taxCollector, geolocation);
    }

    /**
     * The tax collector is dead
     */
    public static TaxCollectorAttackMessage died(GameTaxCollector taxCollector, Geolocation geolocation) {
        return new TaxCollectorAttackMessage('D', taxCollector, geolocation);
    }
}
