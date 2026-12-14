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

package fr.quatrevieux.araknemu.game.job.smithmagic;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Smithmagic potion which changes the neutral damage of a weapon to another element
 *
 * The level of the potion gives the percent of damage kept, and the difficulty :
 * - level 1 : 50% of the damage
 * - level 25 : 65% of the damage
 * - level 50 : 85% of the damage
 */
public final class ElementPotion {
    /**
     * Item type of the smithmagic potions
     */
    public static final int ITEM_TYPE = 26;

    private static final Map<Integer, Effect> ELEMENT_BY_POTION = new HashMap<>();

    static {
        ELEMENT_BY_POTION.put(1333, Effect.INFLICT_DAMAGE_FIRE);  // Potion d'Etincelle
        ELEMENT_BY_POTION.put(1335, Effect.INFLICT_DAMAGE_WATER); // Potion de Crachin
        ELEMENT_BY_POTION.put(1337, Effect.INFLICT_DAMAGE_WIND);  // Potion de Courant d'Air
        ELEMENT_BY_POTION.put(1338, Effect.INFLICT_DAMAGE_EARTH); // Potion de Secousse
        ELEMENT_BY_POTION.put(1340, Effect.INFLICT_DAMAGE_EARTH); // Potion d'Eboulement
        ELEMENT_BY_POTION.put(1341, Effect.INFLICT_DAMAGE_WATER); // Potion d'Averse
        ELEMENT_BY_POTION.put(1342, Effect.INFLICT_DAMAGE_WIND);  // Potion de Rafale
        ELEMENT_BY_POTION.put(1343, Effect.INFLICT_DAMAGE_FIRE);  // Potion de Flambée
        ELEMENT_BY_POTION.put(1345, Effect.INFLICT_DAMAGE_FIRE);  // Potion d'Incendie
        ELEMENT_BY_POTION.put(1346, Effect.INFLICT_DAMAGE_WATER); // Potion de Tsunami
        ELEMENT_BY_POTION.put(1347, Effect.INFLICT_DAMAGE_WIND);  // Potion d'Ouragan
        ELEMENT_BY_POTION.put(1348, Effect.INFLICT_DAMAGE_EARTH); // Potion de Séisme
    }

    private final int templateId;
    private final Effect element;
    private final int level;

    public ElementPotion(int templateId, Effect element, int level) {
        this.templateId = templateId;
        this.element = element;
        this.level = level;
    }

    /**
     * The item template id of the potion
     */
    public int templateId() {
        return templateId;
    }

    /**
     * The new damage effect of the weapon
     */
    public Effect element() {
        return element;
    }

    /**
     * The level of the potion
     */
    public int level() {
        return level;
    }

    /**
     * Percent of the damage kept by the weapon
     */
    public int damagePercent() {
        if (level <= 1) {
            return 50;
        }

        return level <= 25 ? 65 : 85;
    }

    /**
     * Compute the chance of success, in percent
     * The chance is bounded between job level / 20 and 100 - job level / 20
     *
     * @param jobLevel The smithmagic job level
     * @param weaponLevel The level of the weapon
     */
    public int chance(int jobLevel, int weaponLevel) {
        final int difficulty;

        if (level <= 1) {
            difficulty = 100;
        } else if (level <= 25) {
            difficulty = 175;
        } else {
            difficulty = 350;
        }

        final int chance = jobLevel * 100 / (difficulty + weaponLevel);

        return Math.max(Math.min(chance, 100 - jobLevel / 20), jobLevel / 20);
    }

    /**
     * Create the potion from its item template
     *
     * @return The potion, or null if the item is not an element potion
     */
    public static @Nullable ElementPotion fromTemplate(ItemTemplate template) {
        final Effect element = ELEMENT_BY_POTION.get(template.id());

        if (template.type() != ITEM_TYPE || element == null) {
            return null;
        }

        return new ElementPotion(template.id(), element, template.level());
    }
}
