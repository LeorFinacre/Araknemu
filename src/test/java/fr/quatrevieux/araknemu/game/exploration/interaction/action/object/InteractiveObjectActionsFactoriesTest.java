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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.object;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.data.world.repository.environment.InteractiveObjectTemplateRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.DrawWater;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InteractiveObjectActionsFactoriesTest extends GameBaseCase {
    private ExplorationActionRegistry factory;
    private InteractiveObjectService service;
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        dataSet.pushInteractiveObject(new InteractiveObjectTemplate(3801, "Puits", new int[] {102, 103}, 1500, 120000, 4));

        service = new InteractiveObjectService(
            container.get(InteractiveObjectTemplateRepository.class),
            Executors.newSingleThreadScheduledExecutor(),
            new Skill[] {new DrawWater(container.get(ItemService.class), new RandomUtil())}
        );
        factory = new ExplorationActionRegistry(new InteractiveObjectActionsFactories(service));
        player = explorationPlayer();
    }

    @Test
    void create() {
        UseInteractiveObject action = (UseInteractiveObject) factory.create(player, ActionType.USE_INTERACTIVE_OBJECT, new String[] {"267", "102"});

        assertInstanceOf(UseInteractiveObject.class, action);
        assertSame(service.get(player.map(), 267), action.object());
        assertEquals(102, action.skill().id());
    }

    @Test
    void createMissingArguments() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(player, ActionType.USE_INTERACTIVE_OBJECT, new String[] {"267"}));
    }

    @Test
    void createObjectNotFound() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(player, ActionType.USE_INTERACTIVE_OBJECT, new String[] {"279", "102"}));
    }

    @Test
    void createSkillNotAllowedOnObject() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(player, ActionType.USE_INTERACTIVE_OBJECT, new String[] {"267", "44"}));
    }

    @Test
    void createSkillNotSupported() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(player, ActionType.USE_INTERACTIVE_OBJECT, new String[] {"267", "103"}));
    }
}
