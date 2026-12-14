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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.index.qual.Positive;

/**
 * Go back to Incarnam with a class statue of Astrub ("Retourner sur Incarnam")
 * The player is teleported to the start position of its class, only if its level is not too high
 */
public final class ReturnToIncarnam extends AbstractInstantSkill {
    public static final int SKILL_ID = 183;

    private final ExplorationMapService mapService;
    private final @Positive int maxLevel;

    /**
     * @param mapService Service for load the Incarnam map
     * @param maxLevel The maximal level of the player to go back to Incarnam
     */
    public ReturnToIncarnam(ExplorationMapService mapService, @Positive int maxLevel) {
        this.mapService = mapService;
        this.maxLevel = maxLevel;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        if (player.player().properties().experience().level() > maxLevel) {
            player.send(Error.incarnamNotAccessible());
            return false;
        }

        final Position position = player.player().race().startPosition();

        new TeleportationTarget(mapService.load(position.map()), position.cell())
            .ensureCellWalkable()
            .apply(player)
        ;

        return true;
    }
}
