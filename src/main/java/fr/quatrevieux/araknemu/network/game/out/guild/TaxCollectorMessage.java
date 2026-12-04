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
 * Message displayed on the guild chat about a tax collector
 *
 * Format: gT[type][firstName],[lastName]|[mapId]|[x]|[y]|[playerName]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as
 */
public final class TaxCollectorMessage {
    private final char type;
    private final GameTaxCollector taxCollector;
    private final Geolocation geolocation;
    private final String playerName;

    private TaxCollectorMessage(char type, GameTaxCollector taxCollector, Geolocation geolocation, String playerName) {
        this.type = type;
        this.taxCollector = taxCollector;
        this.geolocation = geolocation;
        this.playerName = playerName;
    }

    @Override
    public String toString() {
        return "gT" + type +
            taxCollector.firstName() + "," + taxCollector.lastName() + "|" +
            taxCollector.position().map() + "|" +
            geolocation.x() + "|" +
            geolocation.y() + "|" +
            playerName
        ;
    }

    /**
     * The tax collector has been hired
     *
     * @param taxCollector The hired tax collector
     * @param geolocation The map coordinates
     * @param hirerName The name of the player who has hired the tax collector
     */
    public static TaxCollectorMessage hired(GameTaxCollector taxCollector, Geolocation geolocation, String hirerName) {
        return new TaxCollectorMessage('S', taxCollector, geolocation, hirerName);
    }

    /**
     * The tax collector has been removed
     *
     * @param taxCollector The removed tax collector
     * @param geolocation The map coordinates
     * @param removerName The name of the player who has removed the tax collector
     */
    public static TaxCollectorMessage removed(GameTaxCollector taxCollector, Geolocation geolocation, String removerName) {
        return new TaxCollectorMessage('R', taxCollector, geolocation, removerName);
    }
}
