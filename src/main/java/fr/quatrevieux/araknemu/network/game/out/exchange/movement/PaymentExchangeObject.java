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

package fr.quatrevieux.araknemu.network.game.out.exchange.movement;

import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;

import java.util.List;

/**
 * Item put on the payment of a secure craft
 * The customer receives the local format, and the crafter the distant format, with the item template and effects
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L825
 */
public final class PaymentExchangeObject {
    private static final Transformer<List<ItemTemplateEffectEntry>> EFFECTS_TRANSFORMER = new ItemEffectsTransformer();

    private final int payment;
    private final ItemEntry entry;
    private final int quantity;
    private final boolean distant;

    /**
     * @param payment The payment : 1 for the payment, 2 for the payment given only on success
     * @param entry The item
     * @param quantity The quantity on the payment. 0 to remove the item
     * @param distant Use the distant format (with the item data)
     */
    public PaymentExchangeObject(int payment, ItemEntry entry, int quantity, boolean distant) {
        this.payment = payment;
        this.entry = entry;
        this.quantity = quantity;
        this.distant = distant;
    }

    @Override
    public String toString() {
        if (quantity <= 0) {
            return "Ep" + payment + ";O-" + entry.id();
        }

        return "Ep" + payment + ";O+" + entry.id() + "|" + quantity
            + (distant ? "|" + entry.templateId() + "|" + EFFECTS_TRANSFORMER.serialize(entry.effects()) : "")
        ;
    }
}
