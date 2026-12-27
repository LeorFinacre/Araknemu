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
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackTestCase;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VillageSkillTest extends PrismAttackTestCase {
    private ScheduledExecutorService executor;
    private Skill inner;
    private VillageSkill skill;
    private Village village;
    private InteractiveObject workbench;
    private InteractiveObject outside;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        // Village on the subarea 454 (map 10540), owned by Brakmar
        dataSet.pushConquestVillage(new ConquestVillage(454, new int[] {454}, new Position(10540, 123), Alignment.BRAKMARIAN, new int[0], -1, Duration.ofMinutes(10)));
        conquestService.preload(container.get(Logger.class));
        village = conquestService.village(container.get(AreaService.class).get(454));

        executor = Executors.newSingleThreadScheduledExecutor();
        final InteractiveObjectTemplate template = new InteractiveObjectTemplate(7028, "Etabli Pyrotechnique", new int[] {151}, 0, 0, 0);
        workbench = new InteractiveObject(mapService.load(10540).get(200), template, executor);
        outside = new InteractiveObject(mapService.load(10340).get(200), template, executor);

        inner = mock(Skill.class);
        when(inner.id()).thenReturn(151);
        when(inner.start(any(), any())).thenReturn(true);
        when(inner.duration(any(), any())).thenReturn(12);
        skill = new VillageSkill(inner, conquestService);
    }

    @AfterEach
    void stopExecutor() {
        executor.shutdownNow();
    }

    @Test
    void delegation() {
        assertEquals(151, skill.id());
        assertEquals(12, skill.duration(defender, workbench));

        skill.end(defender, workbench);
        verify(inner).end(defender, workbench);

        skill.cancel(defender, workbench);
        verify(inner).cancel(defender, workbench);
    }

    @Test
    void ownerCanUseIt() {
        assertTrue(skill.start(defender, workbench));
        verify(inner).start(defender, workbench);
    }

    @Test
    void enemyCannotUseIt() throws Exception {
        stackOf(attacker.player()).clear();

        assertFalse(skill.start(attacker, workbench));
        verify(inner, never()).start(attacker, workbench);
        stackOf(attacker.player()).assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void outsideTheVillage() {
        assertTrue(skill.start(attacker, outside));
        verify(inner).start(attacker, outside);
    }

    @Test
    void neutralVillage() {
        conquestService.changeVillageOwner(village, Alignment.NEUTRAL);

        assertTrue(skill.start(attacker, workbench));
    }
}
