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

package fr.quatrevieux.araknemu.game.quest.listener;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.world.entity.quest.QuestObjective;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.quest.QuestService;

import java.util.HashMap;
import java.util.Map;

/**
 * Validate the "defeat monsters in a single fight" objectives when the player wins a fight,
 * and the "fight monsters" objectives at the end of the fight, whether it is won or lost
 */
public final class ValidateFightObjectives implements Listener<FightFinished> {
    private final PlayerFighter fighter;
    private final QuestService service;

    public ValidateFightObjectives(PlayerFighter fighter, QuestService service) {
        this.fighter = fighter;
        this.service = service;
    }

    @Override
    public void on(FightFinished event) {
        final boolean winner = event.reward().type() == RewardType.WINNER;
        final Map<Integer, Integer> opponents = new HashMap<>();

        for (Fighter other : fighter.fight().fighters().all()) {
            if (other instanceof MonsterFighter && other.team() != fighter.team()) {
                opponents.merge(((MonsterFighter) other).monster().id(), 1, Integer::sum);
            }
        }

        for (QuestObjective objective : service.pendingObjectives(fighter.player())) {
            if (objective.type() != QuestObjective.FIGHT_MONSTERS && (!winner || objective.type() != QuestObjective.KILL_MONSTERS_IN_FIGHT)) {
                continue;
            }

            final int monster = QuestService.intParameter(objective, 0, -1);
            final int count = Math.max(QuestService.intParameter(objective, 1, 1), 1);

            if (opponents.getOrDefault(monster, 0) >= count) {
                service.complete(fighter.player(), objective.id());
            }
        }
    }

    @Override
    public Class<FightFinished> event() {
        return FightFinished.class;
    }
}
