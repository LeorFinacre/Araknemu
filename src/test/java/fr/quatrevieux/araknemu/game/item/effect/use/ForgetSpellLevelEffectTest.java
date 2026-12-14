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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForgetSpellLevelEffectTest extends GameBaseCase {
    private ForgetSpellLevelEffect effect;
    private ExplorationPlayer player;
    private SpellBookEntry entry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushSpells();

        effect = new ForgetSpellLevelEffect();
        player = explorationPlayer();

        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);
        entry = player.properties().spells().entry(3);
        entry.upgrade();
        entry.upgrade();

        requestStack.clear();
    }

    @Test
    void spellId() {
        assertEquals(3, ForgetSpellLevelEffect.spellId(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 3})));
        assertEquals(373, ForgetSpellLevelEffect.spellId(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {373, 0, 0})));
        assertEquals(13, ForgetSpellLevelEffect.spellId(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {13, 0, 13})));
    }

    @Test
    void checkNotLearned() {
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 202}), player));
        requestStack.assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void checkLevel1() throws Exception {
        entry.forget();
        requestStack.clear();

        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 3}), player));
        requestStack.assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void checkOk() {
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 3}), player));
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {3, 0, 0}), player));
        requestStack.assertEmpty();
    }

    @Test
    void checkTarget() {
        assertFalse(effect.checkTarget(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 3}), player, null, null));
    }

    @Test
    void apply() throws Exception {
        assertEquals(3, entry.spell().level());
        assertEquals(7, player.properties().spells().upgradePoints());

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 3}), player);

        assertEquals(2, entry.spell().level());
        assertEquals(9, player.properties().spells().upgradePoints());
        requestStack.assertLast(Information.spellForgotten(3, 2));

        assertEquals(9, dataSet.refresh(new Player(1)).spellPoints());
        assertEquals(2, dataSet.refresh(entry.entity()).level());
    }
}
