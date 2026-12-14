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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.spell;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogLeaved;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellForgetDialog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForgetSpellTest extends GameBaseCase {
    private ExplorationPlayer player;
    private ForgetSpell.Factory factory;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushNpcs();

        player = explorationPlayer(); // level 50
        factory = new ForgetSpell.Factory();
        requestStack.clear();
    }

    @Test
    void factory() {
        assertEquals("SPELL_FORGET", factory.type());
        assertEquals(30, ((ForgetSpell) factory.create(new ResponseAction(7491, "SPELL_FORGET", "30"))).maxLevel());
        assertEquals(0, ((ForgetSpell) factory.create(new ResponseAction(7491, "SPELL_FORGET", ""))).maxLevel());
    }

    @Test
    void checkMaxLevel() {
        assertFalse(factory.create(new ResponseAction(7491, "SPELL_FORGET", "30")).check(player));
        assertTrue(factory.create(new ResponseAction(7491, "SPELL_FORGET", "50")).check(player));
        assertTrue(factory.create(new ResponseAction(7491, "SPELL_FORGET", "")).check(player));
    }

    @Test
    void applyShouldReplaceTheNpcDialog() {
        player.interactions().start(new NpcDialog(player, container.get(NpcService.class).get(472)));
        requestStack.clear();

        new ForgetSpell(0).apply(player);

        assertTrue(player.interactions().interacting());
        assertInstanceOf(SpellForgetInteraction.class, player.interactions().get(Interaction.class));
        requestStack.assertAll(
            new DialogLeaved(),
            SpellForgetDialog.open()
        );
    }

    @Test
    void applyWithoutDialog() {
        new ForgetSpell(0).apply(player);

        assertInstanceOf(SpellForgetInteraction.class, player.interactions().get(Interaction.class));
        requestStack.assertLast(SpellForgetDialog.open());
    }
}
