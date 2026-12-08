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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.PetLoseLife;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.game.player.pet.PetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PetLoseLifeTest extends FightBaseCase {
    private PlayerFighter fighter;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushPets();

        Fight fight = createPvmFight();
        fight.nextState();

        fighter = player.fighter();
        requestStack.clear();
    }

    @Test
    void applyShouldRemoveOneLifePointToThePet() {
        InventoryEntry entry = player.inventory().add(container.get(ItemService.class).create(7414), 1, PetSlot.SLOT_ID);

        new PetLoseLife(() -> container.get(PetService.class)).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        assertEquals(9, ((Pet) entry.item()).life());
    }

    @Test
    void applyWithoutPet() {
        new PetLoseLife(() -> container.get(PetService.class)).apply(new DropReward(RewardType.LOOSER, fighter, Collections.emptyList()), fighter);

        requestStack.assertEmpty();
    }
}
