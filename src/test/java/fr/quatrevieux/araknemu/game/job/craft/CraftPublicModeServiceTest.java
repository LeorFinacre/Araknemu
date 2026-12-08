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

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.job.CraftPublicMode;
import fr.quatrevieux.araknemu.network.game.out.job.CrafterReference;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CraftPublicModeServiceTest extends AbstractPublicModeTestCase {
    @Test
    void skillsWithoutPublicMode() throws Exception {
        crafter(player);
        player.player().jobs().setPublicMode(false);

        assertEquals(Collections.emptyList(), service.skills(player));
    }

    @Test
    void skillsWithoutTool() throws Exception {
        jobService.learn(player.player(), fr.quatrevieux.araknemu.data.constant.Job.LUMBERJACK);
        player.player().jobs().setPublicMode(true);

        assertEquals(Collections.emptyList(), service.skills(player));
    }

    @Test
    void skillsShouldOnlyKeepTheCraftSkillsOfTheMap() throws Exception {
        crafter(player);

        // Harvest skill 6 and skill 103 (no workshop on the map) are ignored
        assertEquals(Collections.singletonList(101), service.skills(player));
    }

    @Test
    void skillsShouldRequireToBeNextToTheWorkshop() throws Exception {
        crafter(player);
        player.changeCell(400);

        assertEquals(Collections.emptyList(), service.skills(player));
    }

    @Test
    void refreshOnMove() throws Exception {
        crafter(player);

        for (Listener listener : service.listeners()) {
            if (listener.event() == fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded.class) {
                listener.on(new fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded(player.map()));
            }
        }

        player.changeCell(400);
        requestStack.assertOne(CraftPublicMode.notCrafter(player.id()));

        requestStack.clear();
        player.move(player.map().get(nextToTheSaw()), fr.arakne.utils.maps.constant.Direction.EAST);
        requestStack.assertOne(CraftPublicMode.crafter(player.id(), Collections.singletonList(101)));
    }

    @Test
    void toggle() throws Exception {
        crafter(player);
        player.player().jobs().setPublicMode(false);

        service.toggle(player, true);

        assertTrue(player.player().jobs().publicMode());
        requestStack.assertAll(
            new CrafterReference(true, 2),
            CraftPublicMode.enabled(),
            CraftPublicMode.crafter(player.id(), Collections.singletonList(101))
        );

        requestStack.clear();
        service.toggle(player, false);

        assertFalse(player.player().jobs().publicMode());
        requestStack.assertAll(
            new CrafterReference(false, 2),
            CraftPublicMode.disabled(),
            CraftPublicMode.notCrafter(player.id())
        );
    }

    @Test
    void packetsShouldIgnoreTheViewerAndPlayersWhichCannotCraft() throws Exception {
        assertTrue(service.packets(player.map(), player).isEmpty());

        crafter(other);
        crafter(player);

        assertEquals(
            Collections.singletonList(CraftPublicMode.crafter(other.id(), Collections.singletonList(101)).toString()),
            service.packets(player.map(), player).stream().map(Object::toString).collect(java.util.stream.Collectors.toList())
        );
    }

    @Test
    void refreshOnEquipmentChanged() throws Exception {
        jobService.learn(player.player(), fr.quatrevieux.araknemu.data.constant.Job.LUMBERJACK);
        player.player().jobs().setPublicMode(true);

        for (Listener listener : service.listeners()) {
            if (listener.event() == ExplorationPlayerCreated.class) {
                listener.on(new ExplorationPlayerCreated(player));
            }
        }

        player.changeCell(nextToTheSaw());
        requestStack.clear();
        player.inventory().add(container.get(ItemService.class).create(2416)).move(WeaponSlot.SLOT_ID, 1);

        requestStack.assertOne(CraftPublicMode.crafter(player.id(), Collections.singletonList(101)));
    }

    @Test
    void request() throws Exception {
        crafter(other);

        assertThrows(IllegalArgumentException.class, () -> service.request(player, other, ExchangeType.PLAYER_EXCHANGE, 101));
        assertThrows(IllegalArgumentException.class, () -> service.request(player, other, ExchangeType.MULTI_CRAFT_CUSTOMER, 103));
        assertThrows(IllegalArgumentException.class, () -> service.request(player, other, ExchangeType.MULTI_CRAFT_CRAFTER, 101), "The player is not a crafter");
        assertInstanceOf(SecureCraftRequest.class, service.request(player, other, ExchangeType.MULTI_CRAFT_CUSTOMER, 101));

        assertEquals(other.player().jobs().get(fr.quatrevieux.araknemu.data.constant.Job.LUMBERJACK), service.crafterJob(other, 101));
        assertEquals(null, service.crafterJob(other, 103));
    }
}
