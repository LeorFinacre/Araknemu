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

import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.player.emote.event.EmoteLearned;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Emotes known by a player
 * The emotes are stored on the player entity, and saved with it
 */
public final class EmoteBook {
    private final Dispatcher dispatcher;
    private final Player entity;
    private final Set<Emote> emotes = EnumSet.noneOf(Emote.class);

    public EmoteBook(Dispatcher dispatcher, Player entity) {
        this.dispatcher = dispatcher;
        this.entity = entity;

        for (Emote emote : Emote.values()) {
            if ((entity.emotes() & emote.bit()) != 0) {
                emotes.add(emote);
            }
        }
    }

    /**
     * Check if the player knows the emote
     */
    @Pure
    public boolean has(Emote emote) {
        return emotes.contains(emote);
    }

    /**
     * Get all known emotes
     */
    public Collection<Emote> all() {
        return Collections.unmodifiableSet(emotes);
    }

    /**
     * Learn a new emote
     *
     * @param emote The emote to learn
     *
     * @throws IllegalArgumentException When the emote is already known
     */
    public void learn(Emote emote) {
        if (!emotes.add(emote)) {
            throw new IllegalArgumentException("The emote " + emote + " is already known");
        }

        entity.setEmotes(toBitSet());
        dispatcher.dispatch(new EmoteLearned(emote));
    }

    /**
     * Get the known emotes as bit set, as stored in database and sent to the client
     */
    @Pure
    public @NonNegative long toBitSet() {
        long bits = 0;

        for (Emote emote : emotes) {
            bits |= emote.bit();
        }

        return Math.max(bits, 0);
    }
}
