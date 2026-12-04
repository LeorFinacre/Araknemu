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

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.admin.CommandTestCase;
import fr.quatrevieux.araknemu.game.admin.exception.CommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LearnEmoteTest extends CommandTestCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        command = new LearnEmote(gamePlayer(true));
    }

    @Test
    void executeSuccess() throws Exception {
        execute("learnemote", "24");

        assertOutput("The emote KROS (24) has been learned");
        assertTrue(gamePlayer().emotes().has(Emote.KROS));
    }

    @Test
    void executeNotFound() throws Exception {
        execute("learnemote", "404");

        assertOutput("Emote 404 not found");
    }

    @Test
    void executeAlreadyKnown() throws Exception {
        execute("learnemote", "1");

        assertOutput("The emote SIT (1) is already known");
    }

    @Test
    void executeMissingArgument() {
        assertThrowsWithMessage(
            CommandException.class, "Argument \"EMOTEID\" is required",
            () -> execute("learnemote")
        );
    }

    @Test
    void help() {
        assertHelp(
            "learnemote - Add the given emote to a player",
            "========================================",
            "SYNOPSIS",
                "\tlearnemote EMOTEID",
            "OPTIONS",
                "\tEMOTEID : The emote ID to learn.",
            "EXAMPLES",
                "\t@John learnemote 19 - John will learn the emote rest",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
