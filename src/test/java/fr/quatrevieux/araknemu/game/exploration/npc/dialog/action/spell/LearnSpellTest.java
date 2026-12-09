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
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LearnSpellTest extends GameBaseCase {
    private ExplorationPlayer player;
    private SpellService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushSpells();
        player = explorationPlayer();
        service = container.get(SpellService.class);
        requestStack.clear();
    }

    @Test
    void factory() {
        LearnSpell.Factory factory = new LearnSpell.Factory(service);

        assertEquals("LEARN_SPELL", factory.type());
        assertEquals(202, ((LearnSpell) factory.create(new ResponseAction(2795, "LEARN_SPELL", "202"))).spell().id());
    }

    @Test
    void learn() {
        LearnSpell action = new LearnSpell(service.get(202));

        assertTrue(action.check(player));
        assertFalse(player.properties().spells().has(202));

        action.apply(player);

        assertTrue(player.properties().spells().has(202));
    }

    @Test
    void alreadyKnownDoesNothing() {
        LearnSpell action = new LearnSpell(service.get(202));

        action.apply(player);
        requestStack.clear();
        action.apply(player);

        assertTrue(player.properties().spells().has(202));
        requestStack.assertEmpty();
    }
}
