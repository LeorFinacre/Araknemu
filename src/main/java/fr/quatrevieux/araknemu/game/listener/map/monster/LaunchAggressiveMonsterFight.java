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

package fr.quatrevieux.araknemu.game.listener.map.monster;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.event.PlayerMoveFinished;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.TriggerCell;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;

/**
 * Start a fight when the player stops near an aggressive monster group
 *
 * Note: the move path is truncated when entering the aggression area, by
 * {@link fr.quatrevieux.araknemu.game.exploration.interaction.action.move.validator.StopOnAggressiveMonsters}
 */
public final class LaunchAggressiveMonsterFight implements Listener<PlayerMoveFinished> {
    private final MonsterAggressionService service;

    public LaunchAggressiveMonsterFight(MonsterAggressionService service) {
        this.service = service;
    }

    @Override
    public void on(PlayerMoveFinished event) {
        final ExplorationPlayer player = event.player();

        // Cell actions (like teleportation) take precedence over aggression
        // and the player may be already in fight (i.e. by walking on the group cell)
        if (event.cell() instanceof TriggerCell || !player.player().isExploring() || !event.cell().map().equals(player.map())) {
            return;
        }

        final MonsterGroup group = service.aggressor(player, event.cell());

        if (group != null) {
            group.startFight(player);
        }
    }

    @Override
    public Class<PlayerMoveFinished> event() {
        return PlayerMoveFinished.class;
    }
}
