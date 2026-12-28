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

package fr.quatrevieux.araknemu.game.item.living;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.object.SpriteAccessories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LivingItemServiceTest extends GameBaseCase {
    private LivingItemService service;
    private ItemService itemService;
    private ExplorationPlayer exploration;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(9234, LivingItem.ITEM_TYPE, "Chapeau Obvijevan", 1, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_MOOD, 0, 0, 1, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, 1, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, 16, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_EXPERIENCE, 0, 0, 0, "")
        ), 1, "", 0, "", 1));
        dataSet.pushItemTemplate(new ItemTemplate(8001, 16, "Chapeau", 1, Collections.singletonList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 5, 0, "0d0+5")
        ), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new ItemTemplate(8002, 16, "Chapeau repas", 40, Collections.singletonList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 5, 0, "0d0+5")
        ), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new ItemTemplate(8003, 17, "Cape", 1, Collections.singletonList(
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 5, 5, 0, "0d0+5")
        ), 1, "", 0, "", 10));

        itemService = container.get(ItemService.class);
        service = new LivingItemService(itemService, Clock.fixed(LocalDateTime.of(2026, 12, 28, 18, 30).atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault()));
        exploration = explorationPlayer();
        player = exploration.player();
        requestStack.clear();
    }

    @Test
    void associate() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        InventoryEntry hat = player.inventory().add(itemService.create(8001), 1, 6);
        requestStack.clear();

        assertTrue(service.associate(player, obvi, 6));

        assertFalse(has(obvi.id()));
        LivingItem living = LivingItemService.living(hat).get();
        assertEquals(9234, living.template());
        assertEquals(16, living.type());
        assertEquals(1, living.skin());
        assertTrue(hat.effects().stream().anyMatch(effect -> effect.effect() == Effect.ADD_STRENGTH));
        requestStack.assertOne(new SpriteAccessories(player.id(), player.spriteInfo().accessories()));
        assertTrue(player.spriteInfo().accessories().toString().contains("2412~16~1"));
    }

    @Test
    void associateWithoutHost() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));

        assertFalse(service.associate(player, obvi, 6));
        requestStack.assertLast(Error.livingItemNeedsHost());
        assertTrue(has(obvi.id()));
    }

    @Test
    void associateOnBadType() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        player.inventory().add(itemService.create(8003), 1, 7);

        assertFalse(service.associate(player, obvi, 7));
        requestStack.assertLast(Error.livingItemNeedsHost());
    }

    @Test
    void associateOnAlreadyAssociated() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        player.inventory().add(itemService.create(8001), 1, 6);
        service.associate(player, obvi, 6);

        InventoryEntry other = player.inventory().add(itemService.create(9234));

        assertFalse(service.associate(player, other, 6));
        assertTrue(has(other.id()));
    }

    @Test
    void dissociate() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        InventoryEntry hat = player.inventory().add(itemService.create(8001), 1, 6);
        service.associate(player, obvi, 6);
        service.changeSkin(player, hat, 1);
        requestStack.clear();

        assertTrue(service.dissociate(player, hat));

        assertFalse(LivingItemService.living(hat).isPresent());
        assertEquals(1, hat.effects().size());

        InventoryEntry newObvi = findByTemplate(9234);
        LivingItem living = LivingItemService.living(newObvi).get();
        assertEquals(0, living.template());
        assertEquals(16, living.type());
        requestStack.assertOne(new SpriteAccessories(player.id(), player.spriteInfo().accessories()));

        assertFalse(service.dissociate(player, hat));
    }

    @Test
    void feed() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        InventoryEntry hat = player.inventory().add(itemService.create(8001), 1, 6);
        service.associate(player, obvi, 6);
        InventoryEntry food = player.inventory().add(itemService.create(8002), 2, -1);

        assertTrue(service.feed(player, hat, food));

        assertEquals(1, food.quantity());
        LivingItem living = LivingItemService.living(hat).get();
        assertEquals(20, living.experience());
        assertEquals(LivingItem.MOOD_SATISFIED, living.mood());
        assertEquals(LocalDateTime.of(2026, 12, 28, 18, 30), living.lastMeal());

        // Second meal : fat
        assertTrue(service.feed(player, hat, food));
        assertFalse(has(food.id()));
        assertEquals(LivingItem.MOOD_FAT, LivingItemService.living(hat).get().mood());

        // Fat : refuses to eat
        InventoryEntry other = player.inventory().add(itemService.create(8002), 1, -1);
        assertFalse(service.feed(player, hat, other));
        requestStack.assertLast(Error.livingItemNotHungry());
        assertTrue(has(other.id()));
    }

    @Test
    void feedWithBadFood() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));
        InventoryEntry hat = player.inventory().add(itemService.create(8001), 1, 6);
        service.associate(player, obvi, 6);

        InventoryEntry cape = player.inventory().add(itemService.create(8003), 1, -1);
        InventoryEntry otherObvi = player.inventory().add(itemService.create(9234), 1, -1);

        assertFalse(service.feed(player, hat, cape));
        assertFalse(service.feed(player, hat, otherObvi));
        assertFalse(service.feed(player, hat, hat));
        assertFalse(service.feed(player, otherObvi, cape));
        assertTrue(has(cape.id()));
    }

    @Test
    void changeSkin() {
        InventoryEntry obvi = player.inventory().add(itemService.create(9234));

        assertFalse(service.changeSkin(player, obvi, 2));
        assertTrue(service.changeSkin(player, obvi, 1));
        assertEquals(1, LivingItemService.living(obvi).get().skin());
    }

    @Test
    void refreshMoodsOnJoinGame() {
        List<ItemTemplateEffectEntry> effects = new ArrayList<>(itemService.create(8001).effects().stream().map(effect -> effect.toTemplate()).collect(java.util.stream.Collectors.toList()));
        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TEMPLATE, 0, 0, 9234, ""));
        effects.add(new ItemTemplateEffectEntry(Effect.LIVING_ITEM_MOOD, 0, 0, 1, ""));
        effects.add(new ItemTemplateEffectEntry(Effect.PET_LAST_MEAL_DATE, 2026, 1120, 1015, ""));

        InventoryEntry hat = player.inventory().add(itemService.retrieve(8001, effects), 1, -1);

        service.refreshMoods(player);

        assertEquals(LivingItem.MOOD_LEAN, LivingItemService.living(hat).get().mood());
    }

    private boolean has(int id) {
        for (InventoryEntry entry : player.inventory()) {
            if (entry.id() == id) {
                return true;
            }
        }

        return false;
    }

    private InventoryEntry findByTemplate(int templateId) {
        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == templateId) {
                return entry;
            }
        }

        throw new IllegalStateException("Not found");
    }
}
