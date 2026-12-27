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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ManagePrismTest extends CommandTestCase {
    private ConquestService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.use(Prism.class, ConquestVillage.class, ConquestVillageOwner.class);

        service = container.get(ConquestService.class);
        command = new ManagePrism(gamePlayer(true), service, container.get(fr.quatrevieux.araknemu.game.conquest.VillageAttackService.class));

        // The map 10540 is in the conquerable subarea 454
        explorationPlayer().changeMap(container.get(ExplorationMapService.class).load(10540), 123);
    }

    @Test
    void info() throws Exception {
        execute("prism");
        assertOutput("Subarea 454 : alignment NONE, default alignment NONE, conquerable");

        execute("prism", "add", "brakmarian");
        execute("prism", "info");
        assertOutput(
            "Subarea 454 : alignment BRAKMARIAN, default alignment NONE, conquerable",
            "Prism " + service.prism(subArea()).id() + " of alignment BRAKMARIAN on the map 10540 cell 123"
        );
    }

    @Test
    void addAndRemove() throws Exception {
        execute("prism", "add", "bontarian");
        assertOutput("The subarea 454 is now bontarian");
        assertEquals(Alignment.BONTARIAN, subArea().alignment());
        assertNotNull(service.prism(subArea()));

        execute("prism", "remove");
        assertOutput("The prism of the subarea 454 is removed");
        assertEquals(Alignment.NONE, subArea().alignment());
        assertNull(service.prism(subArea()));
    }

    @Test
    void addWithTheAlignmentOfThePlayer() throws Exception {
        gamePlayer().properties().alignment().change(Alignment.BRAKMARIAN);

        execute("prism", "add");
        assertOutput("The subarea 454 is now brakmarian");
        assertEquals(Alignment.BRAKMARIAN, subArea().alignment());
    }

    @Test
    void addErrors() throws Exception {
        execute("prism", "add");
        assertOutput("Invalid alignment : use bontarian or brakmarian");

        execute("prism", "add", "mercenary");
        assertOutput("Invalid alignment : use bontarian or brakmarian");

        execute("prism", "add", "bontarian");
        execute("prism", "add", "brakmarian");
        assertOutput("The subarea 454 has already a prism : remove it first");
        assertEquals(Alignment.BONTARIAN, subArea().alignment());

        explorationPlayer().changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        execute("prism", "add", "bontarian");
        assertOutput("The subarea 449 cannot be conquered");
    }

    @Test
    void village() throws Exception {
        dataSet.pushConquestVillage(new ConquestVillage(449, new int[] {449}, new Position(10340, 123), Alignment.BRAKMARIAN));
        service.preload(container.get(Logger.class));
        explorationPlayer().changeMap(container.get(ExplorationMapService.class).load(10340), 123);

        execute("prism");
        assertOutput(
            "Subarea 449 : alignment BRAKMARIAN, default alignment NONE, not conquerable",
            "Conquest village 449 owned by BRAKMARIAN, prism on the map 10340 cell 123"
        );

        execute("prism", "attack", "brakmarian");
        assertOutput("The conquest village 449 cannot be attacked by brakmarian : already attacked, or invalid alignment");

        execute("prism", "attack", "bontarian");
        assertOutput("The gate of the conquest village 449 is open for the bontarian alignment");

        execute("prism");
        assertOutput(
            "Subarea 449 : alignment BRAKMARIAN, default alignment NONE, not conquerable",
            "Conquest village 449 owned by BRAKMARIAN, prism on the map 10340 cell 123",
            "Attacked by BONTARIAN : gate open, prism room closed"
        );

        execute("prism", "add", "bontarian");
        assertOutput("The conquest village 449 is now bontarian");
        assertEquals(Alignment.BONTARIAN, container.get(AreaService.class).get(449).alignment());
        assertEquals(Alignment.BONTARIAN, service.village(container.get(AreaService.class).get(449)).owner());

        execute("prism", "remove");
        assertOutput("The conquest village 449 is now neutral");
        assertEquals(Alignment.NONE, container.get(AreaService.class).get(449).alignment());
        assertEquals(Alignment.NEUTRAL, service.village(container.get(AreaService.class).get(449)).owner());
    }

    @Test
    void attackOutsideVillage() throws Exception {
        explorationPlayer().changeMap(container.get(ExplorationMapService.class).load(10340), 123);
        execute("prism", "attack", "bontarian");
        assertOutput("The subarea 449 is not part of a conquest village");
    }

    @Test
    void removeWithoutPrism() throws Exception {
        execute("prism", "remove");
        assertOutput("The subarea 454 has no prism");
    }

    @Test
    void invalidAction() throws Exception {
        execute("prism", "invalid");
        assertOutput("Invalid action invalid : use info, add, remove or attack");
    }

    @Test
    void notOnMap() throws Exception {
        explorationPlayer().leave();

        execute("prism");
        assertOutput("Bob is not on a map");
    }

    private ExplorationSubArea subArea() {
        return container.get(AreaService.class).get(454);
    }
}
