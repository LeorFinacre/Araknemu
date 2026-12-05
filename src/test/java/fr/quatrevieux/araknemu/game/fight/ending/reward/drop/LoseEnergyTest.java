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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.LoseEnergy;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoseEnergyTest extends FightBaseCase {
    private Fight fight;
    private PlayerFighter fighter;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        fight = createPvmFight();
        fight.nextState();

        fighter = player.fighter();
        requestStack.clear();
    }

    private LoseEnergy action(double pointsPerLevel, double rate) {
        return new LoseEnergy(() -> container.get(EnergyService.class), pointsPerLevel, rate);
    }

    @Test
    void pvm() {
        action(LoseEnergy.PVM, 1).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        int lost = (int) Math.round(fighter.level() * 6.25);

        assertEquals(10000 - lost, player.properties().energy().current());
        requestStack.assertLast(Information.energyLost(lost));
    }

    @Test
    void taxCollectorWithRate() {
        action(LoseEnergy.TAX_COLLECTOR, 0.5).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        assertEquals(10000 - fighter.level() * 10, player.properties().energy().current());
    }

    @Test
    void disabled() {
        action(LoseEnergy.PVM, 0).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        assertEquals(10000, player.properties().energy().current());
        requestStack.assertEmpty();
    }

    @Test
    void allEnergyLostShouldBecomeTomb() {
        player.properties().energy().remove(9990);

        action(LoseEnergy.PVM, 1).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        assertEquals(0, player.properties().energy().current());
        assertTrue(player.properties().energy().tomb());
    }

    @Test
    void applyOnMonster() {
        MonsterFighter monster = (MonsterFighter) fight.team(1).fighters().stream().findFirst().get();

        action(LoseEnergy.PVM, 1).apply(new DropReward(RewardType.LOOSER, monster, Collections.emptyList()), monster);

        assertEquals(10000, player.properties().energy().current());
    }
}
