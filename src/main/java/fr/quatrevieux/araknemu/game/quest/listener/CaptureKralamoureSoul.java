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
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.quest.QuestSouls;

import java.util.HashSet;
import java.util.Set;

/**
 * Capture the soul of the giant Kralamoure when the player wins the fight, with the gargantuan perfect soul stone equipped
 *
 * @see QuestSouls#captureKralamoure(fr.quatrevieux.araknemu.game.player.GamePlayer, java.util.Collection)
 */
public final class CaptureKralamoureSoul implements Listener<FightFinished> {
    private final PlayerFighter fighter;
    private final QuestSouls souls;

    public CaptureKralamoureSoul(PlayerFighter fighter, QuestSouls souls) {
        this.fighter = fighter;
        this.souls = souls;
    }

    @Override
    public void on(FightFinished event) {
        if (event.reward().type() != RewardType.WINNER) {
            return;
        }

        final Set<Integer> monsters = new HashSet<>();

        for (Fighter other : fighter.fight().fighters().all()) {
            if (other instanceof MonsterFighter && other.team() != fighter.team()) {
                monsters.add(((MonsterFighter) other).monster().id());
            }
        }

        souls.captureKralamoure(fighter.player(), monsters);
    }

    @Override
    public Class<FightFinished> event() {
        return FightFinished.class;
    }
}
