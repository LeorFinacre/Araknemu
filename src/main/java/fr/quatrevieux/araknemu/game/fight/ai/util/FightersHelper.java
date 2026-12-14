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
 * Copyright (c) 2017-2021 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.fight.ai.util;

import fr.arakne.utils.maps.CoordinateCell;
import fr.arakne.utils.value.Interval;
import fr.quatrevieux.araknemu.game.fight.ai.AI;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterData;
import fr.quatrevieux.araknemu.game.fight.map.BattlefieldCell;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Utility class for perform operations on fighters
 *
 * @see AIHelper#enemies()
 * @see AIHelper#allies()
 */
public final class FightersHelper implements Iterable<FighterData> {
    private final AIHelper helper;
    private final AI ai;
    private final Predicate<FighterData> filter;

    FightersHelper(AIHelper helper, AI ai, Predicate<FighterData> filter) {
        this.helper = helper;
        this.ai = ai;
        this.filter = filter;
    }

    /**
     * Get a stream of all alive fighters which match with filter given at constructor
     *
     * @return Stream of fighters
     */
    public Stream<? extends FighterData> stream() {
        return ai.fighters().filter(filter);
    }

    /**
     * Get fighters adjacent to the given cell
     *
     * @param cell Cell to check
     *
     * @return Stream of fighters
     *
     * @see CellsHelper#adjacent(BattlefieldCell)
     */
    @SuppressWarnings("methodref.return") // BattlefieldCell::fighter return a nullable fighter
    public Stream<FighterData> adjacent(BattlefieldCell cell) {
        return helper.cells().adjacent(cell)
            .map(BattlefieldCell::fighter)
            .filter(Objects::nonNull)
            .filter(FightersHelper::located)
            .filter(filter)
        ;
    }

    /**
     * Get fighters adjacent to the current cell
     * Note: if there is at lease one adjacent enemy, the current fighter can be tackled
     *
     * @return Stream of fighters
     *
     * @see CellsHelper#adjacent()
     */
    public Stream<FighterData> adjacent() {
        return adjacent(ai.fighter().cell());
    }

    /**
     * Get the nearest fighter
     * If multiple fighters have the same distance, the fighter with lower HP will be returned
     *
     * @return The nearest fighter
     */
    public Optional<? extends FighterData> nearest() {
        return nearestFrom(ai.fighter().cell());
    }

    /**
     * Get the nearest fighter from the given cell
     * If multiple fighters have the same distance, the fighter with lower HP will be returned
     *
     * @return The nearest fighter
     */
    public Optional<? extends FighterData> nearestFrom(BattlefieldCell cell) {
        final CoordinateCell<BattlefieldCell> currentCell = cell.coordinate();

        return stream()
            .map(FightersHelper::perceived)
            .min(Comparator
                .<FighterData>comparingInt(f -> currentCell.distance(f.cell()))
                .thenComparingInt(f -> f.life().current())
            )
        ;
    }

    /**
     * Get cells of all fighters
     *
     * @return Stream of cells
     */
    public Stream<BattlefieldCell> cells() {
        return stream().map(FighterData::knownCell);
    }

    /**
     * Get all fighters which are in the given range
     *
     * @param range Range to check
     *
     * @return Stream of fighters
     */
    public Stream<? extends FighterData> inRange(Interval range) {
        final CoordinateCell<BattlefieldCell> currentCell = ai.fighter().cell().coordinate();

        return stream().map(FightersHelper::perceived).filter(fighter -> range.contains(currentCell.distance(fighter.cell())));
    }

    /**
     * Get the count of fighters which match with the filter given at constructor
     *
     * @return Number of fighters
     */
    public int count() {
        return (int) stream().count();
    }

    /**
     * Get the fighter as perceived by the AI
     * A hidden fighter is located on its last known cell, so the AI will move to, or attack, this cell
     *
     * @param fighter The fighter
     *
     * @return The fighter itself if it's visible or if it's still on its known cell, or a {@link KnownPositionFighter}
     */
    public static FighterData perceived(FighterData fighter) {
        return located(fighter) ? fighter : new KnownPositionFighter(fighter);
    }

    /**
     * Check if the AI knows the actual position of the fighter
     * i.e. the fighter is visible, or it's hidden but has not moved since its last known position
     *
     * @param fighter The fighter
     */
    public static boolean located(FighterData fighter) {
        return !fighter.hidden() || fighter.knownCell().id() == fighter.cell().id();
    }

    @Override
    public Iterator<FighterData> iterator() {
        return (Iterator<FighterData>) stream().iterator();
    }
}
