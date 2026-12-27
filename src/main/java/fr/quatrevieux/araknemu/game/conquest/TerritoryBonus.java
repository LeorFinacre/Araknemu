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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.Supplier;

/**
 * Territory bonus of the conquest, applied on the experience and the drops of the PvM fights, and on the harvests
 *
 * The bonus is given to the Bontarians and the Brakmarians with the PvP mode enabled, into a subarea of their alignment
 * (a city, a conquered territory or an owned village). Its value is the bonus of the world balance of the alignment,
 * multiplied by the grade of the player.
 *
 * @see ConquestService#bonus(Alignment)
 * @see ConquestService#rankMultiplier(int)
 */
public final class TerritoryBonus {
    private final Supplier<ConquestService> conquestService;
    private final Supplier<ExplorationMapService> mapService;

    /**
     * The services are lazy loaded, because the bonus is used by the fight types and the skills, needed by the services
     */
    public TerritoryBonus(Supplier<ConquestService> conquestService, Supplier<ExplorationMapService> mapService) {
        this.conquestService = conquestService;
        this.mapService = mapService;
    }

    /**
     * Get the territory bonus of the player at its current position
     *
     * @return The bonus in percent, or 0 if the player has no bonus
     */
    public @NonNegative int percent(GamePlayer player) {
        final PlayerAlignment alignment = player.properties().alignment();
        final Alignment side = alignment.side();

        if (!ConquestService.canConquer(side) || !alignment.pvpEnabled()) {
            return 0;
        }

        final ExplorationSubArea subArea = subArea(player);

        if (subArea == null || subArea.alignment() != side) {
            return 0;
        }

        return conquestService.get().bonus(side) * ConquestService.rankMultiplier(alignment.grade());
    }

    /**
     * Get the multiplier of the gains of the player : 1 without bonus, 1.08 with a bonus of 8%
     */
    public double rate(GamePlayer player) {
        return 1 + percent(player) / 100.0;
    }

    /**
     * Get the multiplier of the gains of a fighter
     * Only the players can have a territory bonus : the rate of the other fighters is always 1
     */
    public double fighterRate(Fighter fighter) {
        return fighter instanceof PlayerFighter ? rate(((PlayerFighter) fighter).player()) : 1;
    }

    /**
     * Get the current subarea of the player
     * During a fight, it's the subarea of the map of the fight
     */
    private @Nullable ExplorationSubArea subArea(GamePlayer player) {
        if (player.isExploring()) {
            final ExplorationMap map = player.exploration().map();

            return map != null ? map.subArea() : null;
        }

        try {
            return mapService.get().load(player.position().map()).subArea();
        } catch (EntityNotFoundException e) {
            return null;
        }
    }
}
