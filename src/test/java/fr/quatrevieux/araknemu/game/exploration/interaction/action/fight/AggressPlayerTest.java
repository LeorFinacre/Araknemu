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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.fight;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.type.PvpType;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AggressPlayerTest extends GameBaseCase {
    private ExplorationPlayer current;
    private ExplorationPlayer other;
    private PlayerAlignment alignment;
    private PlayerAlignment otherAlignment;
    private FightService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();

        current = explorationPlayer();
        other = new ExplorationPlayer(makeOtherPlayer(45));
        service = container.get(FightService.class);

        current.changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        other.changeMap(current.map(), 125);

        alignment = current.player().properties().alignment();
        otherAlignment = other.player().properties().alignment();

        alignment.change(Alignment.BONTARIAN);
        otherAlignment.change(Alignment.BRAKMARIAN);
        otherAlignment.enablePvp();
        requestStack.clear();
    }

    @Test
    void neutralCannotAggress() {
        alignment.change(Alignment.NEUTRAL);
        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        requestStack.assertLast(new GameActionResponse("", ActionType.JOIN_FIGHT, "1", "h"));
        assertTrue(service.fightsByMap(10340).isEmpty());
    }

    @Test
    void sameAlignment() {
        otherAlignment.change(Alignment.BONTARIAN);
        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        requestStack.assertLast(new GameActionResponse("", ActionType.JOIN_FIGHT, "1", "h"));
    }

    @Test
    void otherPlayerIsBusy() {
        Interaction interaction = Mockito.mock(Interaction.class);
        Mockito.when(interaction.start()).thenReturn(interaction);
        other.interactions().start(interaction);

        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        requestStack.assertLast(new GameActionResponse("", ActionType.JOIN_FIGHT, "1", "z"));
    }

    @Test
    void notOnMap() {
        current.leave();
        requestStack.clear();

        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        requestStack.assertEmpty();
    }

    @Test
    void self() {
        new AggressPlayer(current, current.id(), service).start(new ActionQueue());

        requestStack.assertEmpty();
    }

    @Test
    void success() {
        AggressPlayer action = new AggressPlayer(current, other.id(), service);

        assertSame(current, action.performer());
        assertSame(ActionType.AGGRESS, action.type());
        assertEquals(other.id(), action.arguments()[0]);

        action.start(new ActionQueue());

        requestStack.assertOne(new GameActionResponse(action));

        assertTrue(alignment.pvpEnabled());
        assertEquals(0, alignment.dishonor());

        List<Fight> fights = new ArrayList<>(service.fightsByMap(10340));

        assertEquals(1, fights.size());
        assertInstanceOf(PvpType.class, fights.get(0).type());
        assertTrue(fights.get(0).teams().stream().anyMatch(team -> team.alignment() == Alignment.BONTARIAN));
        assertTrue(fights.get(0).teams().stream().anyMatch(team -> team.alignment() == Alignment.BRAKMARIAN));
        assertTrue(current.player().isFighting());
        assertTrue(other.player().isFighting());
    }

    @Test
    void aggressPlayerWithoutPvpGivesDishonor() {
        otherAlignment.disablePvp();

        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        requestStack.assertOne(Information.dishonorableFight(1));
        assertEquals(1, alignment.dishonor());
    }

    @Test
    void aggressNeutralGivesDishonor() {
        otherAlignment.change(Alignment.NEUTRAL);

        new AggressPlayer(current, other.id(), service).start(new ActionQueue());

        assertEquals(1, alignment.dishonor());
        assertEquals(1, service.fightsByMap(10340).size());
    }
}
