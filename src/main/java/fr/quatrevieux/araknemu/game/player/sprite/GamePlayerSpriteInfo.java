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

package fr.quatrevieux.araknemu.game.player.sprite;

import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.game.player.energy.PlayerEnergy;
import fr.quatrevieux.araknemu.game.player.incarnation.Incarnation;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessories;

import java.util.function.BooleanSupplier;

/**
 * Sprite info for game player
 */
public final class GamePlayerSpriteInfo extends AbstractPlayerSpriteInfo {
    /**
     * Sprite of a ghost
     */
    public static final int GHOST_GFX = 8004;

    private final PlayerEnergy energy;
    private final Accessories accessories;
    private final PlayerInventory inventory;

    public GamePlayerSpriteInfo(Player player, PlayerInventory inventory, PlayerEnergy energy) {
        this(player, inventory, energy, () -> false);
    }

    /**
     * @param player The player entity
     * @param inventory The inventory, for the accessories
     * @param energy The energy, for the tomb and ghost appearance
     * @param riding Check if the player rides its mount : the pet is hidden while riding
     */
    public GamePlayerSpriteInfo(Player player, PlayerInventory inventory, PlayerEnergy energy, BooleanSupplier riding) {
        super(player);

        this.energy = energy;
        this.inventory = inventory;
        this.accessories = new RidingAccessories(inventory.accessories(), riding);
    }

    @Override
    public int gfxId() {
        switch (energy.state()) {
            case TOMB:
                return 10 * race().ordinal() + 3;

            case GHOST:
                return GHOST_GFX;

            default:
                return Incarnation.equipped(inventory).map(Incarnation::gfxId).orElseGet(super::gfxId);
        }
    }

    @Override
    public Accessories accessories() {
        return accessories;
    }
}
