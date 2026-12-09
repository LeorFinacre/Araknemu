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

package fr.quatrevieux.araknemu.game.exploration.house.chest;

import fr.quatrevieux.araknemu.data.living.entity.account.HouseChestStorage;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.environment.HouseChest;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A chest of a house, or a public chest without house (i.e. a trash can), shared by all the players
 * The chest of a house can be locked with a code by the house owner
 * A chest can be used by only one player at a time
 */
public final class GameChest {
    private final HouseChest entity;
    private final @Nullable GameHouse house;
    private final HouseChestStorage storage;

    private @Nullable ExplorationPlayer user;

    public GameChest(HouseChest entity, @Nullable GameHouse house, HouseChestStorage storage) {
        this.entity = entity;
        this.house = house;
        this.storage = storage;
    }

    public int id() {
        return entity.id();
    }

    /**
     * The house which contains the chest
     *
     * @return The house, or null for a public chest
     */
    public @Nullable GameHouse house() {
        return house;
    }

    /**
     * Check if the chest is public : it does not belong to a house, and can be used by all the players (i.e. a trash can)
     */
    public boolean isPublic() {
        return house == null;
    }

    /**
     * Position of the chest interactive object
     */
    public Position position() {
        return entity.position();
    }

    /**
     * Check if the chest is locked with a code
     */
    public boolean locked() {
        return !storage.lockCode().isEmpty();
    }

    /**
     * Check if the given code unlocks the chest
     */
    public boolean checkCode(String code) {
        return storage.lockCode().equals(code);
    }

    /**
     * Get the player who uses the chest
     *
     * @return The player, or null if the chest is not used
     */
    public synchronized @Nullable ExplorationPlayer user() {
        return user;
    }

    /**
     * Start using the chest
     *
     * @return false if the chest is already used by another player
     */
    synchronized boolean use(ExplorationPlayer player) {
        if (user != null && user != player) {
            return false;
        }

        user = player;

        return true;
    }

    /**
     * Stop using the chest
     */
    synchronized void release(ExplorationPlayer player) {
        if (user == player) {
            user = null;
        }
    }

    HouseChestStorage storage() {
        return storage;
    }
}
