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

package fr.quatrevieux.araknemu.network.game.out.exchange.store;

import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;

/**
 * An item of a player store has been added, updated or removed
 *
 * Format: EiK+[entry id]|[quantity]|[item template id]|[effects]|[unit price] or EiK-[entry id]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1001
 */
public final class PlayerStoreItemMovement {
    static final ItemEffectsTransformer EFFECTS_TRANSFORMER = new ItemEffectsTransformer();

    private final String data;

    private PlayerStoreItemMovement(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "EiK" + data;
    }

    /**
     * The entry has been added or updated
     */
    public static PlayerStoreItemMovement updated(PlayerStoreEntry entry) {
        return new PlayerStoreItemMovement("+" + PlayerStoreList.format(entry, '|'));
    }

    /**
     * The entry has been removed
     *
     * @param entryId The removed entry id
     */
    public static PlayerStoreItemMovement removed(int entryId) {
        return new PlayerStoreItemMovement("-" + entryId);
    }
}
