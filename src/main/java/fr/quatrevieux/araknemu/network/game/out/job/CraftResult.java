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

package fr.quatrevieux.araknemu.network.game.out.job;

import fr.quatrevieux.araknemu.data.transformer.Transformer;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.transformer.ItemEffectsTransformer;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;

import java.util.List;

/**
 * Result of a craft, sent to the crafter
 *
 * The client displays itself the failure messages
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Exchange.as#L637
 */
public final class CraftResult {
    private static final Transformer<List<ItemTemplateEffectEntry>> EFFECTS_TRANSFORMER = new ItemEffectsTransformer();

    private final String result;

    private CraftResult(String result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "Ec" + result;
    }

    /**
     * The item has been crafted
     *
     * @param itemTemplateId The crafted item template id
     */
    public static CraftResult success(int itemTemplateId) {
        return new CraftResult("K;" + itemTemplateId);
    }

    /**
     * An item has been crafted by the current player for a customer (secure craft)
     *
     * @param crafted The crafted item
     * @param customer The customer name
     */
    public static CraftResult successFor(ItemEntry crafted, String customer) {
        return new CraftResult("K;" + crafted.templateId() + ";T" + customer + ";" + EFFECTS_TRANSFORMER.serialize(crafted.effects()));
    }

    /**
     * An item has been crafted by a crafter for the current player (secure craft)
     *
     * @param crafted The crafted item
     * @param crafter The crafter name
     */
    public static CraftResult successBy(ItemEntry crafted, String crafter) {
        return new CraftResult("K;" + crafted.templateId() + ";B" + crafter + ";" + EFFECTS_TRANSFORMER.serialize(crafted.effects()));
    }

    /**
     * The recipe is valid, but the craft has failed
     */
    public static CraftResult failed() {
        return new CraftResult("EF");
    }

    /**
     * The ingredients do not match any recipe of the skill
     */
    public static CraftResult invalidRecipe() {
        return new CraftResult("EI");
    }
}
