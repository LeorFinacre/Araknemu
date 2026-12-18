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

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.job.JobService;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handle the smithmagic : modification of the characteristics of the items with runes, and of the element of the weapons with potions
 */
public final class SmithmagicService {
    /**
     * Item template id of the signature rune, which adds the name of the smithmagus on the item
     */
    public static final int SIGNATURE_RUNE = 7508;

    /**
     * Minimal job level for signing an item
     */
    public static final int SIGNATURE_MIN_LEVEL = 100;

    /**
     * The item type modified by each smithmagic skill
     */
    /**
     * Experience gained by item level and rune weight
     */
    private static final List<@NonNegative Integer> EXPERIENCE_STEPS = Arrays.asList(10, 25, 50, 100, 250, 500, 1000);

    private static final Map<Integer, Integer> ITEM_TYPE_BY_SKILL = new HashMap<>();

    static {
        ITEM_TYPE_BY_SKILL.put(1, 5);     // Reforger une Dague
        ITEM_TYPE_BY_SKILL.put(113, 6);   // Reforger une Epée
        ITEM_TYPE_BY_SKILL.put(115, 19);  // Reforger une Hache
        ITEM_TYPE_BY_SKILL.put(116, 7);   // Reforger un Marteau
        ITEM_TYPE_BY_SKILL.put(117, 8);   // Reforger une Pelle
        ITEM_TYPE_BY_SKILL.put(118, 2);   // Resculpter un Arc
        ITEM_TYPE_BY_SKILL.put(119, 3);   // Resculpter une Baguette
        ITEM_TYPE_BY_SKILL.put(120, 4);   // Resculpter un Bâton
        ITEM_TYPE_BY_SKILL.put(163, 11);  // Améliorer des Bottes
        ITEM_TYPE_BY_SKILL.put(164, 10);  // Améliorer une Ceinture
        ITEM_TYPE_BY_SKILL.put(165, 17);  // Améliorer une Cape
        ITEM_TYPE_BY_SKILL.put(166, 16);  // Améliorer un Chapeau
        ITEM_TYPE_BY_SKILL.put(167, 81);  // Améliorer un Sac
        ITEM_TYPE_BY_SKILL.put(168, 9);   // Améliorer un Anneau
        ITEM_TYPE_BY_SKILL.put(169, 1);   // Améliorer une Amulette
    }

    private final ItemService itemService;
    private final JobService jobService;
    private final RandomUtil random;
    private final ItemEffectTemplates effectTemplates;

    public SmithmagicService(ItemService itemService, JobService jobService, RandomUtil random, ItemEffectTemplates effectTemplates) {
        this.itemService = itemService;
        this.jobService = jobService;
        this.random = random;
        this.effectTemplates = effectTemplates;
    }

    /**
     * Create the smithmagic effects of an item
     *
     * @param effects The item effects
     */
    public SmithmagicEffects effects(List<ItemTemplateEffectEntry> effects) {
        return new SmithmagicEffects(effectTemplates, effects);
    }

    /**
     * Get the smithmagic skills
     */
    public List<JobSkill> skills() {
        final List<JobSkill> skills = new ArrayList<>();

        for (JobSkill skill : jobService.craftSkills()) {
            if (ITEM_TYPE_BY_SKILL.containsKey(skill.id())) {
                skills.add(skill);
            }
        }

        return skills;
    }

    /**
     * Get the type of the items modified by the skill
     *
     * @return The item type, or null if the skill is not a smithmagic skill
     */
    public @Nullable Integer itemType(int skillId) {
        return ITEM_TYPE_BY_SKILL.get(skillId);
    }

    /**
     * Open the smithmagic table of the skill
     *
     * @param player The smithmagus
     * @param job The smithmagic job
     * @param skill The smithmagic skill
     */
    public void open(ExplorationPlayer player, GameJob job, JobSkill skill) {
        final Integer itemType = itemType(skill.id());

        if (itemType != null) {
            player.interactions().start(new SmithmagicExchangeParty(player, job, skill, itemType, this).dialog());
        }
    }

    /**
     * Apply a rune on an item
     * The effects are modified according to the result
     *
     * @param template The template of the modified item
     * @param effects The effects of the item
     * @param rune The applied rune
     *
     * @return The result of the operation
     */
    public Result applyRune(ItemTemplate template, SmithmagicEffects effects, Rune rune) {
        final SmithmagicChance chance = SmithmagicChance.compute(template, effects, rune);
        final int roll = random.rand(1, 100);
        final SmithmagicCharacteristic characteristic = rune.characteristic();

        if (roll <= chance.critical()) {
            effects.set(characteristic, effects.value(characteristic) + rune.bonus());

            return Result.CRITICAL_SUCCESS;
        }

        if (roll <= chance.critical() + chance.neutral()) {
            effects.set(characteristic, effects.value(characteristic) + rune.bonus());
            loseWeight(template, effects, rune.weight(), characteristic);

            return Result.NEUTRAL_SUCCESS;
        }

        loseWeight(template, effects, rune.weight(), null);

        return Result.FAILURE;
    }

    /**
     * Apply an element potion on a weapon
     *
     * @param effects The effects of the weapon
     * @param potion The applied potion
     * @param jobLevel The smithmagic job level
     * @param weaponLevel The level of the weapon
     *
     * @return true on success
     */
    public boolean applyPotion(SmithmagicEffects effects, ElementPotion potion, int jobLevel, int weaponLevel) {
        if (random.rand(1, 100) > potion.chance(jobLevel, weaponLevel)) {
            return false;
        }

        effects.changeElement(potion.element(), potion.damagePercent());

        return true;
    }

    /**
     * Get the job experience gained by a smithmagic operation
     *
     * @param itemLevel The level of the modified item
     * @param weight The weight of the rune
     */
    public @NonNegative int experience(int itemLevel, int weight) {
        return itemLevel <= 100 ? lowLevelExperience(itemLevel, weight) : highLevelExperience(itemLevel, weight);
    }

    ItemService itemService() {
        return itemService;
    }

    JobService jobService() {
        return jobService;
    }

    /**
     * Experience for the items up to the level 100
     */
    private static @NonNegative int lowLevelExperience(int itemLevel, int weight) {
        if (itemLevel <= 1) {
            return weight <= 10 ? 10 : weight <= 50 ? 25 : 50;
        }

        if (itemLevel <= 25) {
            return weight <= 10 ? 10 : 50;
        }

        if (itemLevel <= 50) {
            return experienceByWeight(weight, 1, 0);
        }

        return itemLevel <= 75 ? experienceByWeight(weight, 3, 1) : experienceByWeight(weight, 3, 2);
    }

    /**
     * Experience for the items above the level 100
     */
    private static @NonNegative int highLevelExperience(int itemLevel, int weight) {
        if (itemLevel <= 125) {
            return experienceByWeight(weight, 3, 3);
        }

        if (itemLevel <= 150) {
            return weight <= 10 ? 250 : 1000;
        }

        if (itemLevel <= 175) {
            return weight <= 1 ? 250 : weight <= 10 ? 500 : 1000;
        }

        return weight <= 1 ? 500 : 1000;
    }

    /**
     * Get the experience for the weight thresholds : smallLimit, 10, 50 and above
     * The experience is taken in {@link SmithmagicService#EXPERIENCE_STEPS}, from the given first step
     */
    private static @NonNegative int experienceByWeight(int weight, int smallLimit, int firstStep) {
        final int step;

        if (weight <= smallLimit) {
            step = firstStep;
        } else if (weight <= 10) {
            step = firstStep + 1;
        } else {
            step = weight <= 50 ? firstStep + 2 : firstStep + 3;
        }

        return EXPERIENCE_STEPS.get(step);
    }

    /**
     * Remove characteristics from the item, up to the given weight
     *
     * The well absorbs the loss first. The lines exceeding their maximum (overmax or exotic) are removed in priority.
     * When the removed weight exceeds the loss, the excess is stored in the well.
     *
     * @param template The item template
     * @param effects The item effects
     * @param weight The weight to remove
     * @param kept The line which cannot be removed (the line of the rune on a neutral success)
     */
    @SuppressWarnings("argument") // The candidates list is not empty, and the max points is positive
    private void loseWeight(ItemTemplate template, SmithmagicEffects effects, double weight, @Nullable SmithmagicCharacteristic kept) {
        final Map<SmithmagicCharacteristic, SmithmagicChance.Jet> jets = SmithmagicChance.jets(template);

        int well = effects.well();
        final int absorbed = (int) Math.min(well, Math.ceil(weight));
        double loss = weight - absorbed;

        well -= absorbed;

        while (loss > 0) {
            final List<SmithmagicCharacteristic> candidates = candidates(jets, effects, kept);

            if (candidates.isEmpty()) {
                break;
            }

            final SmithmagicCharacteristic characteristic = candidates.get(random.rand(0, candidates.size() - 1));
            final int value = effects.value(characteristic);
            final int maxPoints = Math.max((int) Math.ceil(loss / characteristic.weight()), 1);
            final int points = Math.min(random.rand(1, maxPoints), value);

            effects.set(characteristic, value - points);
            loss -= points * characteristic.weight();
        }

        if (loss < 0) {
            well += (int) Math.floor(-loss);
        }

        effects.setWell(well);
    }

    /**
     * Get the lines which can lose points
     * The lines exceeding their maximum (or which do not exist on the template) are returned in priority
     */
    private static List<SmithmagicCharacteristic> candidates(Map<SmithmagicCharacteristic, SmithmagicChance.Jet> jets, SmithmagicEffects effects, @Nullable SmithmagicCharacteristic kept) {
        final List<SmithmagicCharacteristic> exceeding = new ArrayList<>();
        final List<SmithmagicCharacteristic> others = new ArrayList<>();

        for (Map.Entry<SmithmagicCharacteristic, Integer> line : effects.lines().entrySet()) {
            if (line.getKey() == kept || line.getValue() <= 0) {
                continue;
            }

            final SmithmagicChance.Jet jet = jets.get(line.getKey());

            if (jet == null || line.getValue() > jet.max()) {
                exceeding.add(line.getKey());
            } else {
                others.add(line.getKey());
            }
        }

        return exceeding.isEmpty() ? others : exceeding;
    }

    /**
     * Result of a rune
     */
    public enum Result {
        /**
         * The rune is applied without loss
         */
        CRITICAL_SUCCESS,

        /**
         * The rune is applied, but other characteristics are lost
         */
        NEUTRAL_SUCCESS,

        /**
         * The rune is not applied, and characteristics are lost
         */
        FAILURE,
    }
}
