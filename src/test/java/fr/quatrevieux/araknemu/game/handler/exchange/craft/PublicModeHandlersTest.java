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

package fr.quatrevieux.araknemu.game.handler.exchange.craft;

import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.game.handler.exchange.movement.SetExchangePayment;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.job.craft.CraftPublicModeService;
import fr.quatrevieux.araknemu.game.job.craft.SecureCraft;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.in.exchange.movement.PaymentMovement;
import fr.quatrevieux.araknemu.network.game.in.job.CraftPublicModeRequest;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeKamas;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.PaymentExchangeObject;
import fr.quatrevieux.araknemu.network.game.out.job.CraftPublicMode;
import fr.quatrevieux.araknemu.game.job.craft.AbstractPublicModeTestCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PublicModeHandlersTest extends AbstractPublicModeTestCase {
    @Test
    void togglePublicMode() throws Exception {
        ToggleCraftPublicMode handler = new ToggleCraftPublicMode(service);

        handler.handle(session, new CraftPublicModeRequest(true));
        assertTrue(player.player().jobs().publicMode());
        requestStack.assertOne(CraftPublicMode.enabled());

        handler.handle(session, new CraftPublicModeRequest(false));
        assertFalse(player.player().jobs().publicMode());
        assertEquals(CraftPublicModeRequest.class, handler.packet());
    }

    @Test
    void setPayment() throws Exception {
        crafter(other);
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(284), 5);
        SecureCraft.start(other, player, other.player().jobs().all().iterator().next(), new JobSkill(101, 2, 0, 1), service);

        SetExchangePayment handler = new SetExchangePayment();

        handler.handle(session, new PaymentMovement(1, true, 0, 0));
        requestStack.assertLast(new PaymentExchangeKamas(1, 0));

        handler.handle(session, new PaymentMovement(2, false, entry.id(), 2));
        requestStack.assertLast(new PaymentExchangeObject(2, entry, 2, false));
        assertEquals(PaymentMovement.class, handler.packet());

        player.interactions().remove();
        assertThrows(Exception.class, () -> handler.handle(session, new PaymentMovement(1, true, 0, 10)));
    }
}
