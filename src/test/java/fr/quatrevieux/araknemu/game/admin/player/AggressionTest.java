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

import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.monster.aggression.MonsterAggressionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AggressionTest extends CommandTestCase {
    private MonsterAggressionService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new Aggression(gamePlayer(true), service = new MonsterAggressionService());
    }

    @Test
    void executeShouldToggle() throws Exception {
        execute("aggression");
        assertOutput("Bob will be ignored by aggressive monsters");
        assertFalse(service.canBeAttacked(gamePlayer()));

        execute("aggression");
        assertOutput("Bob can now be attacked by aggressive monsters");
        assertTrue(service.canBeAttacked(gamePlayer()));
    }

    @Test
    void help() {
        assertHelp(
            "aggression - Toggle the aggression of the monsters on the player",
            "========================================",
            "SYNOPSIS",
                "\taggression",
            "The aggressive monsters ignore the player until this command is used again, or until the server restarts",
            "EXAMPLES",
                "\taggression       - Aggressive monsters will not attack you anymore, or will attack you again",
                "\t@John aggression - Toggle the aggression of the monsters on John",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
