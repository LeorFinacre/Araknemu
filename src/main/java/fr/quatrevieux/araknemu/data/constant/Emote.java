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

package fr.quatrevieux.araknemu.data.constant;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.dataflow.qual.Pure;

/**
 * Emotes which can be played by a player on exploration
 *
 * The emotes list is stored as a bit set : the emote id N corresponds to the bit N - 1
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Emotes.as
 */
public enum Emote {
    SIT(1, true),
    BYE(2, false),
    APPLAUSE(3, false),
    MAD(4, false),
    FEAR(5, false),
    WEAPON(6, false),
    FLUTE(7, false),
    FART(8, false),
    HI(9, false),
    KISS(10, false),
    ROCK(11, false),
    PAPER(12, false),
    SCISSORS(13, false),
    CROSS_ARMS(14, true),
    POINT(15, true),
    CROW(16, false),
    REST(19, true),
    CHAMPION(21, false),
    POWER_AURA(22, false),
    VAMPYRIC_AURA(23, false),
    KROS(24, false),
    ;

    private final @Positive int id;
    private final boolean isStatic;

    Emote(@Positive int id, boolean isStatic) {
        this.id = id;
        this.isStatic = isStatic;
    }

    /**
     * The emote id, used by the protocol
     */
    @Pure
    public @Positive int id() {
        return id;
    }

    /**
     * Get the bit of the emote in the emotes list
     */
    @Pure
    @SuppressWarnings("return") // Ids are lower than 64, so the bit is always positive
    public @NonNegative long bit() {
        return 1L << (id - 1);
    }

    /**
     * Static emotes are kept until the player moves, or plays the emote again
     * Other emotes are only played once
     */
    @Pure
    public boolean isStatic() {
        return isStatic;
    }

    /**
     * Does the emote boost the life regeneration ?
     */
    @Pure
    public boolean boostsLifeRegeneration() {
        return this == SIT || this == REST;
    }

    /**
     * Get an emote by its id
     *
     * @return The emote, or null if the id is unknown
     */
    public static @Nullable Emote byId(int id) {
        for (Emote emote : values()) {
            if (emote.id == id) {
                return emote;
            }
        }

        return null;
    }
}
