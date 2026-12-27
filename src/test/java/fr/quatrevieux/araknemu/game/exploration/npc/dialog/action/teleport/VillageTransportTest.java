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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.teleport;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.conquest.Village;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillageTransportTest extends PrismAttackTestCase {
    private Village village;
    private VillageTransport.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        // Village on the subarea 454 (map 10540), owned by Brakmar
        dataSet.pushConquestVillage(new ConquestVillage(454, new int[] {454}, new Position(10540, 123), Alignment.BRAKMARIAN, new int[0], -1, Duration.ofMinutes(10)));
        conquestService.preload(container.get(Logger.class));
        village = conquestService.village(container.get(AreaService.class).get(454));
        factory = new VillageTransport.Factory(conquestService, mapService);
    }

    @Test
    void factory() {
        assertEquals("VILLAGE_TP", factory.type());
        assertInstanceOf(VillageTransport.class, factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")));
    }

    @Test
    void notProposedOnTheCurrentMap() {
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);

        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10340,200")).check(attacker));
        assertTrue(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).check(attacker));
    }

    @Test
    void notProposedToTheOtherAlignments() throws Exception {
        // Owned by Brakmar : refused to the Bontarians, the neutral players and the mercenaries
        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).check(attacker));
        assertTrue(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10340,200")).check(defender));

        attacker.player().properties().alignment().change(Alignment.NEUTRAL);
        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).check(attacker));

        attacker.player().properties().alignment().change(Alignment.MERCENARY);
        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).check(attacker));
    }

    @Test
    void notProposedIntoAReservedSubArea() {
        // The prism room of the village is reserved to its owner
        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10540,200")).check(attacker));
        assertTrue(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10540,200")).check(defender));
    }

    @Test
    void notProposedOnInvalidMap() {
        assertFalse(factory.create(new ResponseAction(1, "VILLAGE_TP", "454,404,200")).check(attacker));
    }

    @Test
    void usedByAnEnemyOfTheOwner() throws Exception {
        stackOf(attacker.player()).clear();

        factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).apply(attacker);

        assertEquals(10340, attacker.player().position().map());
        stackOf(attacker.player()).assertNotContains(Error.class);
    }

    @Test
    void usedByTheOwner() {
        factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10340,200")).apply(defender);

        assertEquals(new Position(10340, 200), defender.player().position());
    }

    @Test
    void neutralVillageAllowsEveryone() {
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);

        factory.create(new ResponseAction(1, "VILLAGE_TP", "454,10342,200")).apply(attacker);

        assertEquals(new Position(10342, 200), attacker.player().position());
    }

    @Test
    void villageCondition() {
        final ConditionParser parser = container.get(ConditionParser.class);

        assertFalse(parser.parse("Pv=454").check(attacker.player()));
        assertTrue(parser.parse("Pv!454").check(attacker.player()));
        assertTrue(parser.parse("Pv=454").check(defender.player()));
        assertTrue(parser.parse("Pv=999").check(attacker.player()));

        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);
        assertTrue(parser.parse("Pv=454").check(attacker.player()));
    }

    @Test
    void unknownVillageAllowsEveryone() {
        factory.create(new ResponseAction(1, "VILLAGE_TP", "999,10342,200")).apply(attacker);

        assertEquals(new Position(10342, 200), attacker.player().position());
    }
}
