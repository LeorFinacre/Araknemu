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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * Conquest village of the game server
 * All the subareas of the village take the alignment of its owner
 *
 * The owner keeps a prism into the prism room of the village : the heart.
 * An attack follows these steps (see {@link VillageAttackService}) :
 * the gate opens when its guards are defeated, then the prism room opens for half of the gate duration,
 * and the owner changes one minute after the closing of the room if the heart has been destroyed.
 */
public final class Village {
    /**
     * Offset of the id of the heart prisms, to not conflict with the placed prisms
     */
    public static final int HEART_ID_OFFSET = 100000;

    private final ConquestVillage entity;
    private final int serverId;
    private final ExplorationSubArea prismRoom;
    private final List<ExplorationSubArea> subAreas;
    private volatile Alignment owner;
    private volatile Instant ownerSince;
    private volatile @Nullable GamePrism heart;

    private volatile Phase phase = Phase.NONE;
    private volatile @Nullable Alignment attacker;
    private volatile @Nullable Alignment conqueror;

    public Village(ConquestVillage entity, int serverId, ExplorationSubArea prismRoom, List<ExplorationSubArea> subAreas, Alignment owner, Instant ownerSince) {
        this.entity = entity;
        this.serverId = serverId;
        this.prismRoom = prismRoom;
        this.subAreas = subAreas;
        this.owner = owner;
        this.ownerSince = ownerSince;
    }

    /**
     * The village id, which is the id of the subarea of its prism room
     */
    public int id() {
        return entity.id();
    }

    /**
     * The subarea of the prism room, where the heart is placed
     */
    public ExplorationSubArea prismRoom() {
        return prismRoom;
    }

    /**
     * All the subareas of the village
     */
    public List<ExplorationSubArea> subAreas() {
        return subAreas;
    }

    public ConquestVillage entity() {
        return entity;
    }

    /**
     * The current owner : bontarian, brakmarian or neutral
     */
    public Alignment owner() {
        return owner;
    }

    public Instant ownerSince() {
        return ownerSince;
    }

    /**
     * The prism of the owner into the prism room
     * Null if the village is neutral
     */
    public @Nullable GamePrism heart() {
        return heart;
    }

    /**
     * Is the gate of the village open ?
     * The gate is open for all the players during an attack
     */
    public boolean doorOpen() {
        return phase == Phase.DOOR_OPEN;
    }

    /**
     * Is the prism room open ?
     * The heart can only be attacked while the prism room is open
     */
    public boolean prismRoomOpen() {
        return phase == Phase.ROOM_OPEN;
    }

    /**
     * Is the village under attack ? (from the opening of the gate to the change of owner)
     */
    public boolean attacked() {
        return phase != Phase.NONE;
    }

    /**
     * The alignment which attacks the village
     * Null if the village is not attacked
     */
    public @Nullable Alignment attacker() {
        return attacker;
    }

    /**
     * The alignment which has destroyed the heart during the current attack
     * It becomes the owner of the village one minute after the closing of the prism room
     */
    public @Nullable Alignment conqueror() {
        return conqueror;
    }

    /**
     * Check if the player can go into the village
     * Only the players of the owner alignment can enter while the gate is closed.
     * A neutral village is open to everyone.
     */
    public boolean canEnter(Alignment side) {
        return !ConquestService.canConquer(owner) || side == owner || doorOpen() || prismRoomOpen();
    }

    /**
     * Check if the player can go into the prism room
     * Only the players of the owner alignment can enter while the room is closed.
     */
    public boolean canEnterPrismRoom(Alignment side) {
        return !ConquestService.canConquer(owner) || side == owner || prismRoomOpen();
    }

    /**
     * Check if the player can use the advantages of the village (workbench, store...)
     * They are reserved to the owner alignment, or open to everyone when the village is neutral.
     */
    public boolean canUseAdvantages(Alignment side) {
        return !ConquestService.canConquer(owner) || side == owner;
    }

    void setOwner(Alignment owner, Instant since) {
        this.owner = owner;
        this.ownerSince = since;

        final Alignment conqueror = ConquestService.canConquer(owner) ? owner : null;

        for (ExplorationSubArea subArea : subAreas) {
            subArea.setConqueror(conqueror);
            subArea.setAccess(subArea == prismRoom ? this::canEnterPrismRoom : restricted(subArea) ? this::canEnter : null);
        }

        final GamePrism lastHeart = heart;

        if (lastHeart != null) {
            lastHeart.leave();
        }

        heart = conqueror == null ? null : new GamePrism(
            new Prism(HEART_ID_OFFSET + entity.id(), serverId, conqueror, prismRoom.id(), entity.prismPosition(), Instant.EPOCH),
            this
        );
    }

    private boolean restricted(ExplorationSubArea subArea) {
        for (int id : entity.restrictedSubAreas()) {
            if (id == subArea.id()) {
                return true;
            }
        }

        return false;
    }

    void startAttack(Alignment attacker) {
        this.attacker = attacker;
        this.conqueror = null;
        this.phase = Phase.DOOR_OPEN;
    }

    void openPrismRoom() {
        phase = Phase.ROOM_OPEN;
    }

    void closePrismRoom() {
        phase = Phase.CLOSED;
    }

    void setConqueror(Alignment conqueror) {
        this.conqueror = conqueror;
    }

    void stopAttack() {
        phase = Phase.NONE;
        attacker = null;
        conqueror = null;
    }

    /**
     * Steps of the attack of a village
     */
    enum Phase {
        NONE,
        DOOR_OPEN,
        ROOM_OPEN,
        CLOSED,
    }
}
