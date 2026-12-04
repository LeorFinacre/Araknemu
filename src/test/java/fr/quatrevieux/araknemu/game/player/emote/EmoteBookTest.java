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

package fr.quatrevieux.araknemu.game.player.emote;

import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.player.emote.event.EmoteLearned;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmoteBookTest {
    private ListenerAggregate dispatcher;
    private Player entity;
    private EmoteBook emotes;

    @BeforeEach
    void setUp() {
        dispatcher = new DefaultListenerAggregate();
        entity = new Player(1);
        entity.setEmotes(262145);
        emotes = new EmoteBook(dispatcher, entity);
    }

    @Test
    void loadFromEntity() {
        assertTrue(emotes.has(Emote.SIT));
        assertTrue(emotes.has(Emote.REST));
        assertFalse(emotes.has(Emote.BYE));
        assertEquals(EnumSet.of(Emote.SIT, Emote.REST), EnumSet.copyOf(emotes.all()));
        assertEquals(262145, emotes.toBitSet());
    }

    @Test
    void empty() {
        emotes = new EmoteBook(dispatcher, new Player(2));

        assertTrue(emotes.all().isEmpty());
        assertEquals(0, emotes.toBitSet());
    }

    @Test
    void learn() {
        AtomicReference<EmoteLearned> ref = new AtomicReference<>();
        dispatcher.add(EmoteLearned.class, ref::set);

        emotes.learn(Emote.KROS);

        assertTrue(emotes.has(Emote.KROS));
        assertEquals(262145 + 8388608, entity.emotes());
        assertEquals(262145 + 8388608, emotes.toBitSet());
        assertSame(Emote.KROS, ref.get().emote());
    }

    @Test
    void learnAlreadyKnown() {
        AtomicReference<EmoteLearned> ref = new AtomicReference<>();
        dispatcher.add(EmoteLearned.class, ref::set);

        assertThrows(IllegalArgumentException.class, () -> emotes.learn(Emote.SIT));
        assertEquals(262145, entity.emotes());
        assertNull(ref.get());
    }
}
