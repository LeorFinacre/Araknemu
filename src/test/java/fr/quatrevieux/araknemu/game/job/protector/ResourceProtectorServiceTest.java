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

package fr.quatrevieux.araknemu.game.job.protector;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.world.repository.job.ResourceProtectorRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.type.PvmType;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobExperience;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.QuantityGained;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceProtectorServiceTest extends GameBaseCase {
    private ResourceProtectorService service;
    private GameConfiguration.ActivityConfiguration configuration;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushMonsterSpells()
            .pushMonsterTemplates()
            .pushMaps()
            .pushAreas()
            .pushSubAreas()
            .pushResourceProtector(36, 39, 2422, 50)
        ;

        configuration = Mockito.mock(GameConfiguration.ActivityConfiguration.class);
        Mockito.when(configuration.resourceProtectorChance()).thenReturn(100);

        service = new ResourceProtectorService(
            container.get(ResourceProtectorRepository.class),
            container.get(MonsterService.class),
            container.get(MonsterGroupFactory.class),
            container.get(FightService.class),
            container.get(ItemService.class),
            configuration,
            new RandomUtil()
        );

        player = explorationPlayer();
        player.changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        requestStack.clear();
    }

    @Test
    void attack() {
        assertTrue(service.attack(player, job(JobExperience.min(ResourceProtectorService.MIN_JOB_LEVEL)), 39));

        Fight fight = container.get(FightService.class).fightsByMap(10340).iterator().next();

        assertInstanceOf(PvmType.class, fight.type());
        assertEquals(2, fight.fighters().all().size());

        MonsterFighter monster = (MonsterFighter) fight.fighters().all().stream().filter(MonsterFighter.class::isInstance).findFirst().get();

        assertEquals(36, monster.monster().id());
        assertEquals(container.get(MonsterService.class).load(36).all().get(0).level(), monster.monster().level());
    }

    @Test
    void attackBelowMinimalJobLevel() {
        assertFalse(service.attack(player, job(0), 39));
        assertFalse(service.attack(player, job(JobExperience.min(ResourceProtectorService.MIN_JOB_LEVEL - 1)), 39));
        assertTrue(container.get(FightService.class).fightsByMap(10340).isEmpty());
    }

    @Test
    void attackShouldUseTheGradeOfTheJobLevel() {
        assertTrue(service.attack(player, job(10000000), 39));

        Fight fight = container.get(FightService.class).fightsByMap(10340).iterator().next();
        MonsterFighter monster = (MonsterFighter) fight.fighters().all().stream().filter(MonsterFighter.class::isInstance).findFirst().get();

        java.util.List<fr.quatrevieux.araknemu.game.monster.Monster> grades = container.get(MonsterService.class).load(36).all();
        // Level 100 : fifth grade
        assertEquals(grades.get(Math.min(4, grades.size() - 1)).level(), monster.monster().level());
    }

    @Test
    void attackDisabledOrNotProtected() {
        assertFalse(service.attack(player, job(JobExperience.min(ResourceProtectorService.MIN_JOB_LEVEL)), 303));

        Mockito.when(configuration.resourceProtectorChance()).thenReturn(0);
        assertFalse(service.attack(player, job(JobExperience.min(ResourceProtectorService.MIN_JOB_LEVEL)), 39));
        assertTrue(container.get(FightService.class).fightsByMap(10340).isEmpty());
    }

    @Test
    void attackDeadPlayer() {
        player.player().properties().energy().remove(10000);

        assertFalse(service.attack(player, job(JobExperience.min(ResourceProtectorService.MIN_JOB_LEVEL)), 39));
    }

    @Test
    void openBag() {
        assertTrue(service.isBag(2422));
        assertFalse(service.isBag(39));
        assertFalse(service.open(player, 39));

        assertTrue(service.open(player, 2422));
        requestStack.assertOne(new QuantityGained(player.id(), 50));
        assertEquals(50, player.inventory().stream().filter(entry -> entry.templateId() == 39).mapToInt(InventoryEntry::quantity).sum());
    }

    private GameJob job(long experience) {
        return new GameJob(Job.LUMBERJACK, new PlayerJob(player.id(), 2, experience), Collections.emptyList());
    }
}
