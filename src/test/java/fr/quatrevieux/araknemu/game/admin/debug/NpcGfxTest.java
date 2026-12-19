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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.admin.debug;

import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.admin.exception.AdminException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

class NpcGfxTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        explorationPlayer();

        command = new NpcGfx();

        requestStack.clear();
    }

    @Test
    void displayOnCurrentCell() throws AdminException, SQLException {
        int cell = explorationPlayer().position().cell();

        executeWithAdminUser("npcgfx", "9040");

        requestStack.assertAll(
            "GM|+" + cell + ";1;0;-1009040;1;-4;9040^100x100;0;-1;-1;-1;0,0,0,0,0;;0",
            "BAT2Displayed from the cell " + cell + " : 9040 (cell " + cell + ")"
        );
    }

    @Test
    void displayMultipleWithOptions() throws AdminException, SQLException {
        executeWithAdminUser("npcgfx", "--cell", "100", "--template", "84", "--scale", "90", "--sex", "1", "--colors", "ff0000,-1,-1", "--accessories", "0,12,0,0,0", "9040", "9072");

        requestStack.assertAll(
            "GM" +
            "|+100;1;0;-1009040;84;-4;9040^90x90;1;ff0000;-1;-1;0,12,0,0,0;;0" +
            "|+101;1;0;-1009072;84;-4;9072^90x90;1;ff0000;-1;-1;0,12,0,0,0;;0",
            "BAT2Displayed from the cell 100 : 9040 (cell 100), 9072 (cell 101)"
        );
    }

    @Test
    void displayOutOfTheMap() throws AdminException, SQLException {
        executeWithAdminUser("npcgfx", "--cell", "478", "9040", "9072");

        requestStack.assertAll(
            "BAT1No more cells on the map : the gfx 9072 and the following ones are not displayed",
            "GM|+478;1;0;-1009040;1;-4;9040^100x100;0;-1;-1;-1;0,0,0,0,0;;0",
            "BAT2Displayed from the cell 478 : 9040 (cell 478)"
        );
    }

    @Test
    void hide() throws AdminException, SQLException {
        executeWithAdminUser("npcgfx", "hide", "9040", "9072");

        requestStack.assertAll("GM|--1009040", "GM|--1009072");
    }
}
