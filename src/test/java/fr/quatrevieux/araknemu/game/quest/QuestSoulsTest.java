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

package fr.quatrevieux.araknemu.game.quest;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.condition.PlayerConditions;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestSoulsTest extends GameBaseCase {
    private QuestSouls souls;
    private ItemService itemService;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplate(new ItemTemplate(7010, 85, "Pierre d'âme pleine", 1, Collections.emptyList(), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new ItemTemplate(9718, 83, "Gargantuesque pierre d'âme parfaite", 1, Collections.emptyList(), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new ItemTemplate(9690, 83, "Gigantesque pierre d'âme parfaite", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MONSTER_CAPTURE, 100, 0, 1000, "")), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new ItemTemplate(9720, 24, "Ame du Kralamoure", 1, Collections.emptyList(), 1, "", 0, "", 10));

        itemService = container.get(ItemService.class);
        souls = new QuestSouls(itemService);
        player = gamePlayer(true);
    }

    @Test
    void countWithoutStones() {
        assertEquals(0, souls.count(player, 31));
    }

    @Test
    void count() throws Exception {
        player.inventory().add(stone(31, 31, 34));
        player.inventory().add(stone(31), 2);

        assertEquals(4, souls.count(player, 31));
        assertEquals(1, souls.count(player, 34));
        assertEquals(0, souls.count(player, 36));
    }

    @Test
    void takeShouldKeepOtherSouls() throws Exception {
        player.inventory().add(stone(31, 34, 31));

        souls.take(player, 31, 2);

        assertEquals(0, souls.count(player, 31));
        assertEquals(1, souls.count(player, 34));
        assertEquals(1, PlayerConditions.quantity(player, 7010));
    }

    @Test
    void takeShouldDeleteEmptyStones() throws Exception {
        player.inventory().add(stone(36));
        player.inventory().add(stone(31, 31, 34));

        souls.take(player, 36, 1);

        assertEquals(0, souls.count(player, 36));
        assertEquals(2, souls.count(player, 31));
        assertEquals(1, PlayerConditions.quantity(player, 7010));
    }

    @Test
    void takeFromStack() throws Exception {
        player.inventory().add(stone(31, 34), 3);

        souls.take(player, 31, 2);

        assertEquals(1, souls.count(player, 31));
        assertEquals(3, souls.count(player, 34));
        assertEquals(3, PlayerConditions.quantity(player, 7010));
    }

    @Test
    void takeOnlyRequiredQuantity() throws Exception {
        player.inventory().add(stone(31, 31, 31));
        player.inventory().add(stone(31));

        souls.take(player, 31, 2);

        assertEquals(2, souls.count(player, 31));
    }

    @Test
    void captureKralamoureWithoutKralamoure() throws Exception {
        player.inventory().add(itemService.create(9718), 1, WeaponSlot.SLOT_ID);

        assertFalse(souls.captureKralamoure(player, Arrays.asList(31, 34)));
        assertTrue(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());
        assertEquals(0, PlayerConditions.quantity(player, 9720));
    }

    @Test
    void captureKralamoureWithoutStone() {
        assertFalse(souls.captureKralamoure(player, Arrays.asList(31, 423)));
        assertEquals(0, PlayerConditions.quantity(player, 9720));
    }

    @Test
    void captureKralamoureWithAnotherStone() throws Exception {
        player.inventory().add(itemService.create(9690), 1, WeaponSlot.SLOT_ID);

        assertFalse(souls.captureKralamoure(player, Arrays.asList(31, 423)));
        assertEquals(9690, player.inventory().bySlot(WeaponSlot.SLOT_ID).get().templateId());
        assertEquals(0, PlayerConditions.quantity(player, 9720));
    }

    @Test
    void captureKralamoure() throws Exception {
        player.inventory().add(itemService.create(9718), 1, WeaponSlot.SLOT_ID);

        assertTrue(souls.captureKralamoure(player, Arrays.asList(31, 423)));
        assertFalse(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());
        assertEquals(1, PlayerConditions.quantity(player, 9720));
    }

    private Item stone(int... monsters) {
        return itemService.retrieve(
            7010,
            Arrays.stream(monsters).mapToObj(monster -> new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, 1, 10, monster, "")).collect(java.util.stream.Collectors.toList())
        );
    }
}
