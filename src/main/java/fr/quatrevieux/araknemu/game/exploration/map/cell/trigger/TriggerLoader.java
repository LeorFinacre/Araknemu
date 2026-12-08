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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger;

import fr.arakne.utils.maps.serializer.CellData;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.CellLoader;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.AdjacentCellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.CellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.game.listener.map.PerformAdjacentCellActions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Load trigger cells
 *
 * Actions performed next to the cell (i.e. {@link AdjacentCellAction}) do not create a trigger cell,
 * but are registered on the map dispatcher
 */
public final class TriggerLoader implements CellLoader {
    private final MapTriggerService service;

    public TriggerLoader(MapTriggerService service) {
        this.service = service;
    }

    @Override
    public Collection<ExplorationMapCell> load(ExplorationMap map, CellData[] cells) {
        final Collection<ExplorationMapCell> triggerCells = new ArrayList<>();
        final List<AdjacentCellAction> adjacentActions = new ArrayList<>();

        for (CellAction action : service.forMap(map)) {
            if (action instanceof AdjacentCellAction) {
                adjacentActions.add((AdjacentCellAction) action);
            } else if (!(action instanceof ClickableCellAction)) {
                triggerCells.add(new TriggerCell(action.cell(), action, map));
            }
        }

        if (!adjacentActions.isEmpty()) {
            map.dispatcher().add(new PerformAdjacentCellActions(adjacentActions));
        }

        return triggerCells;
    }
}
