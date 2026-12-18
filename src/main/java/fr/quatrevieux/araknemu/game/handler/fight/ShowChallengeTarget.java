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

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.handler.AbstractFightingPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.fight.ShowChallengeTargetRequest;
import fr.quatrevieux.araknemu.network.game.out.fight.CellShown;

/**
 * Show the cell of the target of a challenge to the player
 */
public final class ShowChallengeTarget extends AbstractFightingPacketHandler<ShowChallengeTargetRequest> {
    @Override
    public void handle(GameSession session, Fight fight, PlayerFighter fighter, ShowChallengeTargetRequest packet) throws Exception {
        final FightChallenges challenges = fight.attachment(FightChallenges.class);

        if (challenges == null) {
            return;
        }

        for (FightChallenge challenge : challenges.all()) {
            final Fighter target = challenge.target();

            if (challenge.id() == packet.challengeId() && target != null && !target.dead()) {
                fighter.send(new CellShown(target, target.cell().id()));
            }
        }
    }

    @Override
    public Class<ShowChallengeTargetRequest> packet() {
        return ShowChallengeTargetRequest.class;
    }
}
