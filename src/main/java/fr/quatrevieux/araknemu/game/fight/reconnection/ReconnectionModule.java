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

package fr.quatrevieux.araknemu.game.fight.reconnection;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.fighter.PlayableFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.module.FightModule;
import fr.quatrevieux.araknemu.game.fight.reconnection.event.FighterDisconnected;
import fr.quatrevieux.araknemu.game.fight.reconnection.listener.ForgetFighterOnFightFinished;
import fr.quatrevieux.araknemu.game.fight.reconnection.listener.ForgetFighterOnFightLeaved;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.fight.state.LeavableState;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.fight.turn.event.TurnStarted;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Keep the fighters of disconnected players into an active fight
 *
 * The turns of a disconnected fighter are passed, and it leaves the fight after missing too many turns.
 * During the placement, the disconnected fighters still leave the fight.
 *
 * @see FightReconnectionService
 */
public final class ReconnectionModule implements FightModule {
    private final Fight fight;
    private final FightReconnectionService service;

    public ReconnectionModule(Fight fight, FightReconnectionService service) {
        this.fight = fight;
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<FighterDisconnected>() {
                @Override
                public void on(FighterDisconnected event) {
                    keep(event.fighter());
                }

                @Override
                public Class<FighterDisconnected> event() {
                    return FighterDisconnected.class;
                }
            },
            new Listener<TurnStarted>() {
                @Override
                public void on(TurnStarted event) {
                    passTurn(event.turn());
                }

                @Override
                public Class<TurnStarted> event() {
                    return TurnStarted.class;
                }
            },
            new Listener<FightStopped>() {
                @Override
                public void on(FightStopped event) {
                    service.forget(fight);
                }

                @Override
                public Class<FightStopped> event() {
                    return FightStopped.class;
                }
            },
        };
    }

    private void keep(PlayerFighter fighter) {
        final int maxMissedTurns = service.maxMissedTurns();

        if (maxMissedTurns <= 0 || !(fight.state() instanceof ActiveState) || fighter.dead()) {
            return;
        }

        fighter.attach(new DisconnectedFighter());
        fighter.dispatcher().add(new ForgetFighterOnFightLeaved(fighter, service));
        fighter.dispatcher().add(new ForgetFighterOnFightFinished(fighter, service));
        service.keep(fighter);

        fight.send(Error.fighterDisconnected(fighter.player().name(), maxMissedTurns));

        fight.turnList().current()
            .filter(turn -> turn.fighter() == fighter)
            .ifPresent(turn -> fight.execute(turn::stop))
        ;
    }

    private void passTurn(FightTurn turn) {
        final PlayableFighter fighter = turn.fighter();
        final DisconnectedFighter disconnected = fighter.attachment(DisconnectedFighter.class);

        if (!(fighter instanceof PlayerFighter) || disconnected == null) {
            return;
        }

        final int remainingTurns = service.maxMissedTurns() - disconnected.miss();

        if (remainingTurns <= 0) {
            fight.execute(() -> fight.ifState(LeavableState.class, state -> state.leave((PlayerFighter) fighter)));
            return;
        }

        fight.send(Information.disconnectedFighterRemainingTurns(((PlayerFighter) fighter).player().name(), remainingTurns));
        fight.execute(turn::stop);
    }
}
