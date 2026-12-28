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

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerItem;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.turn.order.AlternateTeamFighterOrder;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.inventory.exception.InventoryException;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.DofusSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.MantleSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.RingSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.ShieldSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.game.player.pet.PetService;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectMoveRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.object.AddItemError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 *
 */
class MoveObjectTest extends FightBaseCase {
    private MoveObject handler;

    private ItemService itemService;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        handler = new MoveObject(container.get(PetService.class), container.get(fr.quatrevieux.araknemu.game.item.living.LivingItemService.class));
        itemService = container.get(ItemService.class);

        gamePlayer();

        dataSet
            .pushItemTemplates()
            .pushWeaponTemplates()
            .pushItemSets()
        ;
        dataSet.use(PlayerItem.class);

        gamePlayer().inventory().add(
            itemService.create(39),
            1,
            0
        );

        gamePlayer().inventory().add(
            itemService.create(40),
            1, 1
        );

        gamePlayer().inventory().add(
            itemService.create(2425, true),
            10, -1
        );

        requestStack.clear();
    }

    @Test
    void livingItemIsAssociatedToTheEquippedItem() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(9234, 113, "Chapeau Obvijevan", 1, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, 1, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, 16, "")
        ), 1, "", 0, "", 1));

        InventoryEntry hat = gamePlayer().inventory().add(itemService.create(2411), 1, 6);
        InventoryEntry obvi = gamePlayer().inventory().add(itemService.create(9234));

        handler.handle(session, new ObjectMoveRequest(obvi.id(), 6, 1));

        assertEquals(6, hat.position());
        assertEquals(9234, fr.quatrevieux.araknemu.game.item.living.LivingItemService.living(hat).get().template());
        assertThrows(fr.quatrevieux.araknemu.game.item.inventory.exception.ItemNotFoundException.class, () -> gamePlayer().inventory().get(obvi.id()));
    }

    @Test
    void livingItemCannotBeEquippedDirectly() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(9234, 113, "Chapeau Obvijevan", 1, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_SKIN, 0, 0, 1, ""),
            new ItemTemplateEffectEntry(Effect.LIVING_ITEM_TYPE, 0, 0, 16, "")
        ), 1, "", 0, "", 1));

        InventoryEntry obvi = gamePlayer().inventory().add(itemService.create(9234));
        requestStack.clear();

        handler.handle(session, new ObjectMoveRequest(obvi.id(), 6, 1));

        assertEquals(-1, obvi.position());
        requestStack.assertLast(Error.livingItemNeedsHost());
    }

    @Test
    void handleSuccess() throws Exception {
        handler.handle(session, new ObjectMoveRequest(1, -1, 1));

        assertEquals(-1, gamePlayer().inventory().get(1).position());
        assertEquals(1, gamePlayer().inventory().get(1).quantity());
    }

    @Test
    void equipShieldWithOneHandedWeapon() throws Exception {
        InventoryEntry shield = gamePlayer().inventory().add(createShield());
        requestStack.clear();

        handler.handle(session, new ObjectMoveRequest(shield.id(), ShieldSlot.SLOT_ID, 1));

        assertEquals(ShieldSlot.SLOT_ID, shield.position());
        assertEquals(WeaponSlot.SLOT_ID, gamePlayer().inventory().get(2).position());
        requestStack.assertNotContainsPrefix("Im078");
        assertEquals(10, gamePlayer().properties().characteristics().stuff().get(Characteristic.VITALITY));
    }

    @Test
    void equipShieldWithTwoHandedWeaponShouldUnequipTheWeapon() throws Exception {
        InventoryEntry weapon = gamePlayer().inventory().add(itemService.create(89));
        handler.handle(session, new ObjectMoveRequest(weapon.id(), WeaponSlot.SLOT_ID, 1));
        assertEquals(WeaponSlot.SLOT_ID, weapon.position());

        InventoryEntry shield = gamePlayer().inventory().add(createShield());
        requestStack.clear();

        handler.handle(session, new ObjectMoveRequest(shield.id(), ShieldSlot.SLOT_ID, 1));

        assertEquals(ShieldSlot.SLOT_ID, shield.position());
        assertEquals(-1, weapon.position());
        requestStack.assertOne(Information.twoHandedWeaponUnequippedForShield());
    }

    @Test
    void equipTwoHandedWeaponWithShieldShouldUnequipTheShield() throws Exception {
        InventoryEntry shield = gamePlayer().inventory().add(createShield(), 1, ShieldSlot.SLOT_ID);
        InventoryEntry weapon = gamePlayer().inventory().add(itemService.create(89));
        requestStack.clear();

        handler.handle(session, new ObjectMoveRequest(weapon.id(), WeaponSlot.SLOT_ID, 1));

        assertEquals(WeaponSlot.SLOT_ID, weapon.position());
        assertEquals(-1, shield.position());
        assertEquals(-1, gamePlayer().inventory().get(2).position());
        requestStack.assertOne(Information.shieldUnequippedForTwoHandedWeapon());
    }

    @Test
    void equipOneHandedWeaponWithShieldShouldKeepTheShield() throws Exception {
        InventoryEntry shield = gamePlayer().inventory().add(createShield(), 1, ShieldSlot.SLOT_ID);
        InventoryEntry weapon = gamePlayer().inventory().get(2);
        handler.handle(session, new ObjectMoveRequest(weapon.id(), -1, 1));
        requestStack.clear();

        handler.handle(session, new ObjectMoveRequest(weapon.id(), WeaponSlot.SLOT_ID, 1));

        assertEquals(WeaponSlot.SLOT_ID, weapon.position());
        assertEquals(ShieldSlot.SLOT_ID, shield.position());
        requestStack.assertNotContainsPrefix("Im079");
    }

    private Item createShield() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(9100, 82, "Bouclier test", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.ADD_VITALITY, 10, 0, 0, "0d0+10")), 10, "", 0, "", 100));

        return itemService.create(9100);
    }

    @Test
    void handleErrorTooLowLevel() throws Exception {
        dataSet.pushHighLevelItems();

        InventoryEntry entry = gamePlayer().inventory().add(itemService.create(112414));

        handler.handle(session, new ObjectMoveRequest(entry.id(), MantleSlot.SLOT_ID, 1));

        requestStack.assertLast(
            new AddItemError(AddItemError.Error.TOO_LOW_LEVEL)
        );
    }

    @Test
    void handleAlreadyOnRequestedPositionShouldDoesNothing() throws Exception {
        handler.handle(session, new ObjectMoveRequest(1, 0, 1));

        requestStack.assertEmpty();

        assertEquals(0, gamePlayer().inventory().get(1).position());
        assertEquals(1, gamePlayer().inventory().get(1).quantity());
    }

    @Test
    void handleErrorDofusAlreadyEquipped() throws Exception {
        gamePlayer().inventory().add(itemService.create(694), 1, DofusSlot.SLOT_IDS[0]);
        InventoryEntry entry = gamePlayer().inventory().add(itemService.create(694), 1);

        handler.handle(session, new ObjectMoveRequest(entry.id(), DofusSlot.SLOT_IDS[1], 1));

        requestStack.assertLast(new AddItemError(AddItemError.Error.ALREADY_EQUIPED));

        assertEquals(-1, entry.position());
        assertEquals(1, entry.quantity());
    }

    @Test
    void handleErrorRingAlreadyEquipped() throws Exception {
        gamePlayer().inventory().add(itemService.create(2419), 1, RingSlot.RING1);
        InventoryEntry entry = gamePlayer().inventory().add(itemService.create(2419), 1);

        handler.handle(session, new ObjectMoveRequest(entry.id(), RingSlot.RING2, 1));

        requestStack.assertLast(new AddItemError(AddItemError.Error.ALREADY_EQUIPED));

        assertEquals(-1, entry.position());
        assertEquals(1, entry.quantity());
    }

    @Test
    void handleSlotNotEmpty() throws Exception {
        requestStack.clear();
        handler.handle(session, new ObjectMoveRequest(3, 0, 1));

        requestStack.assertOne("OM1|-1");
        requestStack.assertOne("OQ3|9");
        requestStack.assertOne("OAKO4~979~1~0~7e#a#0#0#0d0+10,76#a#0#0#0d0+10");

        assertEquals(2425, player.inventory().bySlot(0).get().item().template().id());
        assertEquals(9, player.inventory().get(3).quantity());
        assertEquals(2425, player.inventory().get(4).item().template().id());
        assertEquals(1, player.inventory().get(4).quantity());

        assertEquals(39, player.inventory().get(1).item().template().id());
        assertEquals(-1, player.inventory().get(1).position());
        assertEquals(1, player.inventory().get(1).quantity());
    }

    @Test
    void functionalNotAllowedOnActiveFight() throws Exception {
        Fight fight = createFight();
        fight.start(new AlternateTeamFighterOrder());

        assertErrorPacket(Error.cantDoDuringFight(), () -> handlePacket(new ObjectMoveRequest(1, -1, 1)));
    }

    @Test
    void functionalSuccessDuringPlacement() throws Exception {
        createFight();

        handlePacket(new ObjectMoveRequest(1, -1, 1));

        assertEquals(-1, gamePlayer().inventory().get(1).position());
        assertEquals(1, gamePlayer().inventory().get(1).quantity());
    }

    @Test
    void handleFeedEquippedPet() throws Exception {
        dataSet.pushPets();

        InventoryEntry pet = gamePlayer().inventory().add(itemService.create(1728), 1, PetSlot.SLOT_ID);
        InventoryEntry food = gamePlayer().inventory().add(itemService.create(284), 5, -1);

        handler.handle(session, new ObjectMoveRequest(food.id(), PetSlot.SLOT_ID, 1));

        assertEquals(4, food.quantity());
        assertEquals(-1, food.position());
        assertEquals(PetSlot.SLOT_ID, pet.position());
        assertEquals(284, pet.effects().stream().filter(effect -> effect.effect() == fr.quatrevieux.araknemu.data.constant.Effect.PET_LAST_MEAL).findFirst().get().special());
    }

    @Test
    void handleEquipPetOnPet() throws Exception {
        dataSet.pushPets();

        InventoryEntry pet = gamePlayer().inventory().add(itemService.create(1728), 1, PetSlot.SLOT_ID);
        InventoryEntry other = gamePlayer().inventory().add(itemService.create(7414), 1, -1);

        handler.handle(session, new ObjectMoveRequest(other.id(), PetSlot.SLOT_ID, 1));

        assertEquals(-1, pet.position());
        assertEquals(PetSlot.SLOT_ID, other.position());
        assertEquals(10, ((Pet) other.item()).life());
    }

    @Test
    void handleMoveOnEmptyPetSlot() throws Exception {
        dataSet.pushPets();

        InventoryEntry food = gamePlayer().inventory().add(itemService.create(284), 5, -1);

        assertThrows(InventoryException.class, () -> handler.handle(session, new ObjectMoveRequest(food.id(), PetSlot.SLOT_ID, 1)));

        assertEquals(5, food.quantity());
        assertEquals(-1, food.position());
    }
}
