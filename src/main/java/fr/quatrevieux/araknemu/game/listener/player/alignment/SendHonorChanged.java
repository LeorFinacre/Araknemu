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

package fr.quatrevieux.araknemu.game.listener.player.alignment;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.alignment.event.HonorChanged;
import fr.quatrevieux.araknemu.network.game.out.info.Information;

/**
 * Inform the player of the won or lost honor points, and of its new grade
 */
public final class SendHonorChanged implements Listener<HonorChanged> {
    /**
     * "Vous gagnez %1 points d'honneur en récompense de votre bravoure."
     */
    public static final int HONOR_WON = 80;

    /**
     * "Vous perdez %1 points d'honneur suite à cette défaite."
     */
    public static final int HONOR_LOST = 81;

    /**
     * "Votre bravoure vous a fait grimper au rang %1."
     */
    public static final int GRADE_UP = 82;

    /**
     * "Vous avez été dégradé au rang %1."
     */
    public static final int GRADE_DOWN = 83;

    private final GamePlayer player;

    public SendHonorChanged(GamePlayer player) {
        this.player = player;
    }

    @Override
    public void on(HonorChanged event) {
        if (event.diff() > 0) {
            player.send(new Information(HONOR_WON, event.diff()));
        } else if (event.diff() < 0) {
            player.send(new Information(HONOR_LOST, -event.diff()));
        }

        if (event.newGrade() > event.oldGrade()) {
            player.send(new Information(GRADE_UP, event.newGrade()));
        } else if (event.newGrade() < event.oldGrade()) {
            player.send(new Information(GRADE_DOWN, event.newGrade()));
        }
    }

    @Override
    public Class<HonorChanged> event() {
        return HonorChanged.class;
    }
}
