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

import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.item.inventory.ItemEntry;
import fr.quatrevieux.araknemu.game.item.inventory.exception.AlreadyEquippedException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.BadLevelException;
import fr.quatrevieux.araknemu.game.item.inventory.exception.TwoHandedWeaponException;
import fr.quatrevieux.araknemu.game.item.living.LivingItemService;
import fr.quatrevieux.araknemu.game.item.type.Pet;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import fr.quatrevieux.araknemu.game.player.inventory.slot.PetSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.ShieldSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.constraint.TwoHandedWeaponConstraint;
import fr.quatrevieux.araknemu.game.player.pet.PetService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.object.ObjectMoveRequest;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.object.AddItemError;
import org.checkerframework.common.value.qual.IntRange;

/**
 * Move an object from the repository
 */
public final class MoveObject extends AbstractPlayingPacketHandler<ObjectMoveRequest> {
    private final PetService petService;
    private final LivingItemService livingItemService;

    public MoveObject(PetService petService, LivingItemService livingItemService) {
        this.petService = petService;
        this.livingItemService = livingItemService;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, ObjectMoveRequest packet) throws Exception {
        final PlayerInventory inventory = player.inventory();
        final @IntRange(from = -1, to = InventorySlots.SLOT_MAX) int position = packet.position();

        if (position == PetSlot.SLOT_ID && feedPet(player, inventory.get(packet.id()))) {
            return;
        }

        // A living item is not equipped : it is associated to the equipped item
        if (position != ItemEntry.DEFAULT_POSITION && inventory.get(packet.id()).item().type().superType() == SuperType.LIVING_OBJECT) {
            livingItemService.associate(player, inventory.get(packet.id()), position);
            return;
        }

        if (position != ItemEntry.DEFAULT_POSITION) {
            // Unequip the item from the target position
            inventory.bySlot(position)
                .filter(entry -> entry.id() != packet.id())
                .ifPresent(InventoryEntry::unequip)
            ;

            unequipIncompatibleItem(session, inventory, inventory.get(packet.id()), position);
        }

        try {
            inventory
                .get(packet.id())
                .move(position, packet.quantity())
            ;
        } catch (BadLevelException e) {
            session.send(new AddItemError(AddItemError.Error.TOO_LOW_LEVEL));
        } catch (AlreadyEquippedException e) {
            session.send(new AddItemError(AddItemError.Error.ALREADY_EQUIPED));
        } catch (TwoHandedWeaponException e) {
            // Should not occur : the incompatible item is unequipped before
        }
    }

    /**
     * A two-handed weapon and a shield cannot be equipped together
     * So the other item is unequipped, and the player is informed
     */
    private void unequipIncompatibleItem(GameSession session, PlayerInventory inventory, InventoryEntry entry, int position) {
        if (position == WeaponSlot.SLOT_ID && TwoHandedWeaponConstraint.isTwoHandedWeapon(entry.item())) {
            inventory.bySlot(ShieldSlot.SLOT_ID).ifPresent(shield -> {
                shield.unequip();
                session.send(Information.shieldUnequippedForTwoHandedWeapon());
            });
        } else if (position == ShieldSlot.SLOT_ID && entry.item().type().superType() == SuperType.SHIELD) {
            inventory.bySlot(WeaponSlot.SLOT_ID)
                .filter(weapon -> TwoHandedWeaponConstraint.isTwoHandedWeapon(weapon.item()))
                .ifPresent(weapon -> {
                    weapon.unequip();
                    session.send(Information.twoHandedWeaponUnequippedForShield());
                })
            ;
        }
    }

    /**
     * An item which is not a pet is moved on the equipped pet: give it as food
     *
     * @return true if the item has been given to the pet
     */
    private boolean feedPet(GamePlayer player, InventoryEntry food) {
        if (food.item() instanceof Pet) {
            return false;
        }

        return petService.equipped(player)
            .map(pet -> {
                petService.feed(player, pet, food);

                return true;
            })
            .orElse(false)
        ;
    }

    @Override
    public Class<ObjectMoveRequest> packet() {
        return ObjectMoveRequest.class;
    }
}
