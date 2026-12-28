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
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenge;
import fr.quatrevieux.araknemu.game.fight.challenge.FightChallenges;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.map.BattlefieldObject;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.handler.AbstractFightingPacketHandler;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.game.AskExtraInfo;
import fr.quatrevieux.araknemu.network.game.out.fight.AddBuff;
import fr.quatrevieux.araknemu.network.game.out.fight.BeginFight;
import fr.quatrevieux.araknemu.network.game.out.fight.action.ActionEffect;
import fr.quatrevieux.araknemu.network.game.out.fight.battlefield.AddZones;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeInfo;
import fr.quatrevieux.araknemu.network.game.out.fight.challenge.FightChallengeResult;
import fr.quatrevieux.araknemu.network.game.out.fight.turn.FighterTurnOrder;
import fr.quatrevieux.araknemu.network.game.out.fight.turn.StartTurn;
import fr.quatrevieux.araknemu.network.game.out.fight.turn.TurnMiddle;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import fr.quatrevieux.araknemu.network.game.out.game.MapReady;
import fr.quatrevieux.araknemu.network.game.out.game.UpdateCells;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Send the fight state to a player who has loaded the fight map
 *
 * The client asks for the map information after loading the map,
 * which is only done during a fight when a disconnected player comes back into its fight.
 *
 * @see fr.quatrevieux.araknemu.game.fight.reconnection.FightReconnectionService
 */
public final class LoadFightExtraInfo extends AbstractFightingPacketHandler<AskExtraInfo> {
    @Override
    protected void handle(GameSession session, Fight fight, PlayerFighter fighter, AskExtraInfo packet) {
        fighter.send(new AddSprites(fight.fighters().stream().map(Fighter::sprite).collect(Collectors.toList())));

        if (fight.state() instanceof ActiveState) {
            sendActiveFight(fight, fighter);
        }

        fighter.send(new MapReady());
    }

    @Override
    public Class<AskExtraInfo> packet() {
        return AskExtraInfo.class;
    }

    private void sendActiveFight(Fight fight, PlayerFighter fighter) {
        fighter.send(new BeginFight());
        fighter.send(new FighterTurnOrder(fight.turnList()));
        fighter.send(new TurnMiddle(fight.fighters()));

        for (Fighter other : fight.fighters()) {
            for (FightBuff buff : other.buffs()) {
                fighter.send(new AddBuff(buff));
            }

            if (other.hidden()) {
                fighter.send(ActionEffect.fighterHidden(other, other));
            }
        }

        sendBattlefieldObjects(fight, fighter);
        sendChallenges(fight, fighter);

        fight.turnList().current().map(StartTurn::new).ifPresent(fighter::send);
    }

    private void sendBattlefieldObjects(Fight fight, PlayerFighter fighter) {
        final List<AddZones.Zone> zones = new ArrayList<>();
        final List<UpdateCells.Data> cells = new ArrayList<>();

        for (BattlefieldObject object : fight.map().objects()) {
            if (!object.visible(fighter)) {
                continue;
            }

            zones.add(new AddZones.Zone(object.cell().id(), object.size(), object.color()));

            final UpdateCells.PropertyValue<?>[] properties = object.cellsProperties();

            if (properties.length > 0) {
                cells.add(UpdateCells.Data.fromProperties(object.cell().id(), true, properties));
            }
        }

        if (!zones.isEmpty()) {
            fighter.send(new AddZones(zones.toArray(new AddZones.Zone[0])));
        }

        if (!cells.isEmpty()) {
            fighter.send(new UpdateCells(cells.toArray(new UpdateCells.Data[0])));
        }
    }

    private void sendChallenges(Fight fight, PlayerFighter fighter) {
        final FightChallenges challenges = fight.attachment(FightChallenges.class);

        if (challenges == null || challenges.team() != fighter.team()) {
            return;
        }

        for (FightChallenge challenge : challenges.all()) {
            fighter.send(new FightChallengeInfo(challenge));

            if (!challenge.running()) {
                fighter.send(new FightChallengeResult(challenge.id(), challenge.succeeded()));
            }
        }
    }
}
