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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.maps.path.Path;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tax collector placed on a map by a guild
 */
public final class GameTaxCollector implements ExplorationCreature {
    private final TaxCollector entity;
    private final GameGuild guild;
    private final Sprite sprite;
    private final List<TaxCollectorEntry> items;

    private @Nullable ExplorationMap map;
    private @NonNegative int cell;
    private boolean harvested = false;
    private @Nullable TaxCollectorAttack attack = null;

    @SuppressWarnings({"assignment", "argument"})
    public GameTaxCollector(TaxCollector entity, GameGuild guild, Collection<TaxCollectorEntry> items) {
        this.entity = entity;
        this.guild = guild;
        this.items = new ArrayList<>(items);
        this.cell = entity.position().cell();
        this.sprite = new TaxCollectorSprite(this);
    }

    public GameTaxCollector(TaxCollector entity, GameGuild guild) {
        this(entity, guild, Collections.emptyList());
    }

    @Override
    public Sprite sprite() {
        return sprite;
    }

    /**
     * Get the sprite id of the tax collector
     *
     * @see GameTaxCollector#taxCollectorId() For get the tax collector id
     */
    @Override
    public int id() {
        return Sprite.Type.COLLECTOR.toSpriteId(entity.id());
    }

    @Override
    @SuppressWarnings("argument") // Ignore invalid cell
    public ExplorationMapCell cell() {
        final ExplorationMap map = this.map;

        if (map == null) {
            throw new IllegalStateException("The tax collector has not join a map");
        }

        return map.get(cell);
    }

    @Override
    public Direction orientation() {
        return entity.orientation();
    }

    @Override
    public <R> @Nullable R apply(Operation<R> operation) {
        return operation.onTaxCollector(this);
    }

    /**
     * Get the tax collector id (i.e. the entity id)
     */
    public int taxCollectorId() {
        return entity.id();
    }

    /**
     * The owner guild
     */
    public GameGuild guild() {
        return guild;
    }

    /**
     * The tax collector position
     */
    /**
     * The current position of the tax collector
     * The cell may differ from the hire position, because the tax collector moves on the map
     */
    public Position position() {
        return new Position(entity.position().map(), cell);
    }

    /**
     * The first name id, as defined in the client lang file
     */
    public @NonNegative int firstName() {
        return entity.firstName();
    }

    /**
     * The last name id, as defined in the client lang file
     */
    public @NonNegative int lastName() {
        return entity.lastName();
    }

    /**
     * The character id who has hired the tax collector
     */
    public int hirerId() {
        return entity.hirerId();
    }

    /**
     * The hire date
     */
    public Instant hireDate() {
        return entity.hireDate();
    }

    /**
     * Get the map where the tax collector is placed
     * Returns null if the map is not loaded
     */
    /**
     * The collected experience, given to the guild on harvest
     */
    public @NonNegative long experience() {
        return entity.experience();
    }

    /**
     * The collected kamas
     */
    public @NonNegative long kamas() {
        return entity.kamas();
    }

    /**
     * The collected items
     */
    public List<TaxCollectorEntry> items() {
        return Collections.unmodifiableList(items);
    }

    /**
     * The total weight of collected items
     */
    public @NonNegative int weight() {
        int weight = 0;

        for (TaxCollectorEntry entry : items) {
            weight += entry.item().template().weight() * entry.quantity();
        }

        return weight;
    }

    /**
     * Get a collected item by its entry id
     *
     * @return The entry, or null if not found
     */
    public @Nullable TaxCollectorEntry item(int entryId) {
        for (TaxCollectorEntry entry : items) {
            if (entry.id() == entryId) {
                return entry;
            }
        }

        return null;
    }

    /**
     * Check if a guild member is harvesting the tax collector
     */
    public boolean harvested() {
        return harvested;
    }

    /**
     * Get the current attack of the tax collector
     *
     * @return The attack, or null if the tax collector is not attacked
     */
    public @Nullable TaxCollectorAttack attack() {
        return attack;
    }

    /**
     * Move the tax collector on its map
     *
     * @param path The path to follow
     */
    public void move(Path<ExplorationMapCell> path) {
        final ExplorationMap map = this.map;

        if (map == null) {
            return;
        }

        cell = path.target().id();
        map.dispatch(new CreatureMoving(this, path));
    }

    public @Nullable ExplorationMap map() {
        return map;
    }

    /**
     * Add the tax collector to the map
     * Do nothing if the tax collector is already on the map
     *
     * @param map The map. Must be the map of the tax collector position
     */
    public void join(ExplorationMap map) {
        if (this.map == map) {
            return;
        }

        this.map = map;
        map.add(this);
    }

    /**
     * Remove the tax collector from its map
     */
    public void leave() {
        final ExplorationMap map = this.map;

        if (map != null) {
            this.map = null;
            map.remove(this);
        }
    }

    TaxCollector entity() {
        return entity;
    }

    /**
     * Get the entry of an item equals to the given one
     *
     * @return The entry, or null if the item is not in the inventory
     */
    @Nullable TaxCollectorEntry entry(Item item) {
        for (TaxCollectorEntry entry : items) {
            if (entry.item().equals(item)) {
                return entry;
            }
        }

        return null;
    }

    /**
     * Get the next available entry id
     */
    int nextEntryId() {
        int id = 0;

        for (TaxCollectorEntry entry : items) {
            id = Math.max(id, entry.id());
        }

        return id + 1;
    }

    void addEntry(TaxCollectorEntry entry) {
        items.add(entry);
    }

    void removeEntry(TaxCollectorEntry entry) {
        items.remove(entry);
    }

    void setHarvested(boolean harvested) {
        this.harvested = harvested;
    }

    void setAttack(@Nullable TaxCollectorAttack attack) {
        this.attack = attack;
    }
}
