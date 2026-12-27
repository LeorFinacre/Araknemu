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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.value.qual.IntRange;

/**
 * Conquest prism displayed on its map
 */
public final class GamePrism implements ExplorationCreature {
    private final Prism entity;
    private final @Nullable Village village;
    private final Sprite sprite;

    private @Nullable ExplorationMap map;

    public GamePrism(Prism entity) {
        this(entity, null);
    }

    /**
     * @param entity The prism
     * @param village The village of the prism, if it's the heart of a conquest village
     */
    @SuppressWarnings({"assignment", "argument"})
    public GamePrism(Prism entity, @Nullable Village village) {
        this.entity = entity;
        this.village = village;
        this.sprite = new PrismSprite(this);
    }

    @Override
    public Sprite sprite() {
        return sprite;
    }

    @Override
    public int id() {
        return Sprite.Type.PRISM.toSpriteId(entity.id());
    }

    @Override
    @SuppressWarnings("argument") // Ignore invalid cell
    public ExplorationMapCell cell() {
        final ExplorationMap map = this.map;

        if (map == null) {
            throw new IllegalStateException("The prism has not join a map");
        }

        return map.get(entity.position().cell());
    }

    @Override
    public Direction orientation() {
        return Direction.SOUTH_EAST;
    }

    @Override
    public <R> @Nullable R apply(Operation<R> operation) {
        return operation.onPrism(this);
    }

    /**
     * The prism data
     */
    public Prism entity() {
        return entity;
    }

    /**
     * The village of the prism, if it's the heart of a conquest village
     * The heart can only be attacked while the prism room of the village is open, and it's never removed
     */
    public @Nullable Village village() {
        return village;
    }

    /**
     * The alignment of the prism
     */
    public Alignment alignment() {
        return entity.alignment();
    }

    /**
     * The grade of the prism, displayed by the client
     *
     * @see Prism#grade()
     */
    public @IntRange(from = 1, to = 10) int grade() {
        return entity.grade();
    }

    /**
     * The level of the prism, from 1 to 5 : the grade of the prism divided by 2, rounded up
     * It's the grade of the prism monster used in the fights
     */
    public @IntRange(from = 1, to = 5) int level() {
        return (grade() + 1) / 2;
    }

    /**
     * The position of the prism
     */
    public Position position() {
        return entity.position();
    }

    /**
     * The map where the prism is displayed, if loaded
     */
    public @Nullable ExplorationMap map() {
        return map;
    }

    /**
     * Display the prism on its map
     * Do nothing if the prism is already on this map
     */
    public void join(ExplorationMap map) {
        if (this.map == map) {
            return;
        }

        this.map = map;
        map.add(this);
    }

    /**
     * Remove the prism from its map
     */
    public void leave() {
        final ExplorationMap map = this.map;

        if (map != null) {
            this.map = null;
            map.remove(this);
        }
    }
}
