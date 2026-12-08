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

package fr.quatrevieux.araknemu.network.game.out.exchange;

import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;

/**
 * Add, update or remove a crafter of the craftsmen book
 *
 * Format :
 * - EJ+[job];[player id];[name];[job level];[map];[in workshop];[race];[sex];[colors];[accessories];[options],[min slots]
 * - EJ-[job];[player id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L530
 */
public final class CrafterListEntry {
    private final String data;

    private CrafterListEntry(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EJ" + data;
    }

    /**
     * Add or update the crafter
     *
     * @param player The crafter
     * @param job The listed job
     * @param inWorkshop Is the crafter next to a workshop of the job
     */
    public static CrafterListEntry added(GamePlayer player, GameJob job, boolean inWorkshop) {
        final SpriteInfo sprite = player.spriteInfo();

        return new CrafterListEntry(
            "+" + job.job().id() + ";" +
            player.id() + ";" +
            player.name() + ";" +
            job.level() + ";" +
            player.position().map() + ";" +
            (inWorkshop ? "1" : "0") + ";" +
            sprite.race().ordinal() + ";" +
            sprite.gender().ordinal() + ";" +
            sprite.colors().toHexString(",") + ";" +
            sprite.accessories() + ";" +
            job.options() + "," + job.minSlots()
        );
    }

    /**
     * Remove the crafter
     */
    public static CrafterListEntry removed(int playerId, int jobId) {
        return new CrafterListEntry("-" + jobId + ";" + playerId);
    }
}
