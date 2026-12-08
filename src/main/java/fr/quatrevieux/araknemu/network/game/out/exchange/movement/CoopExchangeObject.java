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
 * Item crafted on a secure craft, displayed to the crafter and the customer
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L808
 */
public final class CoopExchangeObject {
    private static final Transformer<List<ItemTemplateEffectEntry>> EFFECTS_TRANSFORMER = new ItemEffectsTransformer();

    private final ItemEntry entry;
    private final int quantity;

    public CoopExchangeObject(ItemEntry entry, int quantity) {
        this.entry = entry;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "ErKO+" + entry.id() + "|" + quantity + "|" + entry.templateId() + "|" + EFFECTS_TRANSFORMER.serialize(entry.effects());
    }
}
