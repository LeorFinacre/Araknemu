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

import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellActionFactory;
import fr.quatrevieux.araknemu.util.Splitter;

import java.time.Duration;
import java.util.Arrays;

/**
 * Factory for {@link OpenPassage}
 *
 * The passage is identified by the trigger cell, or by the lowest plate cell when plates are given,
 * so all the plates of a riddle share the same passage
 */
public final class OpenPassageFactory implements CellActionFactory {
    private final PassageService service;

    public OpenPassageFactory(PassageService service) {
        this.service = service;
    }

    @Override
    public CellAction create(MapTrigger trigger) {
        final Splitter splitter = new Splitter(trigger.arguments().trim(), ';');

        final int[] objects = splitter.nextSplit(',').toIntArray();
        final int[] cells = splitter.nextSplit(',').toIntArray();
        final Duration duration = Duration.ofSeconds(splitter.nextPositiveInt());
        final int[] plates = splitter.hasNext() ? splitter.nextSplit(',').toIntArray() : new int[0];

        final int key = plates.length == 0 ? trigger.cell() : Arrays.stream(plates).min().getAsInt();

        return new OpenPassage(
            trigger.cell(),
            service.register(trigger.map(), key, objects, cells, duration),
            plates
        );
    }
}
