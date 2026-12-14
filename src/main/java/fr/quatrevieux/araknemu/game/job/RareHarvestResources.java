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

package fr.quatrevieux.araknemu.game.job;

import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Rare variants of the harvested resources, like the "Blé d'Or" for the wheat or the "Goujon Kiye" for the gudgeon
 * A rare resource may be obtained in addition to the normal harvest, and it's dropped by the resource protectors
 */
public final class RareHarvestResources {
    private static final Map<Integer, Integer> RARE_BY_RESOURCE = new HashMap<>();

    static {
        // Farmer
        RARE_BY_RESOURCE.put(289, 2018);  // Blé -> Blé d'Or
        RARE_BY_RESOURCE.put(400, 2032);  // Orge -> Orge en Sucre
        RARE_BY_RESOURCE.put(533, 2036);  // Avoine -> Avoine Aurifère
        RARE_BY_RESOURCE.put(401, 2021);  // Houblon -> Houblon Brillant
        RARE_BY_RESOURCE.put(423, 2026);  // Lin -> Lin Tempête
        RARE_BY_RESOURCE.put(532, 2029);  // Seigle -> Seigle Résistant
        RARE_BY_RESOURCE.put(425, 2035);  // Chanvre -> Chanvre Euphorique

        // Fisherman
        RARE_BY_RESOURCE.put(1782, 1790); // Goujon -> Goujon Kiye
        RARE_BY_RESOURCE.put(598, 1786);  // Greu-Vette -> Greu-vette Horreur
        RARE_BY_RESOURCE.put(600, 1799);  // Kralamoure -> Kralamoure Unique
        RARE_BY_RESOURCE.put(1844, 1846); // Truite -> Truite Ancestrale
        RARE_BY_RESOURCE.put(1757, 1759); // Crabe Sourimi -> Crabe Sourimi Exotique
        RARE_BY_RESOURCE.put(603, 1762);  // Poisson Chaton -> Poisson Tigre
        RARE_BY_RESOURCE.put(1750, 1754); // Poisson Pané -> Poisson Igloo
        RARE_BY_RESOURCE.put(1847, 1849); // Brochet -> Brochet Tupe-Halett
        RARE_BY_RESOURCE.put(1805, 1807); // Sardine Brillante -> Sardine Sombre
        RARE_BY_RESOURCE.put(1794, 1796); // Carpe d'Iem -> Carpette des sables
        RARE_BY_RESOURCE.put(1779, 1792); // Bar Rikain -> Bar Iton
        RARE_BY_RESOURCE.put(1784, 1788); // Raie Bleue -> Raie de Farle
        RARE_BY_RESOURCE.put(1801, 1803); // Perche -> Chaton-Perche
        RARE_BY_RESOURCE.put(602, 1853);  // Requin Marteau-Faucille -> Requin Marché-Libre
    }

    private RareHarvestResources() {
    }

    /**
     * Get the rare variant of a harvested resource
     *
     * @param resourceId The item template id of the harvested resource
     *
     * @return The item template id of the rare resource, or null if the resource has no rare variant
     */
    public static @Nullable Integer rare(int resourceId) {
        return RARE_BY_RESOURCE.get(resourceId);
    }
}
