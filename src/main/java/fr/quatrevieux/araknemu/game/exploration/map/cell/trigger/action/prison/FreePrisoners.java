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
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.InteractiveObjectCellAction;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.passage.Passage;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.function.Supplier;

/**
 * Lever of a prison of an alignment city : opens the bars of the prison for a limited time,
 * and frees the prisoners of the player alignment present in the prison
 *
 * Only a free player of the enemy alignment of the prison city can use the lever :
 * a bontarian frees the bontarian prisoners of Brâkmar, and a brakmarian the brakmarian prisoners of Bonta
 *
 * Arguments: the prison map id, the bars objects cells, the bars cells and the open duration in seconds, separated by ";"
 * Example: "6171;312;312;60"
 */
public final class FreePrisoners implements InteractiveObjectCellAction {
    public static final int ACTION_ID = 8;

    private final @NonNegative int cell;
    private final @NonNegative int prisonMap;
    private final Alignment prison;
    private final Passage bars;
    private final Supplier<PrisonService> prisonService;
    private final Supplier<ExplorationMapService> mapService;

    /**
     * @param cell The lever cell
     * @param prisonMap The map id of the prison
     * @param prison The alignment of the prison city
     * @param bars The bars of the prison
     * @param prisonService The prison service. Lazy loaded to avoid circular dependency with the maps
     * @param mapService The map service. Lazy loaded to avoid circular dependency with the maps
     */
    public FreePrisoners(@NonNegative int cell, @NonNegative int prisonMap, Alignment prison, Passage bars, Supplier<PrisonService> prisonService, Supplier<ExplorationMapService> mapService) {
        this.cell = cell;
        this.prisonMap = prisonMap;
        this.prison = prison;
        this.bars = bars;
        this.prisonService = prisonService;
        this.mapService = mapService;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        final Alignment side = player.player().properties().alignment().side();
        final PrisonService service = prisonService.get();

        if (!allowed(side) || service.isPrisoner(player.player())) {
            return;
        }

        final ExplorationMap map = mapService.get().load(prisonMap);

        bars.open(map);

        map.creatures().stream()
            .filter(ExplorationPlayer.class::isInstance)
            .map(creature -> ((ExplorationPlayer) creature).player())
            .filter(prisoner -> prisoner.properties().alignment().side() == side)
            .forEach(prisoner -> service.free(prisoner, prison))
        ;
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }

    public Alignment prison() {
        return prison;
    }

    public Passage bars() {
        return bars;
    }

    /**
     * Only the players of the conquering alignment which is the enemy of the prison city can use the lever
     */
    private boolean allowed(Alignment side) {
        return side != prison && ConquestService.canConquer(side);
    }
}
