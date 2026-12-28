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

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.event.FightLeaved;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.reconnection.event.FighterDisconnected;
import fr.quatrevieux.araknemu.game.fight.turn.FightTurn;
import fr.quatrevieux.araknemu.game.fight.turn.event.TurnStarted;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReconnectionModuleTest extends FightBaseCase {
    private Fight fight;
    private PlayerFighter fighter;
    private FightReconnectionService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        setConfigValue("fight.reconnection.maxMissedTurns", "3");
        service = container.get(FightReconnectionService.class);

        fight = fightBuilder()
            .addSelf(fb -> fb.cell(185))
            .addAlly(fb -> fb.cell(186))
            .addEnemy(fb -> fb.player(other).cell(150))
            .build(true)
        ;

        fight.register(new ReconnectionModule(fight, service));
        fighter = (PlayerFighter) fight.team(0).fighters().stream().filter(f -> ((PlayerFighter) f).player() == player).findFirst().get();
    }

    @Test
    void disconnectedDuringPlacementShouldNotBeKept() throws Exception {
        disconnect(fighter);

        assertNull(fighter.attachment(DisconnectedFighter.class));
        assertNull(service.fighter(player.id()));
    }

    @Test
    void disconnectedWithDisabledReconnectionShouldNotBeKept() throws Exception {
        setConfigValue("fight.reconnection.maxMissedTurns", "0");
        fight.nextState();

        disconnect(fighter);

        assertNull(fighter.attachment(DisconnectedFighter.class));
        assertNull(service.fighter(player.id()));
    }

    @Test
    void deadFighterShouldNotBeKept() throws Exception {
        fight.nextState();
        fighter.life().kill(fighter);

        disconnect(fighter);

        assertNull(fighter.attachment(DisconnectedFighter.class));
        assertNull(service.fighter(player.id()));
    }

    @Test
    void disconnectedDuringActiveFightShouldBeKept() throws Exception {
        fight.nextState();
        requestStack.clear();

        disconnect(fighter);

        assertNotNull(fighter.attachment(DisconnectedFighter.class));
        assertSame(fighter, service.fighter(player.id()));
        assertTrue(fight.fighters().all().contains(fighter));
        requestStack.assertOne(Error.fighterDisconnected("Bob", 3));
    }

    @Test
    void disconnectedOnItsTurnShouldStopTheTurn() throws Exception {
        fight.nextState();
        Thread.sleep(250); // Wait for start turn

        final PlayerFighter current = (PlayerFighter) fight.turnList().currentFighter();

        disconnect(current);
        Thread.sleep(100);

        assertNotSame(current, fight.turnList().currentFighter());
    }

    @Test
    void turnOfDisconnectedFighterShouldBePassed() throws Exception {
        fight.nextState();
        disconnect(fighter);
        requestStack.clear();

        fight.dispatch(new TurnStarted(new FightTurn(fighter, fight, Duration.ofSeconds(30))));
        flush();

        assertEquals(1, fighter.attachment(DisconnectedFighter.class).missedTurns());
        requestStack.assertOne(Information.disconnectedFighterRemainingTurns("Bob", 2));
        assertTrue(fight.fighters().all().contains(fighter));
    }

    @Test
    void turnOfConnectedFighterShouldBeIgnored() throws Exception {
        fight.nextState();
        requestStack.clear();

        fight.dispatch(new TurnStarted(new FightTurn(fighter, fight, Duration.ofSeconds(30))));
        flush();

        requestStack.assertNotContainsPrefix("Im0162");
    }

    @Test
    void disconnectedFighterShouldLeaveAfterTooManyMissedTurns() throws Exception {
        fight.nextState();
        disconnect(fighter);

        for (int i = 0; i < 3; ++i) {
            fight.dispatch(new TurnStarted(new FightTurn(fighter, fight, Duration.ofSeconds(30))));
            flush();
        }

        assertFalse(fight.fighters().all().contains(fighter));
        assertTrue(fighter.dead());
    }

    @Test
    void fightLeavedShouldForgetTheFighter() throws Exception {
        fight.nextState();
        disconnect(fighter);

        fighter.dispatcher().dispatch(new FightLeaved());

        assertNull(service.fighter(player.id()));
    }

    @Test
    void fightStoppedShouldForgetItsFighters() throws Exception {
        fight.nextState();
        disconnect(fighter);

        fight.dispatch(new FightStopped(fight));

        assertNull(service.fighter(player.id()));
    }

    private void disconnect(PlayerFighter fighter) throws Exception {
        fight.execute(() -> fight.dispatch(new FighterDisconnected(fighter)));
        flush();
    }

    private void flush() throws Exception {
        // The fight executor is single threaded : the task is executed after all the pending ones
        executor.submit(() -> {}).get();
        executor.submit(() -> {}).get();
    }
}
