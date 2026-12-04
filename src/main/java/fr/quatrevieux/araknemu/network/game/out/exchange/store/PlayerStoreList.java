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

import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * List of the items of a player store
 *
 * Item format: [entry id];[quantity];[item template id];[effects];[unit price]
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L1088
 */
public final class PlayerStoreList {
    private final Collection<PlayerStoreEntry> entries;

    public PlayerStoreList(Collection<PlayerStoreEntry> entries) {
        this.entries = entries;
    }

    @Override
    public String toString() {
        return "EL" + entries.stream().map(PlayerStoreList::format).collect(Collectors.joining("|"));
    }

    /**
     * Format a store entry
     *
     * @param separator The separator between the fields
     */
    static String format(PlayerStoreEntry entry, char separator) {
        return entry.id() + String.valueOf(separator)
            + entry.quantity() + separator
            + entry.templateId() + separator
            + PlayerStoreItemMovement.EFFECTS_TRANSFORMER.serialize(entry.effects()) + separator
            + entry.price()
        ;
    }

    private static String format(PlayerStoreEntry entry) {
        return format(entry, ';');
    }
}
