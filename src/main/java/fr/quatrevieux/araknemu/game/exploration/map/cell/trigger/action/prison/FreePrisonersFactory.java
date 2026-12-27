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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.prison;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellActionFactory;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.PassageService;
import fr.quatrevieux.araknemu.util.Splitter;
import org.checkerframework.checker.index.qual.NonNegative;

import java.time.Duration;
import java.util.Arrays;
import java.util.function.Supplier;

/**
 * Factory for {@link FreePrisoners}
 *
 * The bars are a passage of the prison map, identified by the lowest bars object cell
 */
public final class FreePrisonersFactory implements CellActionFactory {
    private final PassageService passageService;
    private final Supplier<PrisonService> prisonService;
    private final Supplier<ExplorationMapService> mapService;

    public FreePrisonersFactory(PassageService passageService, Supplier<PrisonService> prisonService, Supplier<ExplorationMapService> mapService) {
        this.passageService = passageService;
        this.prisonService = prisonService;
        this.mapService = mapService;
    }

    @Override
    public CellAction create(MapTrigger trigger) {
        final Splitter splitter = new Splitter(trigger.arguments().trim(), ';');
        final int prisonMap = splitter.nextNonNegativeInt();
        final Alignment prison = prisonAlignment(prisonMap);
        final int[] objects = splitter.nextSplit(',').toIntArray();
        final int[] cells = splitter.nextSplit(',').toIntArray();
        final Duration duration = Duration.ofSeconds(splitter.nextPositiveInt());

        return new FreePrisoners(
            trigger.cell(),
            prisonMap,
            prison,
            passageService.register(prisonMap, Arrays.stream(objects).min().orElse(0), objects, cells, duration).oneWay(new InsidePrison(prisonCell(prison))),
            prisonService,
            mapService
        );
    }

    /**
     * Get the alignment of the city of the prison map
     */
    private static Alignment prisonAlignment(int prisonMap) {
        for (Alignment alignment : Alignment.values()) {
            final Position prison = PrisonService.prison(alignment);

            if (prison != null && prison.map() == prisonMap) {
                return alignment;
            }
        }

        throw new IllegalArgumentException("The map " + prisonMap + " is not a prison");
    }

    /**
     * Get the cell where the prisoners arrive, behind the bars
     */
    private static @NonNegative int prisonCell(Alignment alignment) {
        final Position prison = PrisonService.prison(alignment);

        return prison == null ? 0 : prison.cell();
    }
}
