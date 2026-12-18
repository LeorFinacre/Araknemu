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

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.LoseFeatEnergy;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.player.energy.EnergyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoseFeatEnergyTest extends FightBaseCase {
    private PlayerFighter loser;
    private LoseFeatEnergy action;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        final Fight fight = createFight();
        fight.nextState();

        loser = player.fighter();
        action = new LoseFeatEnergy(() -> container.get(EnergyService.class));
        requestStack.clear();
    }

    @Test
    void winnerWithoutFeat() {
        action.apply(new DropReward(RewardType.LOOSER, loser, Collections.emptyList()), loser);

        assertEquals(10000, player.properties().energy().current());
    }

    @Test
    void winnerWithWeakeningFeat() {
        other.properties().alignment().change(Alignment.BONTARIAN);
        other.properties().alignment().joinOrder(2); // Coeur Vaillant
        other.properties().alignment().setLevel(40); // Affaiblissement 400

        action.apply(new DropReward(RewardType.LOOSER, loser, Collections.emptyList()), loser);

        assertEquals(9600, player.properties().energy().current());
    }

    @Test
    void winnerWithExtraEnergyLossFeat() {
        other.properties().alignment().change(Alignment.MERCENARY);
        other.properties().alignment().setLevel(20); // Perte d'énergie 1500

        action.apply(new DropReward(RewardType.LOOSER, loser, Collections.emptyList()), loser);

        assertEquals(8500, player.properties().energy().current());
    }

    @Test
    void featOfTeammateIgnored() {
        player.properties().alignment().change(Alignment.MERCENARY);
        player.properties().alignment().setLevel(100);

        action.apply(new DropReward(RewardType.LOOSER, loser, Collections.emptyList()), loser);

        assertEquals(10000, player.properties().energy().current());
    }
}
