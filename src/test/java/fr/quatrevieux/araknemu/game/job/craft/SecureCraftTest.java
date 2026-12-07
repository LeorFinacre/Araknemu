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

import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.player.TargetExchangeRequestDialog;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeAccepted;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeRequested;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeKamas;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.distant.DistantExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.local.LocalExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The current player is the crafter, and the other player the customer
 */
class SecureCraftTest extends AbstractPublicModeTestCase {
    private GameJob job;
    private SecureCraftParty crafterParty;
    private SecureCraftParty customerParty;
    private InventoryEntry nail;
    private InventoryEntry plank;
    private InventoryEntry other4;
    private InventoryEntry payItem;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        job = crafter(player);

        ItemService itemService = container.get(ItemService.class);
        nail = player.inventory().add(itemService.create(90002), 3);
        plank = other.inventory().add(itemService.create(90001), 5);
        other4 = other.inventory().add(itemService.create(90004), 1);
        payItem = other.inventory().add(itemService.create(284), 10);
        other.inventory().addKamas(1000);

        SecureCraft.start(player, other, job, new JobSkill(101, 2, 0, 1), service);
        crafterParty = SecureCraftParty.current(player);
        customerParty = SecureCraftParty.current(other);
    }

    @Test
    void start() {
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.MULTI_CRAFT_CRAFTER, "2;101"));
        assertEquals(ExchangeType.MULTI_CRAFT_CRAFTER, crafterParty.type());
        assertEquals(ExchangeType.MULTI_CRAFT_CUSTOMER, customerParty.type());
        assertSame(player, crafterParty.actor());
        assertSame(other, crafterParty.target());
        assertSame(player, customerParty.target());
        assertEquals("ECK13|2;101", customerParty.created().toString());
        assertThrows(IllegalArgumentException.class, () -> SecureCraftParty.current(makeExplorationPlayer(makeSimpleGamePlayer(10))));
    }

    @Test
    void ingredients() {
        requestStack.clear();

        crafterParty.item(nail.id(), 1);
        requestStack.assertLast(new LocalExchangeObject(nail, 1));

        customerParty.item(plank.id(), 2);
        requestStack.assertLast(new DistantExchangeObject(plank, 2));

        // Only 2 slots at the level 1
        customerParty.item(other4.id(), 1);
        requestStack.assertLast(new DistantExchangeObject(plank, 2));

        customerParty.item(plank.id(), -2);
        requestStack.assertLast(new DistantExchangeObject(plank, 0));

        // More than the inventory quantity
        crafterParty.item(nail.id(), 10);
        requestStack.assertLast(new LocalExchangeObject(nail, 3));
    }

    @Test
    void payment() {
        requestStack.clear();

        customerParty.paymentKamas(1, 100);
        requestStack.assertLast(new PaymentExchangeKamas(1, 100));

        customerParty.paymentKamas(2, 5000);
        requestStack.assertLast(new PaymentExchangeKamas(2, 900));

        customerParty.paymentItem(2, payItem.id(), 4);
        requestStack.assertLast(new PaymentExchangeObject(2, payItem, 4, true));
        assertEquals("Ep2;O+" + payItem.id() + "|4|284|", new PaymentExchangeObject(2, payItem, 4, true).toString());

        // An item used on a payment cannot be used twice
        customerParty.paymentItem(1, payItem.id(), 10);
        requestStack.assertLast(new PaymentExchangeObject(1, payItem, 6, true));

        // The crafter does not pay
        requestStack.clear();
        crafterParty.paymentKamas(1, 50);
        crafterParty.paymentItem(1, nail.id(), 1);
        requestStack.assertEmpty();
    }

    @Test
    void readyAndSuccess() {
        roll(true, job.craftSuccessChance(2));

        crafterParty.item(nail.id(), 1);
        customerParty.item(plank.id(), 2);
        customerParty.paymentKamas(1, 100);
        customerParty.paymentKamas(2, 200);
        customerParty.paymentItem(2, payItem.id(), 4);

        requestStack.clear();
        crafterParty.toggleAccept();
        requestStack.assertLast(new ExchangeAccepted(true, player));

        customerParty.toggleAccept();

        // Ingredients consumed, both payments given to the crafter
        assertEquals(2, nail.quantity());
        assertEquals(3, plank.quantity());
        assertEquals(700, other.inventory().kamas());
        assertEquals(6, payItem.quantity());
        assertTrue(player.inventory().kamas() >= 300);
        assertEquals(4, count(player, 284));
        assertEquals(1, count(other, 90003));
        assertTrue(job.experience() > 0);
        requestStack.assertContains(CraftResult.class);

        // The table is cleared
        requestStack.clear();
        crafterParty.toggleAccept();
        requestStack.assertEmpty();
    }

    @Test
    void failedCraftShouldOnlyGiveTheFirstPayment() {
        roll(false, job.craftSuccessChance(2));
        long kamas = player.inventory().kamas();

        crafterParty.item(nail.id(), 1);
        customerParty.item(plank.id(), 2);
        customerParty.paymentKamas(1, 100);
        customerParty.paymentKamas(2, 200);

        crafterParty.toggleAccept();
        customerParty.toggleAccept();

        requestStack.assertOne(CraftResult.failed());
        assertEquals(2, nail.quantity());
        assertEquals(3, plank.quantity());
        assertEquals(900, other.inventory().kamas());
        assertEquals(kamas + 100, player.inventory().kamas());
        assertEquals(0, count(other, 90003));
    }

    @Test
    void invalidRecipeShouldConsumeNothing() {
        long kamas = player.inventory().kamas();

        customerParty.item(plank.id(), 1);
        customerParty.paymentKamas(1, 100);

        crafterParty.toggleAccept();
        customerParty.toggleAccept();

        requestStack.assertOne(CraftResult.invalidRecipe());
        assertEquals(5, plank.quantity());
        assertEquals(1000, other.inventory().kamas());
        assertEquals(kamas, player.inventory().kamas());
    }

    @Test
    void changeShouldResetTheReadyStates() {
        crafterParty.item(nail.id(), 1);
        crafterParty.toggleAccept();
        requestStack.clear();

        customerParty.item(plank.id(), 2);

        requestStack.assertOne(new ExchangeAccepted(false, player));
    }

    @Test
    void leave() {
        requestStack.clear();
        customerParty.leave();

        assertFalse(player.interactions().busy());
        assertFalse(other.interactions().busy());
        requestStack.assertOne(ExchangeLeaved.cancelled());

        // Nothing happens on a second call
        requestStack.clear();
        crafterParty.leave();
        requestStack.assertEmpty();
    }

    @Test
    void requestAccepted() throws Exception {
        player.interactions().remove();
        other.interactions().remove();
        requestStack.clear();

        other.interactions().start(service.request(other, player, ExchangeType.MULTI_CRAFT_CUSTOMER, 101));

        // The crafter is asked by a customer
        requestStack.assertLast(new ExchangeRequested(other, player, ExchangeType.MULTI_CRAFT_CRAFTER));

        player.interactions().get(TargetExchangeRequestDialog.class).accept();

        assertTrue(player.interactions().get(ExchangeDialog.class).party() instanceof SecureCraftParty);
        assertTrue(other.interactions().get(ExchangeDialog.class).party() instanceof SecureCraftParty);
        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.MULTI_CRAFT_CRAFTER, "2;101"));
    }

    @Test
    void invitationOfTheCrafter() throws Exception {
        player.interactions().remove();
        other.interactions().remove();
        requestStack.clear();

        player.interactions().start(service.request(player, other, ExchangeType.MULTI_CRAFT_CRAFTER, 101));

        // The crafter waits for the customer
        requestStack.assertLast(new ExchangeRequested(player, other, ExchangeType.MULTI_CRAFT_CRAFTER));
    }

    @Test
    void requestCrafterNoLongerAvailable() throws Exception {
        player.interactions().remove();
        other.interactions().remove();

        other.interactions().start(service.request(other, player, ExchangeType.MULTI_CRAFT_CUSTOMER, 101));
        player.player().jobs().setPublicMode(false);
        requestStack.clear();

        player.interactions().get(TargetExchangeRequestDialog.class).accept();

        assertFalse(player.interactions().busy());
        requestStack.assertLast(ExchangeLeaved.cancelled());
    }

    private int count(fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer owner, int templateId) {
        int quantity = 0;

        for (InventoryEntry entry : owner.inventory()) {
            if (entry.templateId() == templateId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }
}
