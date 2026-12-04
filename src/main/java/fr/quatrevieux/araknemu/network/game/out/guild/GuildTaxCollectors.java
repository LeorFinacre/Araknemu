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

import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Add or update tax collectors on the guild panel
 * When the list is empty, "gITMnull" is sent: the client handles it as the removal of an unknown tax collector, and displays an empty list.
 * An empty "gITM" packet cannot be used, because the client displays the "not enough members" error
 *
 * @see GuildTaxCollectorsNotAvailable For the "not enough members" packet
 *
 * Format: gITM+[id];[firstName],[lastName],[hirer],[hireDate],[lastCollector],[lastCollectDate],[nextCollectDate];[mapId];[state];[timer];[maxTimer];[maxDefenders]|...
 * The id and the map id are encoded in base 36, and the dates are timestamps in milliseconds
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as
 */
public final class GuildTaxCollectors {
    /**
     * Time, in milliseconds, before the start of the fight when the tax collector is attacked
     */
    public static final int FIGHT_TIMER = 45000;

    /**
     * Maximum number of defenders
     */
    public static final int MAX_DEFENDERS = 7;

    private final Collection<GameTaxCollector> taxCollectors;

    public GuildTaxCollectors(Collection<GameTaxCollector> taxCollectors) {
        this.taxCollectors = taxCollectors;
    }

    public GuildTaxCollectors(GameTaxCollector taxCollector) {
        this(Collections.singleton(taxCollector));
    }

    @Override
    public String toString() {
        if (taxCollectors.isEmpty()) {
            return "gITMnull";
        }

        return "gITM+" + taxCollectors.stream().map(GuildTaxCollectors::format).collect(Collectors.joining("|"));
    }

    private static String format(GameTaxCollector taxCollector) {
        final GameGuildMember hirer = taxCollector.guild().member(taxCollector.hirerId());
        final TaxCollectorAttack attack = taxCollector.attack();

        return Integer.toString(taxCollector.taxCollectorId(), 36) + ";" +
            taxCollector.firstName() + "," +
            taxCollector.lastName() + "," +
            (hirer != null ? hirer.name() : "") + "," +
            taxCollector.hireDate().toEpochMilli() + "," +
            "," + // Last collector name
            "-1," + // Last collect date
            "-1;" + // Next collect date
            Integer.toString(taxCollector.position().map(), 36) + ";" +
            state(attack) + ";" + // State: 0 = collecting, 1 = in fight preparation, 2 = in fight
            (attack != null ? attack.remainingTime().toMillis() : 0) + ";" + // Current fight timer
            (attack != null ? attack.preparation().toMillis() : FIGHT_TIMER) + ";" +
            (attack != null ? attack.maxDefenders() : MAX_DEFENDERS)
        ;
    }

    private static int state(@Nullable TaxCollectorAttack attack) {
        if (attack == null) {
            return 0;
        }

        return attack.started() ? 2 : 1;
    }
}
