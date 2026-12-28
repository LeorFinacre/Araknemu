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

import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.reconnection.event.FighterDisconnected;
import fr.quatrevieux.araknemu.game.handler.event.Disconnected;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.game.CreateGameRequest;
import fr.quatrevieux.araknemu.network.game.out.fight.RejoinFight;
import fr.quatrevieux.araknemu.network.game.out.game.GameCreated;
import fr.quatrevieux.araknemu.network.game.out.game.MapData;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.StopLifeTimer;
import fr.quatrevieux.araknemu.common.account.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FightReconnectionServiceTest extends FightBaseCase {
    private Fight fight;
    private PlayerFighter fighter;
    private FightReconnectionService service;

    private GameSession newSession;
    private SendingRequestStack newRequests;
    private GamePlayer newPlayer;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        service = container.get(FightReconnectionService.class);

        fight = fightBuilder()
            .addSelf(fb -> fb.cell(185))
            .addAlly(fb -> fb.cell(186))
            .addEnemy(fb -> fb.player(other).cell(150))
            .build(true)
        ;

        fight.register(new ReconnectionModule(fight, service));
        fighter = (PlayerFighter) fight.team(0).fighters().stream().filter(f -> ((PlayerFighter) f).player() == player).findFirst().get();
        fight.nextState();

        // The player is disconnected
        fight.execute(() -> fight.dispatch(new FighterDisconnected(fighter)));
        flush();
        player.dispatch(new Disconnected());
        session.account().detach();

        // Then connects again on a new session
        newSession = server.createSession();
        newRequests = new SendingRequestStack((DummyChannel) newSession.channel());

        final GameAccount account = new GameAccount(
            new Account(1, "toto", "", "bob", EnumSet.noneOf(Permission.class), "my question", "my response"),
            container.get(AccountService.class),
            configuration.id()
        );
        account.attach(newSession);

        newPlayer = container.get(PlayerService.class).load(newSession, account, player.id());
        newPlayer.register(newSession);
    }

    @Test
    void fighter() {
        assertSame(fighter, service.fighter(player.id()));
        assertNull(service.fighter(other.id()));
    }

    @Test
    void reattach() throws Exception {
        service.reattach(fighter, newPlayer, newSession);
        flush();

        assertSame(newPlayer, fighter.player());
        assertSame(fighter, service.fighter(player.id()));

        // Packets are not sent until the fight is joined
        fighter.send("test");
        newRequests.assertEmpty();
    }

    @Test
    void reattachWhenFighterHasLeftShouldCloseTheSession() throws Exception {
        service.forget(fighter);

        service.reattach(fighter, newPlayer, newSession);
        flush();

        assertSame(player, fighter.player());
        assertFalse(newSession.channel().isAlive());
    }

    @Test
    void reattachOtherCharacterShouldFail() {
        assertThrows(IllegalArgumentException.class, () -> fighter.reattach(other));
    }

    @Test
    void rejoinNotWaitedPlayer() {
        assertFalse(service.rejoin(other, () -> {}));
    }

    @Test
    void rejoin() throws Exception {
        final AtomicBoolean fallback = new AtomicBoolean();

        service.reattach(fighter, newPlayer, newSession);
        assertTrue(service.rejoin(newPlayer, () -> fallback.set(true)));
        flush();

        assertFalse(fallback.get());
        assertNull(service.fighter(player.id()));
        assertNull(fighter.attachment(DisconnectedFighter.class));
        assertSame(newPlayer, fighter.player());
        assertSame(fighter, newSession.fighter());
        assertTrue(newPlayer.isFighting());

        newRequests.assertOne(new GameCreated(CreateGameRequest.Type.EXPLORATION));
        newRequests.assertOne(new MapData(container.get(ExplorationMapService.class).load(fight.map().id())));
        newRequests.assertOne(new RejoinFight(fight));
        newRequests.assertOne(new StopLifeTimer());
        newRequests.assertOne(Error.fighterReconnected("Bob"));
    }

    @Test
    void rejoinWithoutReattachShouldAttachThePlayer() throws Exception {
        assertTrue(service.rejoin(newPlayer, () -> {}));
        flush();

        assertSame(newPlayer, fighter.player());
        assertSame(fighter, newSession.fighter());
        newRequests.assertOne(new RejoinFight(fight));
    }

    @Test
    void rejoinWhenFightIsNoLongerAliveShouldCallFallback() throws Exception {
        final AtomicBoolean fallback = new AtomicBoolean();

        service.reattach(fighter, newPlayer, newSession);
        flush();
        fight.cancel(true);
        assertFalse(service.rejoin(newPlayer, () -> fallback.set(true)), "The fighter is forgotten when it leaves the fight");

        // Simulate a fight destroyed without the fighter being forgotten
        service.keep(fighter);
        assertTrue(service.rejoin(newPlayer, () -> fallback.set(true)));
        flush();

        assertTrue(fallback.get());
    }

    private void flush() throws Exception {
        executor.submit(() -> {}).get();
        executor.submit(() -> {}).get();
    }
}
