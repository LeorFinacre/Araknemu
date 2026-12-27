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

package fr.quatrevieux.araknemu.game.exploration.area;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.Area;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.function.Predicate;

/**
 * SubArea for exploration map
 */
public final class ExplorationSubArea {
    private final SubArea subArea;
    private final Area area;

    /**
     * The alignment of the prism placed into the subarea
     * Null if there is no prism
     */
    private volatile @Nullable Alignment conqueror = null;

    /**
     * Is the prism of the subarea under attack ?
     */
    private volatile boolean attacked = false;
    private volatile @Nullable Predicate<Alignment> access = null;

    public ExplorationSubArea(SubArea subArea, Area area) {
        this.subArea = subArea;
        this.area = area;
    }

    /**
     * Get the id of the subarea
     *
     * @see SubArea#id()
     */
    public int id() {
        return subArea.id();
    }

    /**
     * Get the parent area
     */
    public Area area() {
        return area;
    }

    /**
     * Can the subarea be conquered by placing a prism ?
     *
     * @see SubArea#conquestable()
     */
    public boolean conquestable() {
        return subArea.conquestable();
    }

    /**
     * Get the ids of the neighbour subareas
     *
     * @see SubArea#neighbours()
     */
    public int[] neighbours() {
        return subArea.neighbours();
    }

    /**
     * Check if the given subarea is a neighbour of this one
     *
     * @see SubArea#neighbours()
     */
    public boolean isNeighbour(ExplorationSubArea other) {
        for (int neighbour : subArea.neighbours()) {
            if (neighbour == other.id()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Get the subarea alignment
     * The alignment of the prism placed into the subarea is returned if present
     * Otherwise, the default alignment of the subarea is used
     *
     * @see ExplorationSubArea#defaultAlignment()
     */
    public Alignment alignment() {
        final Alignment current = conqueror;

        return current != null ? current : subArea.alignment();
    }

    /**
     * Get the alignment of the subarea, without prism
     *
     * @see SubArea#alignment()
     */
    public Alignment defaultAlignment() {
        return subArea.alignment();
    }

    /**
     * Change the alignment given by a prism
     * This method should only be called by the conquest service, which handles the prisms
     *
     * @param conqueror The alignment of the prism, or null to remove the prism
     *
     * @see fr.quatrevieux.araknemu.game.conquest.ConquestService
     */
    public void setConqueror(@Nullable Alignment conqueror) {
        this.conqueror = conqueror;
    }

    /**
     * Check if the prism of the subarea is under attack
     * It's not possible to use a zaap to an enemy subarea under attack
     */
    public boolean attacked() {
        return attacked;
    }

    /**
     * Define if the prism of the subarea is under attack
     * This method should only be called by the prism attack service
     *
     * @see fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService
     */
    public void setAttacked(boolean attacked) {
        this.attacked = attacked;
    }

    /**
     * Check if a player of the given alignment can go into the subarea
     * The access is restricted by the conquest villages : only the owner can enter while the gate is closed
     *
     * @param side The alignment of the player
     */
    public boolean canEnter(Alignment side) {
        final Predicate<Alignment> access = this.access;

        return access == null || access.test(side);
    }

    /**
     * Define the access rule of the subarea
     * This method should only be called by the conquest service, which handles the villages
     *
     * @param access Check the alignment of the player. Null to allow everyone.
     */
    public void setAccess(@Nullable Predicate<Alignment> access) {
        this.access = access;
    }
}
