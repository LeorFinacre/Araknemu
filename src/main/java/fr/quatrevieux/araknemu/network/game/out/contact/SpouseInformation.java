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

package fr.quatrevieux.araknemu.network.game.out.contact;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.arakne.utils.value.Colors;

/**
 * Display the spouse on the friends list
 *
 * See: https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Friends.as#L156
 */
public final class SpouseInformation {
    private final String data;

    private SpouseInformation(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "FS" + data;
    }

    /**
     * Information of an online spouse: its position, level and fight state are displayed
     *
     * @param spouse The spouse
     * @param followed Is the spouse followed by the player
     */
    public static SpouseInformation online(GamePlayer spouse, boolean followed) {
        return new SpouseInformation(
            spouse.name() + "|" +
            spouse.spriteInfo().gfxId() + "|" +
            colors(spouse.spriteInfo().colors()) + "|" +
            spouse.position().map() + "|" +
            spouse.properties().experience().level() + "|" +
            (spouse.isFighting() ? "1" : "0") + "|" +
            (followed ? "1" : "0")
        );
    }

    /**
     * Information of an offline spouse
     */
    public static SpouseInformation offline(Player spouse) {
        return new SpouseInformation(
            spouse.name() + "|" +
            (10 * spouse.race().ordinal() + spouse.gender().ordinal()) + "|" +
            colors(spouse.colors()) + "||"
        );
    }

    private static String colors(Colors colors) {
        return colors.color1() + "|" + colors.color2() + "|" + colors.color3();
    }
}
