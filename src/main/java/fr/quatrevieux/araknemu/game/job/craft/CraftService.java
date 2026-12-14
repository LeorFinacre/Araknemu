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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Handle the crafts : recipes and workshops
 */
public final class CraftService {
    /**
     * Delay between two crafts of a repeated craft, in milliseconds
     */
    public static final int REPEAT_DELAY = 1000;

    private final CraftRecipeRepository repository;
    private final JobService jobService;
    private final ItemService itemService;
    private final RandomUtil random;
    private final ScheduledExecutorService executor;

    private @MonotonicNonNull Map<Integer, List<CraftRecipe>> recipes;

    public CraftService(CraftRecipeRepository repository, JobService jobService, ItemService itemService, RandomUtil random, ScheduledExecutorService executor) {
        this.repository = repository;
        this.jobService = jobService;
        this.itemService = itemService;
        this.random = random;
        this.executor = executor;
    }

    /**
     * Get the craft skills which have at least one recipe
     */
    public List<JobSkill> skills() {
        final Map<Integer, List<CraftRecipe>> recipes = recipes();

        return jobService.craftSkills().stream()
            .filter(skill -> recipes.containsKey(skill.id()))
            .collect(Collectors.toList())
        ;
    }

    /**
     * Find the recipe matching exactly the given ingredients
     *
     * @param skillId The craft skill
     * @param ingredients The ingredients. The key is the item template id, and the value the quantity
     *
     * @return The recipe, or null if no recipe of the skill matches
     */
    public @Nullable CraftRecipe recipe(int skillId, Map<Integer, @Positive Integer> ingredients) {
        for (CraftRecipe recipe : recipes().getOrDefault(skillId, Collections.emptyList())) {
            if (recipe.ingredients().equals(ingredients)) {
                return recipe;
            }
        }

        return null;
    }

    /**
     * Open the craft table of the skill
     *
     * @param player The crafter
     * @param job The job of the crafter
     * @param skill The craft skill
     */
    public void open(ExplorationPlayer player, GameJob job, JobSkill skill) {
        player.interactions().start(new CraftExchangeParty(player, job, skill, this).dialog());
    }

    JobService jobService() {
        return jobService;
    }

    ItemService itemService() {
        return itemService;
    }

    /**
     * Check if a craft succeeds
     *
     * @param chance The success chance, in percent
     */
    boolean success(int chance) {
        return random.rand(1, 100) <= chance;
    }

    private Map<Integer, List<CraftRecipe>> recipes() {
        if (recipes != null) {
            return recipes;
        }

        final Map<Integer, List<CraftRecipe>> loaded = new HashMap<>();

        for (CraftRecipe recipe : repository.all()) {
            loaded.computeIfAbsent(recipe.skillId(), key -> new ArrayList<>()).add(recipe);
        }

        return recipes = loaded;
    }

    /**
     * Schedule the next craft of a repeated craft
     */
    ScheduledFuture<?> scheduleRepeat(Runnable craft) {
        return executor.schedule(craft, REPEAT_DELAY, TimeUnit.MILLISECONDS);
    }
}
