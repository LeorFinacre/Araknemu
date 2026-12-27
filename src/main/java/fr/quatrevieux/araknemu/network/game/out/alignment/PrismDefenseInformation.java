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

import java.time.Duration;

/**
 * Information about the defense of the prism of the current subarea, for the "Defense" tab of the conquest panel
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Conquest.as#L139
 */
public final class PrismDefenseInformation {
    private final String data;

    private PrismDefenseInformation(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "CIJ" + data;
    }

    /**
     * The prism is attacked, and the defenders can register
     *
     * @param remaining Remaining time before the teleportation of the defenders
     * @param preparation Total duration of the preparation
     * @param maxDefenders Number of defenders which can fight
     */
    public static PrismDefenseInformation attacked(Duration remaining, Duration preparation, int maxDefenders) {
        return new PrismDefenseInformation("0;" + remaining.toMillis() + ";" + preparation.toMillis() + ";" + maxDefenders);
    }

    /**
     * The prism of the subarea is not attacked
     */
    public static PrismDefenseInformation notAttacked() {
        return new PrismDefenseInformation("-1");
    }

    /**
     * The prism of the subarea is already fighting
     */
    public static PrismDefenseInformation fighting() {
        return new PrismDefenseInformation("-2");
    }

    /**
     * There is no prism of the player alignment in the subarea
     */
    public static PrismDefenseInformation noPrism() {
        return new PrismDefenseInformation("-3");
    }
}
