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

package fr.quatrevieux.araknemu.game.handler.alignment;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.ConquestWorldViewers;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBalanceRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestBonusRequest;
import fr.quatrevieux.araknemu.network.game.in.alignment.ConquestWorldRequest;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestBalance;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SendConquestTest extends GameBaseCase {
    private ConquestService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushAreas()
            .pushSubAreas()
            .pushMaps()
            .use(Prism.class, ConquestVillage.class, ConquestVillageOwner.class)
        ;

        container.get(AreaService.class).preload(container.get(Logger.class));
        service = container.get(ConquestService.class);

        gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void bonusNotAligned() throws Exception {
        new SendConquestBonus(service).handle(session, new ConquestBonusRequest());

        requestStack.assertLast("CB0,0,0;0,0,0;0,0,0");
    }

    @Test
    void bonus() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);
        gamePlayer().properties().alignment().addHonor(3000);
        requestStack.clear();

        // No player counted : balance of 50%, so a bonus of 4% ; the grade 4 gives a multiplier of 2
        new SendConquestBonus(service).handle(session, new ConquestBonusRequest());

        requestStack.assertLast("CB4,4,4;2,2,2;0,0,0");
    }

    @Test
    void balanceNotAligned() throws Exception {
        handler().handle(session, new ConquestBalanceRequest());

        requestStack.assertLast(new ConquestBalance(0, 0));
    }

    @Test
    void balance() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);
        requestStack.clear();

        handler().handle(session, new ConquestBalanceRequest());
        // No player is counted : the PvP of the player is not enabled
        requestStack.assertLast(new ConquestBalance(50, 50));
    }

    @Test
    void balanceOnExplorationMap() throws Exception {
        explorationPlayer();
        gamePlayer().properties().alignment().change(Alignment.BRAKMARIAN);
        requestStack.clear();

        gamePlayer().properties().alignment().enablePvp();
        requestStack.clear();

        // The exploration player is on the map 10300, of the subarea 440 (not conquerable) : it is not counted
        handler().handle(session, new ConquestBalanceRequest());
        requestStack.assertLast(new ConquestBalance(50, 50));
    }

    @Test
    void world() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);
        service.place(container.get(AreaService.class).get(454), Alignment.BONTARIAN, new Position(10540, 123), 1);
        requestStack.clear();

        new SendConquestWorld(container.get(ConquestWorldViewers.class)).handle(session, new ConquestWorldRequest(true));

        requestStack.assertLast("CW2|5|0|1,-1,0,0,1;2,0,0,0,1;3,1,0,0,1;4,2,0,0,1;454,1,0,10540,0|0|0|");
    }

    @Test
    void worldNotAligned() throws Exception {
        new SendConquestWorld(container.get(ConquestWorldViewers.class)).handle(session, new ConquestWorldRequest(true));

        requestStack.assertLast("CW0|5|0|1,-1,0,0,1;2,0,0,0,1;3,1,0,0,1;4,2,0,0,1;454,-1,0,0,1|0|0|");
    }

    @Test
    void worldWithVillages() throws Exception {
        dataSet.pushSubArea(new SubArea(600, 0, "Village", false, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(601, 12, "Prism room", false, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(603, 46, "Other prism room", false, Alignment.NONE));
        dataSet.pushConquestVillage(new ConquestVillage(601, new int[] {600, 601}, new Position(10540, 123), Alignment.BONTARIAN));
        dataSet.pushConquestVillage(new ConquestVillage(603, new int[] {603}, new Position(10340, 123), Alignment.NEUTRAL));
        container.get(AreaService.class).preload(container.get(Logger.class));
        service.preload(container.get(Logger.class));

        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);
        requestStack.clear();

        new SendConquestWorld(container.get(ConquestWorldViewers.class)).handle(session, new ConquestWorldRequest(true));

        // The villages are identified by the area of their prism room
        requestStack.assertLast("CW1|5|17|1,-1,0,0,1;2,0,0,0,1;3,1,0,0,1;4,2,0,0,1;454,-1,0,0,1|1|2|12,1,0,0;46,0,0,0");
    }

    @Test
    void worldRefreshedWhileTheTabIsOpen() throws Exception {
        ConquestWorldViewers viewers = container.get(ConquestWorldViewers.class);
        container.get(ListenerAggregate.class).register(viewers);

        gamePlayer().properties().alignment().change(Alignment.BONTARIAN);
        new SendConquestWorld(viewers).handle(session, new ConquestWorldRequest(true));
        assertTrue(viewers.viewing(gamePlayer()));
        requestStack.clear();

        service.place(container.get(AreaService.class).get(454), Alignment.BONTARIAN, new Position(10540, 123), 1);
        requestStack.assertLast("CW2|5|0|1,-1,0,0,1;2,0,0,0,1;3,1,0,0,1;4,2,0,0,1;454,1,0,10540,0|0|0|");

        new SendConquestWorld(viewers).handle(session, new ConquestWorldRequest(false));
        assertFalse(viewers.viewing(gamePlayer()));
        requestStack.clear();

        service.remove(container.get(AreaService.class).get(454));
        requestStack.assertNotContainsPrefix("CW");
    }

    @Test
    void worldLeave() throws Exception {
        new SendConquestWorld(container.get(ConquestWorldViewers.class)).handle(session, new ConquestWorldRequest(false));

        requestStack.assertEmpty();
    }

    private SendConquestBalance handler() {
        return new SendConquestBalance(service, container.get(ExplorationMapService.class));
    }
}
