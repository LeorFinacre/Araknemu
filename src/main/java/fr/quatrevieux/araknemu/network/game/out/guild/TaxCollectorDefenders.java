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

import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Add or remove defenders of an attacked tax collector, on the guild panel
 *
 * Format:
 * - add: gITP+[taxCollectorId]|[playerId];[name];[gfxId];[level];[color1];[color2];[color3]|...
 * - remove: gITP-[taxCollectorId]|[playerId]|...
 * All ids and colors are in base 36
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Guild.as#L388
 */
public final class TaxCollectorDefenders {
    private final boolean add;
    private final GameTaxCollector taxCollector;
    private final Collection<GamePlayer> defenders;

    private TaxCollectorDefenders(boolean add, GameTaxCollector taxCollector, Collection<GamePlayer> defenders) {
        this.add = add;
        this.taxCollector = taxCollector;
        this.defenders = defenders;
    }

    @Override
    public String toString() {
        return "gITP" + (add ? "+" : "-") + Integer.toString(taxCollector.taxCollectorId(), 36) +
            defenders.stream().map(player -> "|" + (add ? format(player) : Integer.toString(player.id(), 36))).collect(Collectors.joining())
        ;
    }

    /**
     * Add the defenders to the list
     */
    public static TaxCollectorDefenders add(GameTaxCollector taxCollector, Collection<GamePlayer> defenders) {
        return new TaxCollectorDefenders(true, taxCollector, defenders);
    }

    /**
     * Add one defender to the list
     */
    public static TaxCollectorDefenders add(GameTaxCollector taxCollector, GamePlayer defender) {
        return add(taxCollector, Collections.singleton(defender));
    }

    /**
     * Remove one defender from the list
     */
    public static TaxCollectorDefenders remove(GameTaxCollector taxCollector, GamePlayer defender) {
        return new TaxCollectorDefenders(false, taxCollector, Collections.singleton(defender));
    }

    private static String format(GamePlayer player) {
        final SpriteInfo sprite = player.spriteInfo();

        return Integer.toString(player.id(), 36) + ";" +
            player.name() + ";" +
            sprite.gfxId() + ";" +
            player.properties().experience().level() + ";" +
            Integer.toString(sprite.colors().color1(), 36) + ";" +
            Integer.toString(sprite.colors().color2(), 36) + ";" +
            Integer.toString(sprite.colors().color3(), 36)
        ;
    }
}
