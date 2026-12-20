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
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.repository.item.ItemTemplateRepository;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffect;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Break items into a "Fragment Magique" with the skill "Briser un objet" of the "Concasseur Munster"
 * Using the fragment gives the runes extracted from the broken items
 *
 * The rules come from the wiki "Les taux de brisage" (forums.jeuxonline.info/sujet/1045383) :
 *
 * - The runes of the light characteristics (Fo, Vi, Sa, Ini...) are extracted from the power of the line :
 *   x = value * 2/3 * random(0.9, 1.1), in points of the characteristic.
 *   The biggest rune is extracted while x reaches its intermediate rate (two runes of the lower tier plus the rune itself :
 *   Fo = 1, Pa Fo = 2 * 1 + 3 = 5, Ra Fo = 2 * 5 + 10 = 20), and its bonus is removed from x.
 *   The remaining points give runes of the lowest tier, the decimal part being the chance of one more rune.
 *   So a Ra Fo is sure from +34, and a Pa Fo from +9, regardless of the item level.
 *
 * - The runes of the heavy characteristics (Ga Pa, Ga Pme, Po, Cri, Invo, Do...), without lower tier, are given at most once by line,
 *   with a chance depending on the item level : 1.5 * level² / weight^(5/4) + (value - 1) / weight * (66.66 - 1.5 * level² / weight^(5/4)),
 *   limited to 66.66%.
 *
 * The negative lines give nothing.
 */
public final class BreakingService {
    /**
     * The skill "Briser un objet" of the "Concasseur Munster"
     */
    public static final int SKILL = 181;

    /**
     * Item template id of the "Fragment Magique" given by the breaking
     */
    public static final int FRAGMENT = 8378;

    /**
     * Part of the line power which can be extracted : 2/3
     * The numerator and the denominator are kept apart to compute exact values (30 * 2 / 3 = 20, but 30 * (2 / 3) < 20)
     */
    private static final double EXTRACTED_POWER_NUMERATOR = 2;
    private static final double EXTRACTED_POWER_DENOMINATOR = 3;

    /**
     * Random part of the extracted power : the power is multiplied by a value between 0.9 and 1.1
     */
    private static final double RANDOM_FACTOR = 0.1;

    /**
     * Rune weight from which the runes are given by chance (the characteristics without lower tier rune, like Ga Pa)
     */
    private static final double HEAVY_RUNE_WEIGHT = 15;

    /**
     * Maximal chance of a heavy rune, in percent
     */
    private static final double MAX_HEAVY_RUNE_CHANCE = 66.66;

    /**
     * The item super types which can be broken : the equipment
     */
    private static final Set<SuperType> BREAKABLE = EnumSet.of(
        SuperType.AMULET,
        SuperType.WEAPON,
        SuperType.RING,
        SuperType.BELT,
        SuperType.BOOT,
        SuperType.SHIELD,
        SuperType.HELMET,
        SuperType.MANTLE
    );

    private final ItemService itemService;
    private final ItemTemplateRepository templateRepository;
    private final ItemEffectTemplates effectTemplates;
    private final RandomUtil random;

    /**
     * The runes by characteristic, sorted by bonus
     */
    private volatile @MonotonicNonNull Map<SmithmagicCharacteristic, List<Rune>> runes;

    public BreakingService(ItemService itemService, ItemTemplateRepository templateRepository, ItemEffectTemplates effectTemplates, RandomUtil random) {
        this.itemService = itemService;
        this.templateRepository = templateRepository;
        this.effectTemplates = effectTemplates;
        this.random = random;
    }

    /**
     * Check if the item can be broken : only the equipment can be broken
     */
    public boolean breakable(Item item) {
        return BREAKABLE.contains(item.type().superType());
    }

    /**
     * Break the items, and create the fragment containing the extracted runes
     * The items are not removed from the inventory
     *
     * @param items The broken items, with their quantity
     *
     * @return The "Fragment Magique". It may contain no rune.
     */
    @SuppressWarnings("argument") // The rune template ids and the quantities are positive
    public Item breakItems(Map<Item, @Positive Integer> items) {
        final Map<Integer, Integer> extracted = new LinkedHashMap<>();

        for (Map.Entry<Item, @Positive Integer> broken : items.entrySet()) {
            for (int i = 0; i < broken.getValue(); ++i) {
                extract(broken.getKey(), extracted);
            }
        }

        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();

        for (Map.Entry<Integer, Integer> rune : extracted.entrySet()) {
            effects.add(new ItemTemplateEffectEntry(Effect.RUNE_FRAGMENT, rune.getKey(), rune.getValue(), 0, ""));
        }

        return itemService.retrieve(FRAGMENT, effects);
    }

    /**
     * Get the runes contained by a fragment
     *
     * @return The quantity by rune item template id
     */
    public Map<Integer, @Positive Integer> runes(Item fragment) {
        final Map<Integer, @Positive Integer> runes = new LinkedHashMap<>();

        for (ItemEffect effect : fragment.effects()) {
            final ItemTemplateEffectEntry entry = effect.toTemplate();

            final int quantity = entry.max();

            if (entry.effect() == Effect.RUNE_FRAGMENT && quantity > 0) {
                runes.merge(entry.min(), quantity, (a, b) -> a + b);
            }
        }

        return runes;
    }

    /**
     * Open a fragment : the runes are added to the inventory of the player
     * The fragment is not removed
     *
     * @param player The player
     * @param fragment The used fragment
     */
    public void open(ExplorationPlayer player, Item fragment) {
        for (Map.Entry<Integer, @Positive Integer> rune : runes(fragment).entrySet()) {
            player.inventory().add(itemService.create(rune.getKey()), rune.getValue());
        }
    }

    /**
     * Extract the runes of one item
     *
     * @param item The broken item
     * @param extracted The extracted runes, by item template id, to fill
     */
    private void extract(Item item, Map<Integer, Integer> extracted) {
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();

        for (ItemEffect effect : item.effects()) {
            effects.add(effect.toTemplate());
        }

        final int level = item.template().level();

        for (Map.Entry<SmithmagicCharacteristic, Integer> line : new SmithmagicEffects(effectTemplates, effects).lines().entrySet()) {
            final List<Rune> tiers = runes().getOrDefault(line.getKey(), Collections.emptyList());

            if (line.getValue() <= 0 || tiers.isEmpty()) {
                continue;
            }

            if (tiers.size() == 1 && tiers.get(0).weight() >= HEAVY_RUNE_WEIGHT) {
                extractHeavy(tiers.get(0), line.getValue(), level, extracted);
            } else {
                extractByPower(tiers, line.getValue(), extracted);
            }
        }
    }

    /**
     * Extract the runes of a light characteristic, from the power of the line
     *
     * @param tiers The runes of the characteristic, sorted by bonus
     * @param value The value of the line
     * @param extracted The extracted runes to fill
     */
    private void extractByPower(List<Rune> tiers, int value, Map<Integer, Integer> extracted) {
        double power = value * EXTRACTED_POWER_NUMERATOR / EXTRACTED_POWER_DENOMINATOR * (1 - RANDOM_FACTOR + random.decimal(2 * RANDOM_FACTOR));

        for (int tier = tiers.size() - 1; tier > 0; --tier) {
            final Rune rune = tiers.get(tier);
            final double rate = intermediateRate(tiers, tier);

            while (power >= rate) {
                add(extracted, rune, 1);
                power -= rune.bonus();
            }
        }

        final Rune base = tiers.get(0);
        final double remaining = power / base.bonus();
        final int count = (int) Math.floor(remaining);

        add(extracted, base, count + (random.decimal(1) < remaining - count ? 1 : 0));
    }

    /**
     * Extract the rune of a heavy characteristic (Ga Pa, Ga Pme, Po...) by chance
     *
     * @param rune The rune of the characteristic
     * @param value The value of the line
     * @param level The item level
     * @param extracted The extracted runes to fill
     */
    private void extractHeavy(Rune rune, int value, int level, Map<Integer, Integer> extracted) {
        if (random.decimal(100) < heavyRuneChance(rune.weight(), value, level)) {
            add(extracted, rune, 1);
        }
    }

    /**
     * Get the chance of extracting a heavy rune, in percent
     *
     * @param weight The weight of the rune
     * @param value The value of the line
     * @param level The item level
     */
    static double heavyRuneChance(double weight, int value, int level) {
        final double levelPart = 1.5 * level * level / Math.pow(weight, 5.0 / 4.0);
        final double chance = levelPart + (value - 1) / weight * (MAX_HEAVY_RUNE_CHANCE - levelPart);

        return Math.max(Math.min(chance, MAX_HEAVY_RUNE_CHANCE), 0);
    }

    /**
     * Get the intermediate rate of a rune tier : the power needed for the rune
     * The rate of the lowest tier is its bonus, and the rate of the other tiers is their bonus plus two times the rate of the lower tier
     *
     * @param tiers The runes of the characteristic, sorted by bonus
     * @param tier The tier index
     */
    static double intermediateRate(List<Rune> tiers, int tier) {
        double rate = 0;

        for (int i = 0; i <= tier; ++i) {
            rate = tiers.get(i).bonus() + 2 * rate;
        }

        return rate;
    }

    private static void add(Map<Integer, Integer> extracted, Rune rune, int quantity) {
        if (quantity > 0) {
            extracted.merge(rune.templateId(), quantity, Integer::sum);
        }
    }

    /**
     * Get the runes by characteristic, sorted by bonus
     * When several runes have the same characteristic and bonus (like "Rune Vi" and "Rune Vie"), the lowest item template id is kept
     */
    private Map<SmithmagicCharacteristic, List<Rune>> runes() {
        Map<SmithmagicCharacteristic, List<Rune>> runes = this.runes;

        if (runes != null) {
            return runes;
        }

        runes = new EnumMap<>(SmithmagicCharacteristic.class);

        final List<ItemTemplate> templates = new ArrayList<>(templateRepository.load());

        templates.sort(Comparator.comparingInt(ItemTemplate::id));

        for (ItemTemplate template : templates) {
            final Rune rune = Rune.fromTemplate(template);

            if (rune == null) {
                continue;
            }

            final List<Rune> tiers = runes.computeIfAbsent(rune.characteristic(), key -> new ArrayList<>());

            if (tiers.stream().noneMatch(other -> other.bonus() == rune.bonus())) {
                tiers.add(rune);
            }
        }

        for (List<Rune> tiers : runes.values()) {
            tiers.sort(Comparator.comparingInt(Rune::bonus));
        }

        return this.runes = runes;
    }
}
