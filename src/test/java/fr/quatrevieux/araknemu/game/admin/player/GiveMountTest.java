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

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.mount.MountService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiveMountTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .pushItemTemplates()
            .pushMountTemplates()
            .use(Mount.class)
            .use(MountItem.class)
        ;

        container.get(MountService.class).preload(container.get(Logger.class));
        command = new GiveMount(gamePlayer(true), container.get(MountService.class));
    }

    @Test
    void giveMount() throws Exception {
        execute("givemount", "18", "--level", "50");

        assertOutput("The mount 1 (model 18, level 50) has been given to Bob");
        assertTrue(gamePlayer().inventory().stream().anyMatch(entry -> entry.templateId() == 7817));
    }

    @Test
    void giveWildMount() throws Exception {
        execute("givemount", "1", "--wild");

        assertTrue(container.get(MountService.class).find(1).entity().wild());
    }

    @Test
    void invalidModel() throws Exception {
        execute("givemount", "404");

        assertOutput("The mount model 404 is not found");
    }

    @Test
    void invalidLevel() throws Exception {
        execute("givemount", "18", "--level", "101");

        assertOutput("The level must be between 1 and 100");
    }
}
