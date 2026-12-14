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
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellForgetDialog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class OpenSpellForgetDialogTest extends CommandTestCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        command = new OpenSpellForgetDialog(player.player());
        requestStack.clear();
    }

    @Test
    void execute() throws Exception {
        execute("spellforget");

        assertOutput("Spell forget dialog opened for Bob");
        assertNotNull(player.interactions().get(SpellForgetInteraction.class));
        requestStack.assertLast(SpellForgetDialog.open());
    }

    @Test
    void busy() throws Exception {
        player.interactions().start(new SpellForgetInteraction(player));

        execute("spellforget");

        assertOutput("The player Bob is busy");
    }

    @Test
    void notExploring() throws Exception {
        command = new OpenSpellForgetDialog(makeSimpleGamePlayer(5));

        execute("spellforget");

        assertOutput("The player PLAYER_5 must be exploring");
    }

    @Test
    void help() {
        assertHelp(
            "spellforget - Open the spell forget dialog : the chosen spell is set to level 1, and all its upgrade points are given back",
            "========================================",
            "SYNOPSIS",
                "\tspellforget",
            "EXAMPLES",
                "\t@John spellforget - Open the spell forget dialog for John",
            "PERMISSIONS",
                "\t[ACCESS, MANAGE_PLAYER]"
        );
    }
}
