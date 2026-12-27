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

package fr.quatrevieux.araknemu.game.conquest.attack;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.prison.PrisonService;
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttacked;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.fight.team.SimpleTeam;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackMessage;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackers;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenders;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenseInformation;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrismAttackServiceTest extends PrismAttackTestCase {
    @Test
    void attack() throws Exception {
        final ExplorationMap map = mapService.load(10340);
        final PrismAttack attack = service.attack(attacker, prism);

        assertNotNull(attack);
        assertSame(attack, service.attack(subArea));
        assertSame(prism, attack.prism());
        assertFalse(service.attackable(prism.entity()));
        assertNull(prism.map());
        assertFalse(map.creatures().contains(prism));
        assertSame(prism, conquestService.gamePrism(subArea));

        final Fight fight = attack.fight();

        assertInstanceOf(PrismType.class, fight.type());
        assertEquals(2, fight.type().id());
        assertInstanceOf(PlacementState.class, fight.state());
        assertTrue(attacker.player().isFighting());
        assertInstanceOf(SimpleTeam.class, attacker.player().fighter().team());
        assertEquals(Alignment.BONTARIAN, attacker.player().fighter().team().alignment());
        assertEquals(Collections.singletonList(attacker.player().fighter()), new ArrayList<>(attack.attackers()));
        assertEquals(7, attack.maxDefenders());

        final PrismTeam team = prismTeam(fight);

        assertSame(attack, team.attack());
        assertEquals(1112, ((MonsterFighter) team.prism()).monster().id());
        assertEquals(1000, team.prism().life().max());
        assertEquals(Alignment.BRAKMARIAN, team.alignment());
        assertTrue(fight.fighters().all().contains(team.prism()));

        stackOf(defender.player()).assertOne(PrismAttackMessage.attacked(10340, map.geolocation()));
        assertSame(attack, ((PrismAttacked) events.get(0)).attack());

        assertNull(service.attack(attacker, prism));
    }

    @Test
    void attackProtectedPrism() {
        setConfigValue("conquest.prism.protection", "1h");

        assertFalse(service.attackable(prism.entity()));
        assertNull(service.attack(attacker, prism));
        requestStack.assertLast(Error.prismProtected());
        assertNotNull(prism.map());
    }

    @Test
    void prismLevelFromItsGrade() throws Exception {
        conquestService.remove(subArea);
        conquestService.place(subArea, Alignment.BRAKMARIAN, new Position(10340, 123), 7);
        prism = conquestService.gamePrism(subArea);

        // Grade 7 : level 4
        assertEquals(4, prism.level());

        final PrismAttack attack = service.attack(attacker, prism);

        assertEquals(4000, prismTeam(attack.fight()).prism().life().max());
    }

    @Test
    void attackTooFar() throws Exception {
        attacker.player().properties().alignment().change(Alignment.NEUTRAL);
        attacker.player().properties().alignment().change(Alignment.BRAKMARIAN);
        conquestService.remove(subArea);
        conquestService.place(subArea, Alignment.BONTARIAN, new Position(10340, 123), 1);
        prism = conquestService.gamePrism(subArea);
        attacker.player().properties().alignment().enablePvp();
        requestStack.clear();

        assertNull(service.attack(attacker, prism));
        requestStack.assertLast(Error.prismTooFar());
    }

    @Test
    void attackTooManyEnemies() {
        defender.player().properties().alignment().enablePvp();

        assertNull(service.attack(attacker, prism));
        requestStack.assertLast(Error.prismAttackTooManyEnemies());
    }

    @Test
    void attackInvalidAttacker() {
        attacker.player().properties().alignment().disablePvp();
        assertNull(service.attack(attacker, prism));

        attacker.player().properties().alignment().change(Alignment.NEUTRAL);
        assertNull(service.attack(attacker, prism));

        requestStack.assertNotContainsPrefix("Im");
        assertNull(service.attack(subArea));
    }

    @Test
    void attackNotOnTheSameMap() {
        defender.player().properties().alignment().change(Alignment.NEUTRAL);
        defender.player().properties().alignment().change(Alignment.BONTARIAN);
        defender.player().properties().alignment().enablePvp();

        assertNull(service.attack(defender, prism));
        assertNull(service.attack(subArea));
    }

    @Test
    void defenseInformation() throws Exception {
        service.sendDefenseInformation(defender.player());
        stackOf(defender.player()).assertLast(PrismDefenseInformation.notAttacked());

        service.sendDefenseInformation(attacker.player());
        requestStack.assertLast(PrismDefenseInformation.noPrism());

        setConfigValue("conquest.prism.attackPreparation", "1m");
        final PrismAttack attack = service.attack(attacker, prism);
        stackOf(defender.player()).clear();

        service.sendDefenseInformation(defender.player());
        stackOf(defender.player()).assertLastMatches("Cp\\+" + Integer.toString(prism.id(), 36) + "\\|1;Bob;.*");
    }

    @Test
    void defendLeaveAndSwitch() throws Exception {
        setConfigValue("conquest.prism.attackPreparation", "1m");
        setConfigValue("conquest.prism.maxDefenders", "1");

        final PrismAttack attack = service.attack(attacker, prism);
        final ExplorationPlayer reservist = makeExplorationPlayer(makeSimpleGamePlayer(10));
        reservist.player().properties().alignment().change(Alignment.BRAKMARIAN);
        reservist.player().properties().alignment().addHonor(500);
        reservist.leave();
        reservist.changeMap(mapService.load(10342), 200);

        assertTrue(service.defend(defender.player()));
        assertFalse(service.defend(defender.player()));
        assertFalse(service.defend(attacker.player()));
        assertTrue(service.defend(reservist.player()));

        assertSame(attack, service.defendedBy(defender.player()));
        assertEquals(Arrays.asList(defender.player(), reservist.player()), attack.defenders());
        assertEquals(Collections.singletonList(defender.player()), attack.fighters());
        assertTrue(attack.isReservist(reservist.player()));

        final Map<GamePlayer, Boolean> expected = new LinkedHashMap<>();
        expected.put(defender.player(), false);
        expected.put(reservist.player(), true);
        stackOf(defender.player()).assertLast(PrismDefenders.add(prism, expected));

        // The reservist has a higher grade : takes the place
        service.switchPlaces(reservist.player(), defender.player().id());
        assertEquals(Collections.singletonList(reservist.player()), attack.fighters());

        // The defender has a lower grade : cannot take back the place
        service.switchPlaces(defender.player(), reservist.player().id());
        assertEquals(Collections.singletonList(reservist.player()), attack.fighters());
        stackOf(defender.player()).assertLast(Error.prismDefenderHigherGrade());

        // A fighter can give its place
        service.switchPlaces(reservist.player(), defender.player().id());
        assertEquals(Collections.singletonList(defender.player()), attack.fighters());

        service.leaveDefense(defender.player());
        assertNull(service.defendedBy(defender.player()));
        assertEquals(Collections.singletonList(reservist.player()), attack.fighters());
    }

    @Test
    void defendersAreTeleportedAndJoinTheFight() throws Exception {
        final PrismAttack attack = service.attack(attacker, prism);
        final Fight fight = attack.fight();

        service.defend(defender.player());

        waitUntil(attack::started);
        waitUntil(() -> defender.player().position().map() == 10340);
        assertFalse(service.defend(defender.player()));

        waitUntilActive(fight);

        assertTrue(defender.player().isFighting());
        assertInstanceOf(PrismTeam.class, defender.player().fighter().team());
        assertEquals(3, fight.fighters().all().size());
    }

    @Test
    void destroyedPrism() throws Exception {
        final PrismAttack attack = service.attack(attacker, prism);
        final Fight fight = attack.fight();

        // Not a defender : loses honour points with PvP enabled
        defender.player().properties().alignment().addHonor(1000);
        defender.player().properties().alignment().enablePvp();

        waitUntilActive(fight);
        stackOf(defender.player()).clear();

        prismTeam(fight).prism().life().kill(attacker.player().fighter());

        waitUntil(() -> service.attack(subArea) == null);
        waitUntil(() -> !fight.alive());

        assertNull(conquestService.prism(subArea));
        assertNull(conquestService.gamePrism(subArea));
        assertEquals(Alignment.NONE, subArea.alignment());
        assertFalse(((PrismAttackFinished) events.get(1)).survived());
        stackOf(defender.player()).assertOne(PrismAttackMessage.died(10340, mapService.load(10340).geolocation()));

        assertEquals(250, attacker.player().properties().alignment().honor());
        assertEquals(990, defender.player().properties().alignment().honor());
    }

    @Test
    void survivedPrism() throws Exception {
        setConfigValue("conquest.prism.maxDefenders", "1");

        final ExplorationPlayer reservist = makeExplorationPlayer(makeSimpleGamePlayer(10));
        reservist.player().properties().alignment().change(Alignment.BRAKMARIAN);
        reservist.leave();
        reservist.changeMap(mapService.load(10342), 200);

        final PrismAttack attack = service.attack(attacker, prism);
        final Fight fight = attack.fight();

        service.defend(defender.player());
        service.defend(reservist.player());
        reservist.player().properties().alignment().enablePvp();

        waitUntilActive(fight);
        stackOf(defender.player()).clear();

        attacker.player().properties().alignment().addHonor(1000);
        attacker.player().fighter().life().kill(attacker.player().fighter());

        waitUntil(() -> service.attack(subArea) == null);
        waitUntil(() -> !fight.alive());

        assertSame(prism, conquestService.gamePrism(subArea));
        assertSame(mapService.load(10340), prism.map());
        assertEquals(Alignment.BRAKMARIAN, subArea.alignment());
        assertTrue(((PrismAttackFinished) events.get(1)).survived());
        stackOf(defender.player()).assertOne(PrismAttackMessage.survived(10340, mapService.load(10340).geolocation()));

        assertEquals(100, reservist.player().properties().alignment().honor());
        assertEquals(990, attacker.player().properties().alignment().honor());

        // The attacker lost in front of an enemy prism : it goes to the prison of Brakmar
        assertTrue(container.get(PrisonService.class).isPrisoner(attacker.player()));
        assertEquals(PrisonService.BRAKMAR_PRISON, attacker.player().position());
        assertFalse(container.get(PrisonService.class).isPrisoner(defender.player()));
    }
}
