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

package fr.quatrevieux.araknemu.game.conquest.prison;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner;
import fr.quatrevieux.araknemu.data.living.repository.conquest.PrisonerRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.map.FightMap;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrisonServiceTest extends PrismAttackTestCase {
    private static final Instant NOW = Instant.parse("2026-12-23T10:00:00Z");

    private PrisonService prison;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        prison = at(NOW);
    }

    private PrisonService at(Instant instant) {
        final PrisonService service = new PrisonService(
            container.get(PrisonerRepository.class),
            mapService,
            conquestService,
            Clock.fixed(instant, ZoneOffset.UTC)
        );

        service.preload(container.get(Logger.class));

        return service;
    }

    @Test
    void prisonPositions() {
        assertEquals(PrisonService.BONTA_PRISON, PrisonService.prison(Alignment.BONTARIAN));
        assertEquals(PrisonService.BRAKMAR_PRISON, PrisonService.prison(Alignment.BRAKMARIAN));
        assertNull(PrisonService.prison(Alignment.NEUTRAL));
        assertNull(PrisonService.prison(Alignment.NONE));
    }

    @Test
    void sentenceAndBail() {
        assertEquals(Duration.ofMinutes(2), PrisonService.sentence(0));
        assertEquals(Duration.ofMinutes(2), PrisonService.sentence(1));
        assertEquals(Duration.ofMinutes(20), PrisonService.sentence(2));
        assertEquals(Duration.ofMinutes(80), PrisonService.sentence(8));
        assertNull(PrisonService.sentence(9));
        assertNull(PrisonService.sentence(10));

        assertEquals(1000, PrisonService.bail(0));
        assertEquals(1000, PrisonService.bail(1));
        assertEquals(2000, PrisonService.bail(2));
        assertEquals(128000, PrisonService.bail(8));
        assertEquals(-1, PrisonService.bail(9));
        assertEquals(-1, PrisonService.bail(10));
    }

    @Test
    void imprison() {
        assertFalse(prison.isPrisoner(attacker.player()));
        assertTrue(prison.imprison(attacker.player(), Alignment.BRAKMARIAN));

        assertTrue(prison.isPrisoner(attacker.player()));
        assertEquals(PrisonService.BRAKMAR_PRISON, attacker.player().position());

        final Prisoner prisoner = container.get(PrisonerRepository.class).get(new Prisoner(attacker.player().id(), Alignment.NONE, Instant.EPOCH));

        assertEquals(Alignment.BRAKMARIAN, prisoner.prison());
        assertEquals(NOW, prisoner.imprisonmentDate());

        // Loaded by another instance
        assertTrue(at(NOW).isPrisoner(attacker.player()));
        assertFalse(at(NOW).isPrisoner(defender.player()));
    }

    @Test
    void imprisonWithoutPrison() {
        assertFalse(prison.imprison(attacker.player(), Alignment.NEUTRAL));
        assertFalse(prison.isPrisoner(attacker.player()));
    }

    @Test
    void leaveAfterTheSentence() {
        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);

        assertFalse(prison.canLeave(attacker.player()));
        assertFalse(prison.leave(attacker));
        assertFalse(at(NOW.plusSeconds(119)).canLeave(attacker.player()));
        assertFalse(prison.canLeave(defender.player()));

        final PrisonService later = at(NOW.plusSeconds(120));

        assertTrue(later.canLeave(attacker.player()));
        assertTrue(later.leave(attacker));

        assertFalse(later.isPrisoner(attacker.player()));
        assertFalse(at(NOW).isPrisoner(attacker.player()));
        assertEquals(attacker.player().savedPosition().map(), attacker.player().position().map());
        assertFalse(later.release(attacker));
    }

    @Test
    void sentenceDependsOnTheGrade() {
        attacker.player().properties().alignment().addHonor(2000);
        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);

        final int grade = attacker.player().properties().alignment().grade();
        assertTrue(grade > 1);

        assertFalse(at(NOW.plus(Duration.ofMinutes(10L * grade - 1))).canLeave(attacker.player()));
        assertTrue(at(NOW.plus(Duration.ofMinutes(10L * grade))).canLeave(attacker.player()));
    }

    @Test
    void payBail() {
        emptyKamas();
        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);

        attacker.inventory().addKamas(999);
        assertFalse(prison.canPayBail(attacker.player()));
        assertFalse(prison.payBail(attacker));

        attacker.inventory().addKamas(501);
        assertTrue(prison.canPayBail(attacker.player()));
        assertTrue(prison.payBail(attacker));

        assertEquals(500, attacker.inventory().kamas());
        assertFalse(prison.isPrisoner(attacker.player()));
        assertFalse(prison.canPayBail(attacker.player()));
    }

    @Test
    void lifeSentence() {
        attacker.player().properties().alignment().addHonor(17500); // grade 9
        attacker.inventory().addKamas(1000000);
        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);

        assertFalse(prison.canPayBail(attacker.player()));
        assertFalse(at(NOW.plus(Duration.ofDays(10))).canLeave(attacker.player()));

        // Only freed by someone else
        assertTrue(prison.release(attacker));
        assertFalse(prison.isPrisoner(attacker.player()));
    }

    @Test
    void prismFightPrison() throws Exception {
        final PlayerFighter fighter = mock(PlayerFighter.class);
        final Fight fight = mock(Fight.class);

        when(fighter.fight()).thenReturn(fight);
        when(fighter.player()).thenReturn(attacker.player());
        when(fight.teams()).thenReturn(Collections.emptyList());

        assertNull(prison.prismFightPrison(fighter));

        final fr.quatrevieux.araknemu.game.fight.team.PrismTeam teamBRAKMARIAN = mockPrismTeam(Alignment.BRAKMARIAN);
        when(fight.teams()).thenReturn(Collections.singletonList(teamBRAKMARIAN));
        assertEquals(Alignment.BRAKMARIAN, prison.prismFightPrison(fighter));

        final fr.quatrevieux.araknemu.game.fight.team.PrismTeam teamBONTARIAN = mockPrismTeam(Alignment.BONTARIAN);
        when(fight.teams()).thenReturn(Collections.singletonList(teamBONTARIAN));
        assertNull(prison.prismFightPrison(fighter));

        // Not aligned
        attacker.player().properties().alignment().change(Alignment.NEUTRAL);
        final fr.quatrevieux.araknemu.game.fight.team.PrismTeam otherTeam = mockPrismTeam(Alignment.BRAKMARIAN);
        when(fight.teams()).thenReturn(Collections.singletonList(otherTeam));
        assertNull(prison.prismFightPrison(fighter));
    }

    @Test
    void aggressionPrison() throws Exception {
        final ExplorationMapService mapService = mock(ExplorationMapService.class);
        final ExplorationMap map = mock(ExplorationMap.class);
        final PlayerFighter fighter = mock(PlayerFighter.class);
        final Fight fight = mock(Fight.class);
        final FightMap fightMap = mock(FightMap.class);
        final PrisonService service = new PrisonService(container.get(PrisonerRepository.class), mapService, conquestService, Clock.systemUTC());

        when(fighter.fight()).thenReturn(fight);
        when(fighter.player()).thenReturn(attacker.player());
        when(fight.map()).thenReturn(fightMap);
        when(fightMap.id()).thenReturn(123);
        when(mapService.load(123)).thenReturn(map);

        // Enemy city
        when(map.subArea()).thenReturn(subArea(new SubArea(1000, 0, "Brakmar", false, Alignment.BRAKMARIAN)));
        assertEquals(Alignment.BRAKMARIAN, service.aggressionPrison(fighter));

        // Own city
        when(map.subArea()).thenReturn(subArea(new SubArea(1000, 0, "Bonta", false, Alignment.BONTARIAN)));
        assertNull(service.aggressionPrison(fighter));

        // Neutral zone
        when(map.subArea()).thenReturn(subArea(new SubArea(1000, 0, "Astrub", false, Alignment.NEUTRAL)));
        assertNull(service.aggressionPrison(fighter));

        // Conquered sub area which is not a village
        when(map.subArea()).thenReturn(subArea(new SubArea(1000, 0, "Plaine", true, Alignment.BRAKMARIAN)));
        assertNull(service.aggressionPrison(fighter));
    }

    private void emptyKamas() {
        if (attacker.inventory().kamas() > 0) {
            attacker.inventory().removeKamas(attacker.inventory().kamas());
        }
    }

    private ExplorationSubArea subArea(SubArea entity) {
        return new ExplorationSubArea(entity, subArea.area());
    }

    private fr.quatrevieux.araknemu.game.fight.team.PrismTeam mockPrismTeam(Alignment alignment) {
        final fr.quatrevieux.araknemu.game.fight.team.PrismTeam team = mock(fr.quatrevieux.araknemu.game.fight.team.PrismTeam.class);

        when(team.alignment()).thenReturn(alignment);

        return team;
    }
    @Test
    void free() {
        prison.imprison(attacker.player(), Alignment.BRAKMARIAN);
        final Position position = attacker.player().position();

        assertFalse(prison.free(attacker.player(), Alignment.BONTARIAN));
        assertTrue(prison.isPrisoner(attacker.player()));

        assertTrue(prison.free(attacker.player(), Alignment.BRAKMARIAN));
        assertFalse(prison.isPrisoner(attacker.player()));
        assertFalse(at(NOW).isPrisoner(attacker.player()));

        // Not moved : the player must leave the prison by itself
        assertEquals(position, attacker.player().position());
        assertFalse(prison.free(attacker.player(), Alignment.BRAKMARIAN));
    }

    @Test
    void cemeteryIsThePhoenixRoomOfThePrison() {
        final ExplorationMapService mapService = mock(ExplorationMapService.class);
        final ExplorationMap bonta = mock(ExplorationMap.class);
        final ExplorationMap brakmar = mock(ExplorationMap.class);

        when(mapService.load(8316)).thenReturn(bonta);
        when(mapService.load(8320)).thenReturn(brakmar);

        final PrisonService service = new PrisonService(container.get(PrisonerRepository.class), mapService, conquestService, Clock.fixed(NOW, ZoneOffset.UTC));
        service.preload(container.get(Logger.class));

        assertNull(service.cemetery(attacker));

        service.imprison(attacker.player(), Alignment.BRAKMARIAN);
        service.imprison(defender.player(), Alignment.BONTARIAN);

        assertSame(brakmar, service.cemetery(attacker));
        assertSame(bonta, service.cemetery(defender));
    }
}
