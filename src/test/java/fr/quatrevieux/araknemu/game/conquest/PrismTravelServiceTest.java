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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.fight.PrismActionsFactories;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.fight.UsePrism;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.PrismDialog;
import fr.quatrevieux.araknemu.game.handler.waypoint.ClosePrism;
import fr.quatrevieux.araknemu.game.handler.waypoint.TravelByPrism;
import fr.quatrevieux.araknemu.network.game.in.waypoint.LeavePrism;
import fr.quatrevieux.araknemu.network.game.in.waypoint.UsePrism.Parser;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.waypoint.PrismList;
import fr.quatrevieux.araknemu.network.game.out.waypoint.PrismListClosed;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The brakmarian prism is on the map 10340. The brakmarian defender is on the map 10342.
 */
class PrismTravelServiceTest extends PrismAttackTestCase {
    private PrismTravelService travelService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        travelService = container.get(PrismTravelService.class);
    }

    @Test
    void openWithoutPvp() throws Exception {
        travelService.open(defender, prism);

        stackOf(defender.player()).assertLast(Error.prismTravelRequiresWings());
        assertFalse(defender.interactions().interacting());
    }

    @Test
    void openWithDishonor() throws Exception {
        defender.player().properties().alignment().enablePvp();
        defender.player().properties().alignment().addDishonor(1);
        travelService.open(defender, prism);

        stackOf(defender.player()).assertLast(Error.prismCantAccess());
        assertFalse(defender.interactions().interacting());
    }

    @Test
    void openEnemyPrism() {
        travelService.open(attacker, prism);

        assertFalse(attacker.interactions().interacting());
    }

    @Test
    void openAndTravel() throws Exception {
        defender.player().properties().alignment().enablePvp();
        travelService.open(defender, prism);

        assertTrue(defender.interactions().is(PrismDialog.class));
        stackOf(defender.player()).assertLast(new PrismList(10340, Collections.singletonMap(10340, new PrismList.Destination(0, false))));

        new TravelByPrism().handle(sessionOf(defender), defender, new fr.quatrevieux.araknemu.network.game.in.waypoint.UsePrism(10340));

        assertFalse(defender.interactions().interacting());
        assertEquals(10340, defender.player().position().map());
    }

    @Test
    void travelUnknownPrism() throws Exception {
        defender.player().properties().alignment().enablePvp();
        travelService.open(defender, prism);

        assertFalse(travelService.travel(defender, prism, 404));
        stackOf(defender.player()).assertLast(Error.prismCantAccess());
        assertEquals(10342, defender.player().position().map());
    }

    @Test
    void close() throws Exception {
        defender.player().properties().alignment().enablePvp();
        travelService.open(defender, prism);

        new ClosePrism().handle(sessionOf(defender), defender, new LeavePrism());

        assertFalse(defender.interactions().interacting());
        stackOf(defender.player()).assertLast(new PrismListClosed());
    }

    @Test
    void attackedPrismIsMarked() throws Exception {
        defender.player().properties().alignment().enablePvp();
        subArea.setAttacked(true);

        assertEquals(Collections.singletonMap(10340, new PrismList.Destination(0, true)), travelService.destinations(defender, prism));
        assertFalse(travelService.travel(defender, prism, 10340));

        subArea.setAttacked(false);
    }

    @Test
    void recall() {
        assertTrue(travelService.recall(defender));
        assertEquals(10340, defender.player().position().map());
    }

    @Test
    void recallWithoutAlliedPrism() throws Exception {
        assertFalse(travelService.recall(attacker));
        requestStack.assertLast(Error.prismCantAccess());

        subArea.setAttacked(true);
        assertFalse(travelService.recall(defender));
        subArea.setAttacked(false);

        conquestService.remove(subArea);
        assertFalse(travelService.recall(defender));
        assertEquals(new Position(10342, 200), defender.player().position());
    }

    @Test
    void usePrismAction() throws Exception {
        defender.player().properties().alignment().enablePvp();
        defender.leave();
        defender.changeMap(mapService.load(10340), 200);

        final ExplorationActionRegistry registry = new ExplorationActionRegistry(new PrismActionsFactories(service, travelService));
        final UsePrism action = (UsePrism) registry.create(defender, ActionType.USE_PRISM, new String[] {Integer.toString(prism.id())});

        assertEquals(512, action.type().id());
        action.start(null);

        assertInstanceOf(PrismDialog.class, defender.interactions().get(PrismDialog.class));

        // Not a prism
        defender.interactions().remove();
        new UsePrism(defender, attacker.id(), travelService).start(null);
        assertFalse(defender.interactions().interacting());
    }

    @Test
    void villagePotions() {
        assertTrue(PrismTravelService.isVillagePotion(7430));
        assertTrue(PrismTravelService.isVillagePotion(9036));
        assertFalse(PrismTravelService.isVillagePotion(PrismTravelService.RECALL_POTION));
        assertFalse(PrismTravelService.isVillagePotion(2542));
    }

    @Test
    void villageRecall() throws Exception {
        pushBrigandinsVillage();

        assertTrue(travelService.villageRecall(defender, 7430));
        assertEquals(10540, defender.player().position().map());
    }

    @Test
    void villageRecallNotOwner() throws Exception {
        final Village village = pushBrigandinsVillage();

        assertFalse(travelService.villageRecall(attacker, 7430));
        requestStack.assertLast(Error.prismCantAccess());
        assertEquals(10340, attacker.player().position().map());

        // A neutral village has no owner
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);
        assertFalse(travelService.villageRecall(defender, 7430));
        assertEquals(new Position(10342, 200), defender.player().position());
    }

    @Test
    void villageRecallUnknownVillage() throws Exception {
        pushBrigandinsVillage();

        // The village of the Zoths is not loaded
        assertFalse(travelService.villageRecall(defender, 9036));
        assertFalse(travelService.villageRecall(defender, 2542));
        assertEquals(new Position(10342, 200), defender.player().position());
    }

    /**
     * The Village des Brigandins (id 81), owned by Brakmar, with its heart on the map 10540
     */
    private Village pushBrigandinsVillage() throws Exception {
        dataSet.pushSubArea(new SubArea(81, 46, "Village des Brigandins", true, Alignment.NONE));
        dataSet.pushConquestVillage(new ConquestVillage(81, new int[] {81}, new Position(10540, 123), Alignment.BRAKMARIAN, new int[0], -1, Duration.ofMinutes(10)));
        conquestService.preload(container.get(Logger.class));

        return conquestService.villages().iterator().next();
    }

    @Test
    void parsers() {
        assertEquals("Wp", new Parser().code());
        assertEquals(10340, new Parser().parse("10340").mapId());
        assertEquals("Ww", new LeavePrism.Parser().code());
    }

    private fr.quatrevieux.araknemu.network.game.GameSession sessionOf(fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer player) throws Exception {
        final java.lang.reflect.Field field = fr.quatrevieux.araknemu.game.player.GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return (fr.quatrevieux.araknemu.network.game.GameSession) field.get(player.player());
    }
}
