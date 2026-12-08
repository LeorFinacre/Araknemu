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

package fr.quatrevieux.araknemu.game.listener.player.pet;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.game.player.pet.PetService;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckPetMealsTest extends GameBaseCase {
    private CheckPetMeals listener;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushPets();
        player = gamePlayer(true);
        listener = new CheckPetMeals(player, container.get(PetService.class));
    }

    @Test
    void event() {
        assertEquals(GameJoined.class, listener.event());
    }

    @Test
    void onGameJoinedWithEquippedPet() {
        player.inventory().add(container.get(ItemService.class).create(1728), 1, PetSlot.SLOT_ID);
        requestStack.clear();

        listener.on(new GameJoined());

        requestStack.assertLast(new Information(PetService.PET_HAPPY_INFO));
    }
}
