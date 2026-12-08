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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.marriage;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.condition.CheckCondition;
import fr.quatrevieux.araknemu.game.player.spouse.MarriageService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarriageActionsTest extends GameBaseCase {
    private ExplorationPlayer player;
    private MarriageService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        service = Mockito.mock(MarriageService.class);
        requestStack.clear();
    }

    @Test
    void marryFactory() {
        assertEquals("MARRY", new Marry.Factory(service).type());
    }

    @Test
    void marryOnlyForNotMarriedPlayers() {
        Action action = new Marry.Factory(service).create(new ResponseAction(1, "MARRY", ""));

        assertTrue(action.check(player));

        player.player().properties().spouse().marry(42);
        assertFalse(action.check(player));
    }

    @Test
    void divorce() {
        Action action = new Divorce.Factory(service).create(new ResponseAction(1, "DIVORCE", ""));
        assertEquals("DIVORCE", new Divorce.Factory(service).type());

        assertFalse(action.check(player));

        player.player().properties().spouse().marry(42);
        player.inventory().addKamas(MarriageService.DIVORCE_COST);
        long kamas = player.inventory().kamas();

        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(kamas - MarriageService.DIVORCE_COST, player.inventory().kamas());
        requestStack.assertOne(Information.kamasLost(MarriageService.DIVORCE_COST));
        Mockito.verify(service).divorce(player.player());
    }

    @Test
    void divorceNotEnoughKamas() {
        player.player().properties().spouse().marry(42);
        player.inventory().removeKamas(player.inventory().kamas());

        assertFalse(new Divorce(service).check(player));
    }

    @Test
    void condition() {
        CheckCondition.Factory factory = new CheckCondition.Factory(container.get(ConditionParser.class));
        Action action = factory.create(new ResponseAction(1, "CONDITION", "PR=1"));

        assertEquals("CONDITION", factory.type());
        assertFalse(action.check(player));

        player.player().properties().spouse().marry(42);
        assertTrue(action.check(player));

        action.apply(player);
        requestStack.assertEmpty();
    }
}
