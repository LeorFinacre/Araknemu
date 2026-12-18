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

package fr.quatrevieux.araknemu.game.player.alignment.order;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Map;

/**
 * A feat ("don") given by an alignment specialization
 *
 * @param id The feat id (key of A.f in the alignment lang file)
 * @param level The feat level
 * @param value The feat parameter (ex: the characteristic bonus), or 0 if the feat has no parameter
 */
public record AlignmentFeat(int id, int level, int value) {
    /**
     * "Initiative" : initiative bonus
     */
    public static final int INITIATIVE = 2;

    /**
     * "Art du Camouflage" : allows to use the camouflage and disguise items
     */
    public static final int CAMOUFLAGE = 10;

    /**
     * "Connaissance des Parchemins" : allows to use the blessing and curse scrolls
     */
    public static final int SCROLLS = 11;

    /**
     * "Perte d'énergie supplémentaire" : the opponents of the mercenary lose more energy
     */
    public static final int EXTRA_ENERGY_LOSS = 13;

    /**
     * "Garde" : allows to use the aggression potions
     */
    public static final int GUARD = 21;

    /**
     * "Affaiblissement" : the opponents lose more energy
     */
    public static final int WEAKENING = 22;

    /**
     * "Connaissance des potions" : allows to use the mass potions (heal, resurrection, liberation)
     */
    public static final int POTIONS = 23;

    /**
     * Characteristic given by the feat, by feat id (lang data A.f)
     */
    private static final Map<Integer, Characteristic> CHARACTERISTICS = Map.ofEntries(
        Map.entry(3, Characteristic.RESISTANCE_PERCENT_EARTH),
        Map.entry(4, Characteristic.RESISTANCE_PERCENT_FIRE),
        Map.entry(5, Characteristic.RESISTANCE_PERCENT_WATER),
        Map.entry(6, Characteristic.RESISTANCE_PERCENT_AIR),
        Map.entry(7, Characteristic.RESISTANCE_PERCENT_NEUTRAL),
        Map.entry(8, Characteristic.VITALITY),
        Map.entry(15, Characteristic.RESISTANCE_PERCENT_PVP_EARTH),
        Map.entry(16, Characteristic.RESISTANCE_PERCENT_PVP_WATER),
        Map.entry(17, Characteristic.RESISTANCE_PERCENT_PVP_AIR),
        Map.entry(18, Characteristic.RESISTANCE_PERCENT_PVP_NEUTRAL),
        Map.entry(19, Characteristic.RESISTANCE_PERCENT_PVP_FIRE)
    );

    /**
     * Get the characteristic given by the feat
     *
     * @return The characteristic, or null if the feat does not give a characteristic
     */
    public @Nullable Characteristic characteristic() {
        return CHARACTERISTICS.get(id);
    }

    /**
     * Get the energy lost by the opponents when they are defeated by the owner of the feat
     *
     * @return The extra lost energy points, or 0 if the feat has no effect on energy
     */
    public int extraEnergyLoss() {
        return id == WEAKENING || id == EXTRA_ENERGY_LOSS ? value : 0;
    }
}
