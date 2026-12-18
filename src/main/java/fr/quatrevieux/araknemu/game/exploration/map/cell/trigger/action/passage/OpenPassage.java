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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import org.checkerframework.checker.index.qual.NonNegative;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Open a passage when a player stops on the cell (i.e. the plate which opens the cave of the Bworks camp)
 *
 * Arguments: objects cells, walkable cells, open duration in seconds, and optionally the plates cells, separated by ";"
 * Cells lists are separated by ",". Example: "153;138;120"
 *
 * When plates are given, the passage is opened only if every plate is occupied by a player at the same time.
 * The action must then be registered on each plate, and all the plates share the same passage.
 * Example: "1209;1209;120;299,355,327"
 */
public final class OpenPassage implements CellAction {
    public static final int ACTION_ID = 2;

    private static final Logger logger = LoggerFactory.getLogger(OpenPassage.class);

    private final @NonNegative int cell;
    private final Passage passage;
    private final int[] plates;

    public OpenPassage(@NonNegative int cell, Passage passage) {
        this(cell, passage, new int[0]);
    }

    public OpenPassage(@NonNegative int cell, Passage passage, int[] plates) {
        this.cell = cell;
        this.passage = passage;
        this.plates = plates;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        final ExplorationMap map = player.map();

        if (map == null) {
            return;
        }

        if (plates.length == 0) {
            passage.open(map);
            return;
        }

        final Set<Integer> occupied = occupiedCells(map);

        logger.info("Plate {} stepped on by player {} on map {}: occupied cells {}, missing plates {}", cell, player.id(), map.id(), occupied, missingPlates(occupied));

        if (missingPlates(occupied).isEmpty()) {
            passage.open(map);
        }
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }

    public Passage passage() {
        return passage;
    }

    public int[] plates() {
        return plates.clone();
    }

    /**
     * Get the cells occupied by a player on the map
     */
    private static Set<Integer> occupiedCells(ExplorationMap map) {
        return map.creatures().stream()
            .filter(ExplorationPlayer.class::isInstance)
            .map(creature -> creature.sprite().cell())
            .collect(Collectors.toSet())
        ;
    }

    /**
     * Get the plates which are not occupied by a player
     */
    private Set<Integer> missingPlates(Set<Integer> occupied) {
        return Arrays.stream(plates)
            .filter(plate -> !occupied.contains(plate))
            .boxed()
            .collect(Collectors.toSet())
        ;
    }
}
