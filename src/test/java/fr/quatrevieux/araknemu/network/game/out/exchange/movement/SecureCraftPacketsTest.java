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

package fr.quatrevieux.araknemu.network.game.out.exchange.movement;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.job.CraftResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecureCraftPacketsTest extends GameBaseCase {
    private InventoryEntry entry;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushItemTemplates().pushItemSets();
        entry = explorationPlayer().inventory().add(container.get(ItemService.class).create(39, true), 3);
    }

    @Test
    void packets() {
        assertEquals("Ep1;G150", new PaymentExchangeKamas(1, 150).toString());
        assertEquals("Ep2;O+" + entry.id() + "|3", new PaymentExchangeObject(2, entry, 3, false).toString());
        assertEquals("Ep2;O+" + entry.id() + "|3|39|7e#2#0#0#0d0+2", new PaymentExchangeObject(2, entry, 3, true).toString());
        assertEquals("Ep1;O-" + entry.id(), new PaymentExchangeObject(1, entry, 0, true).toString());
        assertEquals("ErKO+" + entry.id() + "|1|39|7e#2#0#0#0d0+2", new CoopExchangeObject(entry, 1).toString());
        assertEquals("EcK;39;TBob;7e#2#0#0#0d0+2", CraftResult.successFor(entry, "Bob").toString());
        assertEquals("EcK;39;BAlice;7e#2#0#0#0d0+2", CraftResult.successBy(entry, "Alice").toString());
    }
}
