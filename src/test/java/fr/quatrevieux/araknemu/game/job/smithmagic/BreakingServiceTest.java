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
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BreakingServiceTest extends GameBaseCase {
    private BreakingService service;
    private ItemService itemService;
    private RandomUtil random;

    /**
     * Value returned by random.decimal(0.2) : the random factor of the power is 0.9 + this value
     */
    private double factor;

    /**
     * Value returned by random.decimal(1) : chance of the last base rune
     */
    private double lastRune;

    /**
     * Value returned by random.decimal(100) : chance of the heavy runes
     */
    private double heavy;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();
        dataSet.pushRunes();
        dataSet.pushItemTemplate(new ItemTemplate(90010, 1, "Amulette niveau 100", 100, new ArrayList<>(), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(90011, 48, "Ressource", 1, new ArrayList<>(), 1, "", 0, "", 1));

        factor = 0.1;
        lastRune = 0.5;
        heavy = 99;

        random = Mockito.mock(RandomUtil.class);
        Mockito.when(random.decimal(Mockito.anyDouble())).thenAnswer(invocation -> {
            final double max = invocation.getArgument(0);

            if (max == 100) {
                return heavy;
            }

            return max == 1 ? lastRune : factor;
        });

        itemService = container.get(ItemService.class);
        service = new BreakingService(itemService, container.get(ItemTemplateRepository.class), container.get(ItemEffectTemplates.class), random);
    }

    @Test
    void breakable() {
        assertTrue(service.breakable(itemService.create(39)));   // Amulet
        assertTrue(service.breakable(itemService.create(40)));   // Weapon
        assertTrue(service.breakable(itemService.create(2411))); // Helmet
        assertFalse(service.breakable(itemService.create(694)));  // Dofus
        assertFalse(service.breakable(itemService.create(90011))); // Resource
        assertFalse(service.breakable(itemService.create(1519))); // Rune
        assertFalse(service.breakable(itemService.create(BreakingService.FRAGMENT)));
    }

    @Test
    void intermediateRate() {
        assertEquals(1, BreakingService.intermediateRate(Arrays.asList(rune(1519, SmithmagicCharacteristic.STRENGTH, 1)), 0));
        assertEquals(5, BreakingService.intermediateRate(Arrays.asList(rune(1519, SmithmagicCharacteristic.STRENGTH, 1), rune(1545, SmithmagicCharacteristic.STRENGTH, 3)), 1));
        assertEquals(20, BreakingService.intermediateRate(Arrays.asList(rune(1519, SmithmagicCharacteristic.STRENGTH, 1), rune(1545, SmithmagicCharacteristic.STRENGTH, 3), rune(1551, SmithmagicCharacteristic.STRENGTH, 10)), 2));
        assertEquals(62, BreakingService.intermediateRate(Arrays.asList(rune(1523, SmithmagicCharacteristic.VITALITY, 3), rune(1548, SmithmagicCharacteristic.VITALITY, 10), rune(1554, SmithmagicCharacteristic.VITALITY, 30)), 2));
    }

    @Test
    void heavyRuneChance() {
        assertEquals(47.43, BreakingService.heavyRuneChance(100, 1, 100), 0.01);
        assertEquals(1.9, BreakingService.heavyRuneChance(100, 1, 20), 0.01);
        assertEquals(66.66, BreakingService.heavyRuneChance(100, 1, 200), 0.01);
        assertEquals(66.66, BreakingService.heavyRuneChance(51, 60, 1), 0.01);
    }

    @Test
    void breakItemsShouldGiveTheBiggestRunesFirst() {
        // 30 * 2/3 = 20 : one Ra Fo (-10), two Pa Fo (-6), and 4 Fo
        assertEquals(runes(1551, 1, 1545, 2, 1519, 4), service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 30))));
    }

    @Test
    void breakItemsWithChanceOfTheLastRune() {
        // 8 * 2/3 = 5.33 : one Pa Fo, two Fo, and 33% chance of a third one
        assertEquals(runes(1545, 1, 1519, 2), service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 8))));

        lastRune = 0.3;
        assertEquals(runes(1545, 1, 1519, 3), service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 8))));
    }

    @Test
    void breakItemsWithRandomFactor() {
        // 8 * 2/3 * 0.9 = 4.8 : no Pa Fo, 4 Fo and 80% chance of a fifth one
        factor = 0;
        assertEquals(runes(1519, 5), service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 8))));

        // 34 * 2/3 * 0.9 = 20.4 : Ra Fo is sure from +34
        assertEquals(1, service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 34))).get(1551));
        assertEquals(null, service.runes(breakItem(90010, line(Effect.ADD_STRENGTH, 33))).get(1551));
    }

    @Test
    void breakItemsShouldKeepTheLowestRuneIdOnDuplicate() {
        factor = 0;

        // 104 * 2/3 * 0.9 = 62.4 : Ra Vi (-30), 32.4 : Pa Vi (-10), 22.4 : Pa Vi (-10), 12.4 : 4 Vi
        assertEquals(runes(1554, 1, 1548, 2, 1523, 4), service.runes(breakItem(90010, line(Effect.ADD_VITALITY, 104))));
    }

    @Test
    void breakItemsHeavyRune() {
        // Level 100, 1 AP : 47.43%
        heavy = 47;
        assertEquals(runes(1557, 1), service.runes(breakItem(90010, line(Effect.ADD_ACTION_POINTS, 1))));

        heavy = 48;
        assertEquals(Collections.emptyMap(), service.runes(breakItem(90010, line(Effect.ADD_ACTION_POINTS, 1))));
    }

    @Test
    void breakItemsShouldIgnoreNegativeLinesAndLinesWithoutRune() {
        assertEquals(Collections.emptyMap(), service.runes(breakItem(90010, line(Effect.SUB_STRENGTH, 30), line(Effect.ADD_WISDOM, 30))));
    }

    @Test
    void breakItemsWithQuantityAndSeveralItems() {
        Map<Item, Integer> items = new LinkedHashMap<>();
        items.put(item(90010, line(Effect.ADD_STRENGTH, 30)), 2);
        items.put(item(90010, line(Effect.ADD_STRENGTH, 8), line(Effect.ADD_VITALITY, 5)), 1);

        Item fragment = service.breakItems(items);

        assertEquals(BreakingService.FRAGMENT, fragment.template().id());
        assertEquals(runes(1551, 2, 1545, 5, 1519, 10, 1523, 1), service.runes(fragment));
    }

    @Test
    void fragmentEffectsShouldBeKeptOnRetrieve() {
        Item fragment = breakItem(90010, line(Effect.ADD_STRENGTH, 30));
        Item retrieved = itemService.retrieve(BreakingService.FRAGMENT, fragment.effects().stream().map(e -> e.toTemplate()).collect(java.util.stream.Collectors.toList()));

        assertEquals(fragment, retrieved);
        assertEquals(runes(1551, 1, 1545, 2, 1519, 4), service.runes(retrieved));
    }

    @Test
    void open() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        Item fragment = breakItem(90010, line(Effect.ADD_STRENGTH, 30));

        service.open(player, fragment);

        assertEquals(1, quantity(player, 1551));
        assertEquals(2, quantity(player, 1545));
        assertEquals(4, quantity(player, 1519));

        // The runes show their characteristic
        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == 1551) {
                assertEquals(Effect.ADD_STRENGTH, entry.item().effects().get(0).effect());
                assertEquals(10, entry.item().effects().get(0).toTemplate().min());
            }
        }
    }

    @Test
    void openEmptyFragment() throws Exception {
        ExplorationPlayer player = explorationPlayer();
        int count = 0;

        for (InventoryEntry entry : player.inventory()) {
            ++count;
        }

        service.open(player, itemService.create(BreakingService.FRAGMENT));

        int after = 0;

        for (InventoryEntry entry : player.inventory()) {
            ++after;
        }

        assertEquals(count, after);
    }

    private Item breakItem(int templateId, ItemTemplateEffectEntry... effects) {
        return service.breakItems(Collections.singletonMap(item(templateId, effects), 1));
    }

    private Item item(int templateId, ItemTemplateEffectEntry... effects) {
        return itemService.retrieve(templateId, Arrays.asList(effects));
    }

    private static ItemTemplateEffectEntry line(Effect effect, int value) {
        return new ItemTemplateEffectEntry(effect, value, 0, 0, "0d0+" + value);
    }

    private static Rune rune(int id, SmithmagicCharacteristic characteristic, int bonus) {
        return new Rune(id, characteristic, bonus);
    }

    private static Map<Integer, Integer> runes(int... values) {
        Map<Integer, Integer> runes = new LinkedHashMap<>();

        for (int i = 0; i < values.length; i += 2) {
            runes.put(values[i], values[i + 1]);
        }

        return runes;
    }

    private static int quantity(ExplorationPlayer player, int templateId) {
        int quantity = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == templateId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }
}
