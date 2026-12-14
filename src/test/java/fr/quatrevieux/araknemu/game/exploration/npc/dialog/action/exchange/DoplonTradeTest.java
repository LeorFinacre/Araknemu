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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.exchange;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Question;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.exploration.npc.NpcService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogLeaved;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellUpgradeError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoplonTradeTest extends GameBaseCase {
    private ExplorationPlayer player;
    private DoplonTrade.Factory factory;
    private NpcDialog dialog;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushNpcs();

        for (int doploon : DoplonTrade.DOPLOONS) {
            dataSet.pushItemTemplate(new ItemTemplate(doploon, 24, "Doplon", 1, new ArrayList<>(), 0, "", 0, "", 0));
        }

        dataSet.pushItemTemplate(new ItemTemplate(796, 75, "Grand Parchemin de Force", 1, new ArrayList<>(), 0, "", 0, "", 0));
        dataSet.pushItemTemplate(new ItemTemplate(731, 75, "Parchemin de Sort Special Brokle", 1, new ArrayList<>(), 0, "", 0, "", 0));
        dataSet.pushQuestion(new Question(7519, new int[0], new String[0], ""));

        player = explorationPlayer();
        dialog = new NpcDialog(player, container.get(NpcService.class).get(472));
        player.interactions().start(dialog);
        factory = new DoplonTrade.Factory(container.get(ItemService.class), container.get(DialogService.class), container.get(GameConfiguration.class).player());
        requestStack.clear();
    }

    @Test
    void factory() {
        assertEquals("DOPLON_TRADE", factory.type());
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "DOPLON_TRADE", "foo")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:foo:1")));
    }

    @Test
    void templeShouldBeKeptByTheDialog() {
        Action action = factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10305"));

        assertTrue(action.check(player));
        action.apply(player);

        assertEquals(10305, dialog.value("doploon.temple"));
    }

    @Test
    void buyWithTempleDoploons() {
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10305")).apply(player);
        give(10305, 30);
        requestStack.clear();

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:temple:24:7519")).apply(player);

        assertEquals(6, quantity(10305));
        assertEquals(1, quantity(796));
        assertFalse(player.interactions().interacting());
        requestStack.assertOne(ItemInformation.lost(24, 10305));
        requestStack.assertOne(ItemInformation.obtained(1, 796));
        requestStack.assertLast(new DialogLeaved());
    }

    @Test
    void buyWithDoploonsOfEachTemple() {
        DoplonTrade.DOPLOONS.forEach(doploon -> give(doploon, 3));

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:2:each:2")).apply(player);

        DoplonTrade.DOPLOONS.forEach(doploon -> assertEquals(1, quantity(doploon)));
        assertEquals(2, quantity(796));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void notEnoughDoploonsShouldDisplayTheQuestion() {
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10305")).apply(player);
        give(10305, 10);
        requestStack.clear();

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:temple:24:7519")).apply(player);

        assertEquals(10, quantity(10305));
        assertEquals(0, quantity(796));
        assertTrue(player.interactions().interacting());
        dialog.forQuestion(7519);
    }

    @Test
    void notEnoughDoploonsOfEachTemple() {
        DoplonTrade.DOPLOONS.stream().skip(1).forEach(doploon -> give(doploon, 5));

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:each:1")).apply(player);

        assertEquals(0, quantity(796));
        assertEquals(5, quantity(10303));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void buyWithAnyDoploon() {
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10305")).apply(player);
        give(10310, 2);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:any:1:7519")).apply(player);

        assertEquals(1, quantity(10310));
        assertEquals(1, quantity(796));

        give(10305, 1);
        dialog = new NpcDialog(player, container.get(NpcService.class).get(472));
        player.interactions().start(dialog);
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10305")).apply(player);
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:any:1:7519")).apply(player);

        assertEquals(0, quantity(10305));
        assertEquals(1, quantity(10310));
        assertEquals(2, quantity(796));
    }

    @Test
    void buyWithAnyDoploonNotEnough() {
        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:any:1:7519")).apply(player);

        assertEquals(0, quantity(796));
        assertTrue(player.interactions().interacting());
        dialog.forQuestion(7519);
    }

    @Test
    void uniqueItem() {
        Action action = factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:any:1:7519:unique"));

        assertTrue(action.check(player));
        give(796, 1);
        assertFalse(action.check(player));
        assertTrue(factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:any:1:7519")).check(player));
    }

    @Test
    void unknownTempleShouldCloseTheDialog() {
        give(10305, 30);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:796:1:temple:24:7519")).apply(player);

        assertEquals(30, quantity(10305));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void itemByBreed() {
        int breed = player.player().race().race().ordinal();
        String items = IntStream.rangeClosed(1, 12).mapToObj(i -> i == breed ? "731" : "0").collect(Collectors.joining(","));
        String others = IntStream.rangeClosed(1, 12).mapToObj(i -> i == breed ? "0" : "731").collect(Collectors.joining(","));

        assertFalse(factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:" + others + ":1:temple:7:7519")).check(player));

        Action action = factory.create(new ResponseAction(1, "DOPLON_TRADE", "buy:" + items + ":1:temple:7:7519"));
        assertTrue(action.check(player));

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "temple:10307")).apply(player);
        give(10307, 7);
        action.apply(player);

        assertEquals(0, quantity(10307));
        assertEquals(1, quantity(731));
    }

    @Test
    void factoryServices() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "DOPLON_TRADE", "reset:foo:1")));
        assertThrows(IllegalArgumentException.class, () -> factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:class")));
        assertTrue(factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:each:1")).check(player));
    }

    @Test
    void resetCharacteristicsWithClassDoploon() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setBoostPoints(0);
        this.<Player>readField(gamePlayer(), "entity").stats().set(Characteristic.STRENGTH, 101);
        this.<Player>readField(gamePlayer(), "entity").stats().set(Characteristic.VITALITY, 50);
        give(classDoploon(), 2);
        requestStack.clear();

        Action action = factory.create(new ResponseAction(1, "DOPLON_TRADE", "reset:class:1:7519"));
        assertTrue(action.check(player));

        action.apply(player);

        assertEquals(1, quantity(classDoploon()));
        assertEquals(0, this.<Player>readField(gamePlayer(), "entity").stats().get(Characteristic.STRENGTH));
        assertEquals(0, this.<Player>readField(gamePlayer(), "entity").stats().get(Characteristic.VITALITY));
        assertEquals((gamePlayer().properties().experience().level() - 1) * 5, gamePlayer().properties().characteristics().boostPoints());
        assertTrue(gamePlayer().properties().characteristics().doploonResetUsed());
        assertFalse(player.interactions().interacting());
        requestStack.assertOne(ItemInformation.lost(1, classDoploon()));
        requestStack.assertLast(new DialogLeaved());

        // Once per character
        assertFalse(action.check(player));
    }

    @Test
    void resetCharacteristicsWithoutDoploonShouldDisplayTheQuestion() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").stats().set(Characteristic.STRENGTH, 101);
        give(DoplonTrade.DOPLOONS.stream().filter(doploon -> doploon != classDoploon()).findFirst().get(), 1);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "reset:class:1:7519")).apply(player);

        assertEquals(101, this.<Player>readField(gamePlayer(), "entity").stats().get(Characteristic.STRENGTH));
        assertFalse(gamePlayer().properties().characteristics().doploonResetUsed());
        assertTrue(player.interactions().interacting());
        dialog.forQuestion(7519);
    }

    @Test
    void forgetSpellWithClassDoploons() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);
        SpellBookEntry entry = gamePlayer().properties().spells().entry(3);
        entry.upgrade();
        entry.upgrade();
        give(classDoploon(), 8);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:class:7:7519")).apply(player);

        // Not paid before the spell is forgotten
        assertEquals(8, quantity(classDoploon()));
        assertTrue(player.interactions().is(SpellForgetInteraction.class));

        player.interactions().get(SpellForgetInteraction.class).forget(3);

        assertEquals(1, quantity(classDoploon()));
        assertEquals(1, entry.spell().level());
        assertEquals(10, gamePlayer().properties().spells().upgradePoints());
        requestStack.assertOne(ItemInformation.lost(7, classDoploon()));
    }

    @Test
    void forgetSpellWithDoploonOfEachTemple() throws Exception {
        this.<Player>readField(gamePlayer(), "entity").setSpellPoints(10);
        SpellBookEntry entry = gamePlayer().properties().spells().entry(3);
        entry.upgrade();
        DoplonTrade.DOPLOONS.forEach(doploon -> give(doploon, 1));

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:each:1:7519")).apply(player);
        player.interactions().get(SpellForgetInteraction.class).forget(3);

        assertEquals(1, entry.spell().level());
        DoplonTrade.DOPLOONS.forEach(doploon -> assertEquals(0, quantity(doploon)));
    }

    @Test
    void forgetSpellCancelledShouldNotPay() {
        give(classDoploon(), 7);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:class:7:7519")).apply(player);
        player.interactions().get(SpellForgetInteraction.class).cancel();

        assertEquals(7, quantity(classDoploon()));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void forgetSpellNotForgettableShouldNotPay() {
        give(classDoploon(), 7);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:class:7:7519")).apply(player);
        player.interactions().get(SpellForgetInteraction.class).forget(3);

        assertEquals(7, quantity(classDoploon()));
        requestStack.assertLast(new SpellUpgradeError());
    }

    @Test
    void forgetSpellWithoutDoploonsShouldDisplayTheQuestion() {
        give(classDoploon(), 6);

        factory.create(new ResponseAction(1, "DOPLON_TRADE", "forget:class:7:7519")).apply(player);

        assertEquals(6, quantity(classDoploon()));
        assertTrue(player.interactions().is(NpcDialog.class));
        dialog.forQuestion(7519);
    }

    private int classDoploon() {
        return DoplonTrade.CLASS_DOPLOONS.get(player.player().race().race().ordinal() - 1);
    }

    private void give(int item, int quantity) {
        player.inventory().add(container.get(ItemService.class).create(item), quantity);
    }

    private int quantity(int item) {
        return player.inventory().stream()
            .filter(entry -> entry.item().template().id() == item)
            .mapToInt(InventoryEntry::quantity)
            .sum()
        ;
    }
}
