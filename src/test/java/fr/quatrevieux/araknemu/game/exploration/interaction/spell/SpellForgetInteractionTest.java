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

package fr.quatrevieux.araknemu.game.exploration.interaction.spell;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellForgetDialog;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellUpgradeError;
import fr.quatrevieux.araknemu.network.game.out.spell.UpdateSpell;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellForgetInteractionTest extends GameBaseCase {
    private ExplorationPlayer player;
    private SpellForgetInteraction interaction;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        player = explorationPlayer();
        interaction = new SpellForgetInteraction(player);
        requestStack.clear();
    }

    @Test
    void start() {
        assertSame(interaction, interaction.start());
        requestStack.assertLast(SpellForgetDialog.open());
    }

    @Test
    void stop() {
        interaction.stop();
        requestStack.assertLast(SpellForgetDialog.close());
    }

    @Test
    void forgetShouldResetTheSpellAndGiveBackThePoints() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);

        SpellBookEntry entry = player.properties().spells().entry(3);
        entry.upgrade();
        entry.upgrade();
        assertEquals(7, player.properties().spells().upgradePoints());

        player.interactions().start(interaction);
        requestStack.clear();

        interaction.forget(3);

        assertEquals(1, entry.spell().level());
        assertEquals(10, player.properties().spells().upgradePoints());
        assertFalse(player.interactions().interacting());

        requestStack.assertAll(
            new UpdateSpell(entry),
            new Stats(gamePlayer().properties()),
            Information.spellForgotten(3, 3)
        );

        assertEquals(10, dataSet.refresh(new Player(1)).spellPoints());
        assertEquals(1, dataSet.refresh(entry.entity()).level());
    }

    @Test
    void forgetNotPaidShouldNotForgetTheSpell() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);

        SpellBookEntry entry = player.properties().spells().entry(3);
        entry.upgrade();

        interaction = new SpellForgetInteraction(player, () -> false);
        player.interactions().start(interaction);
        requestStack.clear();

        interaction.forget(3);

        assertEquals(2, entry.spell().level());
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(new SpellUpgradeError());
    }

    @Test
    void forgetSpellAtLevel1() throws Exception {
        player.interactions().start(interaction);
        requestStack.clear();

        interaction.forget(3);

        assertEquals(1, player.properties().spells().entry(3).spell().level());
        assertFalse(player.interactions().interacting());
        requestStack.assertLast(new SpellUpgradeError());
    }

    @Test
    void forgetUnknownSpell() throws Exception {
        player.interactions().start(interaction);
        requestStack.clear();

        interaction.forget(404);

        assertFalse(player.interactions().interacting());
        requestStack.assertLast(new SpellUpgradeError());
    }

    @Test
    void cancel() throws Exception {
        player.interactions().start(interaction);
        assertTrue(player.interactions().interacting());
        requestStack.clear();

        interaction.cancel();

        assertFalse(player.interactions().interacting());
        requestStack.assertEmpty();
    }
}
