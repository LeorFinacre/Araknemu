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

package fr.quatrevieux.araknemu.game.conquest;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

/**
 * Sprite of a conquest prism
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L728
 */
public final class PrismSprite implements Sprite {
    /**
     * Gfx of the bontarian prism (monster "Prisme bontarien")
     */
    public static final int BONTARIAN_GFX_ID = 8101;

    /**
     * Gfx of the brakmarian prism (monster "Prisme brâkmarien")
     */
    public static final int BRAKMARIAN_GFX_ID = 8100;

    /**
     * Gfx of the neutral prism (monster "Prisme")
     */
    public static final int NEUTRAL_GFX_ID = 8102;

    private final GamePrism prism;

    public PrismSprite(GamePrism prism) {
        this.prism = prism;
    }

    @Override
    public int id() {
        return prism.id();
    }

    @Override
    public int cell() {
        return prism.position().cell();
    }

    @Override
    public int gfxId() {
        return switch (prism.alignment()) {
            case BONTARIAN -> BONTARIAN_GFX_ID;
            case BRAKMARIAN -> BRAKMARIAN_GFX_ID;
            default -> NEUTRAL_GFX_ID;
        };
    }

    @Override
    public Direction orientation() {
        return prism.orientation();
    }

    @Override
    public Type type() {
        return Type.PRISM;
    }

    /**
     * The name is the id of the monster of the prism, displayed by the client
     */
    @Override
    public String name() {
        return Integer.toString(monsterId(prism.alignment()));
    }

    /**
     * Format: cell;direction;bonus;id;monsterId;type;gfxID^scale;level;alignmentGrade;alignment
     *
     * The alignment grade is the grade of the player who has placed the prism (see {@link GamePrism#grade()})
     * The level is the level of the prism (see {@link GamePrism#level()})
     */
    @Override
    public String toString() {
        return
            cell() + ";" +
            orientation().ordinal() + ";" +
            "0;" + // Bonus
            id() + ";" +
            name() + ";" +
            type().id() + ";" +
            gfxId() + "^100;" +
            prism.level() + ";" + // Level
            prism.grade() + ";" + // Alignment grade
            prism.alignment().id()
        ;
    }

    /**
     * Get the id of the monster of the prism of an alignment
     */
    public static int monsterId(Alignment alignment) {
        return switch (alignment) {
            case BONTARIAN -> 1111;
            case BRAKMARIAN -> 1112;
            default -> 1097;
        };
    }
}
