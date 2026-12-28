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

package fr.quatrevieux.araknemu.game.player.incarnation;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * An incarnation : a weapon which transforms the character who equips it
 *
 * The transformed character takes the appearance of the incarnation, and casts only its spells.
 * The experience won in fight goes to the weapon : its level, stored by the effect {@link Effect#INCARNATION_LEVEL},
 * raises the level of the spells on the levels 10, 20, 30, 40 and 50.
 *
 * The effect stores the experience as first parameter, and the level as third parameter (displayed by the client).
 */
public final class Incarnation {
    /**
     * Maximal level of an incarnation
     */
    public static final int MAX_LEVEL = 50;

    /**
     * Maximal level of the spells of an incarnation
     */
    public static final int MAX_SPELL_LEVEL = 6;

    private static final Map<Integer, Incarnation> BY_WEAPON = new HashMap<>();

    static {
        // The bandits of the Cania plains
        register(new Incarnation(10126, 8035, 1541)); // Bandit fine-lame
        register(new Incarnation(10125, 8032, 1561)); // Bandit archer
        register(new Incarnation(10127, 8033, 1581)); // Bandit baroudeur
        register(new Incarnation(10133, 8034, 1601)); // Bandit ensorceleur
    }

    private final int weapon;
    private final int gfxId;
    private final int[] spells;

    /**
     * @param weapon The item template id of the weapon
     * @param gfxId The appearance of the transformed character
     * @param firstSpell The first of the 20 consecutive spells of the incarnation
     */
    private Incarnation(int weapon, int gfxId, int firstSpell) {
        this.weapon = weapon;
        this.gfxId = gfxId;
        this.spells = new int[20];

        for (int i = 0; i < spells.length; ++i) {
            spells[i] = firstSpell + i;
        }
    }

    /**
     * The item template id of the weapon
     */
    public int weapon() {
        return weapon;
    }

    /**
     * The appearance of the transformed character
     */
    public int gfxId() {
        return gfxId;
    }

    /**
     * The spells of the incarnation, in the order of the spell bar
     */
    public int[] spells() {
        return spells.clone();
    }

    /**
     * Get the incarnation of a weapon
     *
     * @param templateId The item template id of the weapon
     */
    public static Optional<Incarnation> byWeapon(int templateId) {
        return Optional.ofNullable(BY_WEAPON.get(templateId));
    }

    /**
     * Get the incarnation of the weapon equipped in the inventory
     */
    public static Optional<Incarnation> equipped(PlayerInventory inventory) {
        return inventory.bySlot(WeaponSlot.SLOT_ID).flatMap(entry -> byWeapon(entry.templateId()));
    }

    /**
     * Get the experience of an incarnation weapon
     */
    public static @NonNegative long experience(Item weapon) {
        for (SpecialEffect effect : weapon.specials()) {
            if (effect.effect() == Effect.INCARNATION_LEVEL) {
                return effect.arguments()[0];
            }
        }

        return 0;
    }

    /**
     * Get the level of an incarnation weapon
     */
    public static @Positive int level(Item weapon) {
        return levelOf(experience(weapon));
    }

    /**
     * Get the level of the spells of an incarnation of the given level
     * The spells are raised on the levels 10, 20, 30, 40 and 50
     */
    public static @Positive int spellLevel(@Positive int level) {
        return Math.min(MAX_SPELL_LEVEL, 1 + level / 10);
    }

    /**
     * Get the minimal experience of a level
     */
    public static @NonNegative long experienceAt(int level) {
        if (level <= 1) {
            return 0;
        }

        final int capped = Math.min(level, MAX_LEVEL);

        return 250L * (2 * capped - 1) * capped + 250;
    }

    /**
     * Get the level reached with the given experience
     */
    public static @Positive int levelOf(@NonNegative long experience) {
        int level = 1;

        while (level < MAX_LEVEL && experience >= experienceAt(level + 1)) {
            ++level;
        }

        return level;
    }

    /**
     * Create the effect storing the experience and the level of an incarnation weapon
     */
    public static ItemTemplateEffectEntry effect(@NonNegative long experience) {
        final int capped = (int) Math.min(experience, experienceAt(MAX_LEVEL));

        return new ItemTemplateEffectEntry(Effect.INCARNATION_LEVEL, capped, 0, levelOf(capped), "");
    }

    private static void register(Incarnation incarnation) {
        BY_WEAPON.put(incarnation.weapon, incarnation);
    }
}
