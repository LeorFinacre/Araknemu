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

package fr.quatrevieux.araknemu.game.handler.spell;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.in.spell.SpellForget;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ForgetSpellTest extends GameBaseCase {
    private ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
    }

    @Test
    void forget() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);

        SpellBookEntry entry = player.properties().spells().entry(3);
        entry.upgrade();

        player.interactions().start(new SpellForgetInteraction(player));
        requestStack.clear();

        handlePacket(new SpellForget(3));

        assertEquals(1, entry.spell().level());
        assertEquals(10, player.properties().spells().upgradePoints());
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(Information.spellForgotten(2, 1));
    }

    @Test
    void cancel() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);

        SpellBookEntry entry = player.properties().spells().entry(3);
        entry.upgrade();

        player.interactions().start(new SpellForgetInteraction(player));
        requestStack.clear();

        handlePacket(new SpellForget(-1));

        assertEquals(2, entry.spell().level());
        assertEquals(9, player.properties().spells().upgradePoints());
        assertFalse(player.interactions().interacting());
        requestStack.assertEmpty();
    }

    @Test
    void withoutDialog() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);

        SpellBookEntry entry = player.properties().spells().entry(3);
        entry.upgrade();

        assertThrows(IllegalArgumentException.class, () -> handlePacket(new SpellForget(3)));
        assertEquals(2, entry.spell().level());
    }
}
