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
package fr.quatrevieux.araknemu.game.handler.fight;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.world.entity.fight.ChallengeTemplate;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.KillTarget;
import fr.quatrevieux.araknemu.game.fight.challenge.rule.NoDamageTaken;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.network.game.in.fight.ShowChallengeTargetRequest;
import fr.quatrevieux.araknemu.network.game.out.fight.CellShown;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShowChallengeTargetTest extends FightBaseCase {
    @Test
    void notInFight() {
        assertThrows(ErrorPacket.class, () -> handlePacket(new ShowChallengeTargetRequest(3)));
    }

    @Test
    void withoutChallenges() throws Exception {
        createFight();
        requestStack.clear();

        handlePacket(new ShowChallengeTargetRequest(3));

        requestStack.assertEmpty();
    }

    @Test
    void showTarget() throws Exception {
        Fight fight = createPvmFight();
        FightChallenges challenges = new FightChallenges(fight, player.fighter().team());
        Fighter target = fight.team(1).fighters().stream().findFirst().get();

        FightChallenge withTarget = new FightChallenge(challenges, new ChallengeTemplate(3, "", 20, 20, 4, 1), new KillTarget(true), target, 28, 28);
        challenges.add(withTarget);
        challenges.add(new FightChallenge(challenges, new ChallengeTemplate(17, "", 40, 40, 5, 0), new NoDamageTaken(), null, 50, 50));
        fight.attach(challenges);

        assertEquals("Gd3;1;" + target.id() + ";28;0;28;0", new FightChallengeInfo(withTarget).toString());

        requestStack.clear();
        handlePacket(new ShowChallengeTargetRequest(17));
        requestStack.assertEmpty();

        handlePacket(new ShowChallengeTargetRequest(3));
        requestStack.assertLast(new CellShown(target, target.cell().id()));
    }
}
