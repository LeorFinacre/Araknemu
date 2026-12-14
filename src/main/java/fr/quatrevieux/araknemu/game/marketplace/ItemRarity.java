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

package fr.quatrevieux.araknemu.game.marketplace;

import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardItemRepository;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compute the rarity of the items, used as price multiplier by the marketplace bot
 *
 * The rarity depends on the easiest way to obtain the item :
 * - a harvested item is common (rarity 1)
 * - a dropped item has a rarity of (reference rate / best drop rate) ^ exponent, between 1 and the maximum rarity
 * - a crafted item has the rarity of its rarest ingredient
 * - an item without known way to obtain it is common
 */
final class ItemRarity {
    private final double referenceRate;
    private final double exponent;
    private final double maxRarity;

    private final Set<Integer> harvested = new HashSet<>();
    private final Map<Integer, Double> bestDropRates = new HashMap<>();
    private final Map<Integer, List<CraftRecipe>> recipes = new HashMap<>();

    private final Map<Integer, Double> computed = new HashMap<>();
    private final Set<Integer> computing = new HashSet<>();

    /**
     * @param referenceRate The drop rate, in percent, from which an item is considered as common
     * @param exponent The exponent applied on the drop rate ratio. Use 0 to disable the rarity
     * @param maxRarity The maximum rarity multiplier
     */
    ItemRarity(MonsterRewardItemRepository dropRepository, JobSkillRepository skillRepository, CraftRecipeRepository recipeRepository, double referenceRate, double exponent, double maxRarity) {
        this.referenceRate = referenceRate;
        this.exponent = exponent;
        this.maxRarity = Math.max(maxRarity, 1);

        for (JobSkill skill : skillRepository.all()) {
            if (skill.harvest()) {
                harvested.add(skill.harvestedItemId());
            }
        }

        for (List<MonsterRewardItem> drops : dropRepository.all().values()) {
            for (MonsterRewardItem drop : drops) {
                if (drop.rate() > 0) {
                    bestDropRates.merge(drop.itemTemplateId(), drop.rate(), Math::max);
                }
            }
        }

        for (CraftRecipe recipe : recipeRepository.all()) {
            recipes.computeIfAbsent(recipe.itemTemplateId(), id -> new ArrayList<>()).add(recipe);
        }
    }

    /**
     * Get the rarity multiplier of the item
     *
     * @param itemTemplateId The item template id
     *
     * @return The rarity, greater or equal to 1
     */
    public double get(int itemTemplateId) {
        final Double rarity = computed.get(itemTemplateId);

        if (rarity != null) {
            return rarity;
        }

        // Recipe cycle : this way to obtain the item is ignored
        if (!computing.add(itemTemplateId)) {
            return Double.POSITIVE_INFINITY;
        }

        double value = compute(itemTemplateId);

        computing.remove(itemTemplateId);

        if (Double.isInfinite(value)) {
            value = 1;
        }

        computed.put(itemTemplateId, value);

        return value;
    }

    private double compute(int itemTemplateId) {
        if (harvested.contains(itemTemplateId)) {
            return 1;
        }

        final @Nullable Double dropRate = bestDropRates.get(itemTemplateId);
        final @Nullable List<CraftRecipe> itemRecipes = recipes.get(itemTemplateId);

        if (dropRate == null && itemRecipes == null) {
            return 1;
        }

        double rarity = Double.POSITIVE_INFINITY;

        if (dropRate != null) {
            rarity = dropRarity(dropRate);
        }

        if (itemRecipes != null) {
            for (CraftRecipe recipe : itemRecipes) {
                rarity = Math.min(rarity, craftRarity(recipe));
            }
        }

        return rarity;
    }

    private double dropRarity(double rate) {
        final double rarity = Math.pow(referenceRate / rate, exponent);

        return Math.min(Math.max(rarity, 1), maxRarity);
    }

    private double craftRarity(CraftRecipe recipe) {
        double rarity = 1;

        for (int ingredient : recipe.ingredients().keySet()) {
            rarity = Math.max(rarity, get(ingredient));
        }

        return rarity;
    }
}
