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

package fr.quatrevieux.araknemu.network.game.out.game;

import org.apache.commons.lang3.StringUtils;

import java.util.Collection;

/**
 * Change the extra clip displayed over sprites of the map, like the quest marker of the npcs
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L1412
 */
public final class SpriteExtraClip {
    private final String clip;
    private final Collection<Integer> spriteIds;

    private SpriteExtraClip(String clip, Collection<Integer> spriteIds) {
        this.clip = clip;
        this.spriteIds = spriteIds;
    }

    @Override
    public String toString() {
        return "GX" + clip + "|" + StringUtils.join(spriteIds, ";");
    }

    /**
     * Display the extra clip over the sprites
     *
     * @param clip The extra clip id
     * @param spriteIds The sprites
     */
    public static SpriteExtraClip add(int clip, Collection<Integer> spriteIds) {
        return new SpriteExtraClip(Integer.toString(clip), spriteIds);
    }

    /**
     * Remove the extra clip of the sprites
     *
     * @param spriteIds The sprites
     */
    public static SpriteExtraClip remove(Collection<Integer> spriteIds) {
        return new SpriteExtraClip("-", spriteIds);
    }
}
