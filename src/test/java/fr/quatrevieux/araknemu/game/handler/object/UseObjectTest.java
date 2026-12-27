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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.handler.object;

import fr.quatrevieux.araknemu.core.network.exception.CloseImmediately;
import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.Restrictions;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectUseRequest;
import fr.quatrevieux.araknemu.network.game.out.account.Stats;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.object.DestroyItem;
import fr.quatrevieux.araknemu.network.game.out.object.InventoryWeight;
import fr.quatrevieux.araknemu.network.game.out.object.ItemQuantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UseObjectTest extends GameBaseCase {
    private UseObject handler;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new UseObject(container.get(fr.quatrevieux.araknemu.game.job.protector.ResourceProtectorService.class), container.get(fr.quatrevieux.araknemu.game.exploration.house.HouseService.class), container.get(fr.quatrevieux.araknemu.game.mountpark.ParkItemService.class), container.get(fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService.class), container.get(fr.quatrevieux.araknemu.game.condition.ConditionParser.class), container.get(fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService.class), container.get(fr.quatrevieux.araknemu.game.conquest.ConquestService.class), container.get(fr.quatrevieux.araknemu.game.conquest.PrismTravelService.class), container.get(fr.quatrevieux.araknemu.game.conquest.prison.PrisonService.class), container.get(fr.quatrevieux.araknemu.game.item.gift.GiftService.class));

        dataSet.pushUsableItems();
        gamePlayer(true);

        explorationPlayer();
        requestStack.clear();
    }

    @Test
    void handleForSelfSuccessWithBoostStatsObject() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(800));
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        requestStack.assertAll(
            new Stats(gamePlayer().properties()),
            new InventoryWeight(gamePlayer()),
            Information.characteristicBoosted(Characteristic.AGILITY, 1),
            new DestroyItem(entry),
            new InventoryWeight(gamePlayer())
        );

        assertThrows(ItemNotFoundException.class, () -> explorationPlayer().inventory().get(entry.id()));
        assertEquals(0, entry.quantity());
        assertEquals(1, explorationPlayer().properties().characteristics().base().get(Characteristic.AGILITY));
    }

    @Test
    void itemConditionNotSatisfied() throws Exception {
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(
            9999, 76, "Feat scroll", 1,
            java.util.Collections.singletonList(new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.ADD_CHARACT_AGILITY, 1, 0, 0, "")),
            1, "Pg=23", 0, "", 100
        ));
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(9999));

        assertErrorPacket(Error.conditionsNotSatisfied(), () -> handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false)));
        assertEquals(1, entry.quantity());

        gamePlayer().properties().alignment().change(fr.quatrevieux.araknemu.data.constant.Alignment.BONTARIAN);
        gamePlayer().properties().alignment().joinOrder(3);
        gamePlayer().properties().alignment().setLevel(20);

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));
        assertEquals(0, entry.quantity());
    }

    @Test
    void handleResourceBag() throws Exception {
        dataSet.pushResourceProtector(36, 800, 468, 50);
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(468));
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(0, entry.quantity());
        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.info.QuantityGained(explorationPlayer().id(), 50));
        assertEquals(50, explorationPlayer().inventory().stream().filter(item -> item.templateId() == 800).mapToInt(InventoryEntry::quantity).sum());
    }

    @Test
    void openRuneFragment() throws Exception {
        dataSet.pushRunes();
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).retrieve(
            fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService.FRAGMENT,
            java.util.Arrays.asList(
                new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.RUNE_FRAGMENT, 1551, 2, 0, ""),
                new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.RUNE_FRAGMENT, 1519, 5, 0, "")
            )
        ));

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(0, entry.quantity());
        assertEquals(2, explorationPlayer().inventory().stream().filter(item -> item.templateId() == 1551).mapToInt(InventoryEntry::quantity).sum());
        assertEquals(5, explorationPlayer().inventory().stream().filter(item -> item.templateId() == 1519).mapToInt(InventoryEntry::quantity).sum());
    }

    @Test
    void openGift() throws Exception {
        dataSet.pushItemTemplates();
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(8335, 12, "Tout petit cadeau de Nowel", 1, java.util.Arrays.asList(new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.GIFT_CONTENT, 0, 0, 0, "")), 1, "", 0, "", 1));
        dataSet.pushItemGift(8335, 39, 1);

        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(8335));
        requestStack.clear();

        // The effect "Qu'y a-t-il la dedans ?" is kept, to be displayed by the client
        assertEquals(1, entry.item().effects().size());
        assertEquals(fr.quatrevieux.araknemu.data.constant.Effect.GIFT_CONTENT, entry.item().effects().get(0).effect());

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(0, entry.quantity());
        assertEquals(1, explorationPlayer().inventory().stream().filter(item -> item.templateId() == 39).mapToInt(InventoryEntry::quantity).sum());
        requestStack.assertOne(fr.quatrevieux.araknemu.network.game.out.info.Information.itemObtained(1, 39));
    }

    @Test
    void openEmptyRuneFragment() throws Exception {
        dataSet.pushRunes();
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(fr.quatrevieux.araknemu.game.job.smithmagic.BreakingService.FRAGMENT));

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(0, entry.quantity());
    }

    @Test
    void conquestPrismCannotBePlacedShouldNotBeConsumed() throws Exception {
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(8990, 12, "Prisme de conquête", 1, new java.util.ArrayList<>(), 10, "", 0, "", 1));
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(8990));
        requestStack.clear();

        // The player is not aligned
        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(1, entry.quantity());
        requestStack.assertAll(fr.quatrevieux.araknemu.network.game.out.info.Error.cantPlacePrismInSubArea(), new fr.quatrevieux.araknemu.network.game.out.basic.Noop());
    }

    @Test
    void prismaticRecallPotionWithoutPrismShouldNotBeConsumed() throws Exception {
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(9039, 12, "Potion de rappel prismatique", 1, new java.util.ArrayList<>(), 1, "", 0, "", 10));
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(9039));
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(1, entry.quantity());
        requestStack.assertAll(fr.quatrevieux.araknemu.network.game.out.info.Error.prismCantAccess(), new fr.quatrevieux.araknemu.network.game.out.basic.Noop());
    }

    @Test
    void prisonerCannotUseTeleportItems() throws Exception {
        dataSet.use(fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner.class);
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(9039, 12, "Potion de rappel prismatique", 1, new java.util.ArrayList<>(), 1, "", 0, "", 10));
        dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(548, 12, "Potion de Rappel", 1, java.util.Collections.singletonList(new fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry(fr.quatrevieux.araknemu.data.constant.Effect.RETURN_TO_SAVE_POINT, 0, 0, 1, "0d0+0")), 1, "", 0, "", 10));
        InventoryEntry recall = explorationPlayer().inventory().add(container.get(ItemService.class).create(9039));
        InventoryEntry savePoint = explorationPlayer().inventory().add(container.get(ItemService.class).create(548));
        container.get(fr.quatrevieux.araknemu.game.conquest.prison.PrisonService.class).imprison(gamePlayer(), fr.quatrevieux.araknemu.data.constant.Alignment.BRAKMARIAN);

        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ObjectUseRequest(recall.id(), 0, 0, false)));
        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ObjectUseRequest(savePoint.id(), 0, 0, false)));
        assertEquals(1, recall.quantity());
        assertEquals(1, savePoint.quantity());
    }

    @Test
    void guildPotionsShouldOpenTheGuildPanelWithoutBeingConsumed() throws Exception {
        for (int id : new int[] {8883, 9035}) {
            dataSet.pushItemTemplate(new fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate(id, 12, "Guild potion", 1, new java.util.ArrayList<>(), 1, "", 0, "", 100));
            InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(id));
            requestStack.clear();

            handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

            requestStack.assertAll(id == 8883 ? "gUT" : "gUF");
            assertEquals(1, entry.quantity());
        }
    }

    @Test
    void handleBuffItemShouldPlaceItOnItsSlot() throws Exception {
        dataSet.pushBuffItems();
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(9630), 2);
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(1, entry.quantity());
        assertEquals(9630, explorationPlayer().inventory().bySlot(21).get().templateId());
        assertEquals(50, explorationPlayer().properties().characteristics().boost().get(Characteristic.AGILITY));
    }

    @Test
    void handleBuffItemAlreadyPlacedShouldDoNothing() throws Exception {
        dataSet.pushBuffItems();
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(9630));
        explorationPlayer().inventory().placeBuff(entry);
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        requestStack.assertAll(new Noop());
        assertEquals(21, entry.position());
    }

    @Test
    void handleDoNothing() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(468));
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false));

        requestStack.assertAll(new Noop());
    }

    @Test
    void handleForTargetNotOnMapShouldDoNothing() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(468));

        GamePlayer other = makeOtherPlayer();
        ExplorationPlayer otherPlayer = new ExplorationPlayer(other);
        otherPlayer.changeMap(explorationPlayer().map(), 123);
        other.properties().life().set(10);
        explorationPlayer().leave();
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), otherPlayer.id(), -1, true));

        requestStack.assertAll(new Noop());
        assertEquals(10, other.properties().life().current());
        assertEquals(1, entry.quantity());
    }

    @Test
    void handleForTargetPlayer() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(468));

        GamePlayer other = makeOtherPlayer();
        ExplorationPlayer otherPlayer = new ExplorationPlayer(other);
        otherPlayer.changeMap(explorationPlayer().map(), 123);
        other.properties().life().set(10);
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), otherPlayer.id(), -1, true));

        requestStack.assertAll(
            new DestroyItem(entry),
            new InventoryWeight(gamePlayer())
        );
        assertEquals(20, other.properties().life().current());
        assertEquals(0, entry.quantity());
    }

    @Test
    void handleForTargetCell() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(2240), 100);
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 150, true));

        requestStack.assertAll(
            new GameActionResponse("1", ActionType.FIREWORK, explorationPlayer().id(), "150,2900,11,8,1"),
            new ItemQuantity(entry),
            new InventoryWeight(gamePlayer())
        );
        assertEquals(99, entry.quantity());
    }

    @Test
    void handleForTargetInvalidCellShouldDoNothing() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(2240), 100);
        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), 0, 1000, true));

        requestStack.assertAll(new Noop());
        assertEquals(100, entry.quantity());
    }

    @Test
    void handleForTargetNpc() throws Exception {
        dataSet.pushNpcs();

        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(468));

        GameNpc npc = container.get(NpcService.class).get(457);
        npc.join(explorationPlayer().map());

        requestStack.clear();

        handler.handle(session, new ObjectUseRequest(entry.id(), npc.id(), 0, true));

        requestStack.assertAll(new Noop());
    }

    @Test
    void handleCantUseObject() throws Exception {
        gamePlayer().restrictions().set(Restrictions.Restriction.DENY_USE_OBJECT);
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(800));
        requestStack.clear();

        assertErrorPacket(Error.cantDoOnCurrentState(), () -> handler.handle(session, new ObjectUseRequest(entry.id(), 0, 0, false)));
    }

    @Test
    void functionalSuccess() throws Exception {
        InventoryEntry entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(800));
        requestStack.clear();

        handlePacket(new ObjectUseRequest(entry.id(), 0, 0, false));

        assertEquals(1, explorationPlayer().properties().characteristics().base().get(Characteristic.AGILITY));
    }

    @Test
    void functionalErrorNotExploring() throws Exception {
        gamePlayer().stop(gamePlayer().exploration());

        InventoryEntry entry = gamePlayer().inventory().add(container.get(ItemService.class).create(800));
        requestStack.clear();

        assertThrows(ErrorPacket.class, () -> handlePacket(new ObjectUseRequest(entry.id(), 0, 0, false)));
        assertEquals(1, entry.quantity());
    }
}
