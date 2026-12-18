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

import java.util.List;
import java.util.Optional;

/**
 * Specialization of an alignment order, reached at a given alignment level
 *
 * @param id The specialization id (key of A.s in the alignment lang file)
 * @param order The order id (key of A.o)
 * @param level The required alignment level
 * @param feats The feats given by the specialization
 */
public record Specialization(int id, int order, int level, List<AlignmentFeat> feats) {
    /**
     * Get a feat of the specialization
     *
     * @param featId The feat id
     */
    public Optional<AlignmentFeat> feat(int featId) {
        for (AlignmentFeat feat : feats) {
            if (feat.id() == featId) {
                return Optional.of(feat);
            }
        }

        return Optional.empty();
    }
}
