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
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * List of the registered defenders of an attacked prism
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L220
 */
public final class PrismDefenders {
    private final boolean add;
    private final GamePrism prism;
    private final Map<GamePlayer, Boolean> defenders;

    private PrismDefenders(boolean add, GamePrism prism, Map<GamePlayer, Boolean> defenders) {
        this.add = add;
        this.prism = prism;
        this.defenders = defenders;
    }

    @Override
    public String toString() {
        return "CP" + (add ? "+" : "-") + Integer.toString(prism.id(), 36) +
            defenders.entrySet().stream()
                .map(entry -> "|" + (add ? format(entry.getKey(), entry.getValue()) : Integer.toString(entry.getKey().id(), 36)))
                .collect(Collectors.joining())
        ;
    }

    /**
     * Add (or update) the defenders to the list
     *
     * @param prism The attacked prism
     * @param defenders The defenders, associated with their reservist flag. The iteration order is kept.
     */
    public static PrismDefenders add(GamePrism prism, Map<GamePlayer, Boolean> defenders) {
        return new PrismDefenders(true, prism, defenders);
    }

    /**
     * Remove one defender from the list
     */
    public static PrismDefenders remove(GamePrism prism, GamePlayer defender) {
        return remove(prism, Collections.singleton(defender));
    }

    /**
     * Remove the defenders from the list
     */
    public static PrismDefenders remove(GamePrism prism, Collection<GamePlayer> defenders) {
        return new PrismDefenders(
            false,
            prism,
            defenders.stream().collect(Collectors.toMap(player -> player, player -> false, (a, b) -> a, LinkedHashMap::new))
        );
    }

    private static String format(GamePlayer player, boolean reservist) {
        final SpriteInfo sprite = player.spriteInfo();

        return Integer.toString(player.id(), 36) + ";" +
            player.name() + ";" +
            sprite.gfxId() + ";" +
            player.properties().experience().level() + ";" +
            Integer.toString(sprite.colors().color1(), 36) + ";" +
            Integer.toString(sprite.colors().color2(), 36) + ";" +
            Integer.toString(sprite.colors().color3(), 36) + ";" +
            (reservist ? "1" : "0")
        ;
    }
}
