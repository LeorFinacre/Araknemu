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

package fr.quatrevieux.araknemu.game.monster.environment;

import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupPosition;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.builder.PvmBuilder;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.RequiresNonNull;
import org.checkerframework.checker.nullness.util.NullnessUtil;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Handle a monster group configuration on map and cell
 */
public final class LivingMonsterGroupPosition {
    private final MonsterGroupFactory factory;
    private final FightService fightService;
    private final MonsterEnvironmentService environmentService;
    private final boolean fixed;

    private final MonsterGroupData data;
    private final SpawnCellSelector cellSelector;
    private final boolean respawn;
    private final @Nullable RoamingMonsterGroup roaming;

    private @MonotonicNonNull ExplorationMap map;

    public LivingMonsterGroupPosition(MonsterGroupFactory factory, MonsterEnvironmentService environmentService, FightService fightService, MonsterGroupData data, SpawnCellSelector cellSelector, boolean fixed) {
        this(factory, environmentService, fightService, data, cellSelector, fixed, true);
    }

    /**
     * @param respawn Respawn a new group when a fight is started ? A group released from a soul stone does not respawn
     */
    public LivingMonsterGroupPosition(MonsterGroupFactory factory, MonsterEnvironmentService environmentService, FightService fightService, MonsterGroupData data, SpawnCellSelector cellSelector, boolean fixed, boolean respawn) {
        this(factory, environmentService, fightService, data, cellSelector, fixed, respawn, null);
    }

    /**
     * @param respawn Respawn a new group when a fight is started ? A group released from a soul stone does not respawn
     * @param roaming The roaming group, shared by all the positions of the group, if the group roams between several maps
     */
    public LivingMonsterGroupPosition(MonsterGroupFactory factory, MonsterEnvironmentService environmentService, FightService fightService, MonsterGroupData data, SpawnCellSelector cellSelector, boolean fixed, boolean respawn, @Nullable RoamingMonsterGroup roaming) {
        this.factory = factory;
        this.roaming = roaming;
        this.respawn = respawn;
        this.fightService = fightService;
        this.environmentService = environmentService;
        this.data = data;
        this.cellSelector = cellSelector;
        this.fixed = fixed;
    }

    /**
     * Link the group to the map and populate (spawn) with configured group data
     * This method should be called once, when exploration map is loaded
     *
     * @see fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded
     */
    public void populate(ExplorationMap map) {
        try {
            this.cellSelector.setMap(map);
        } catch (RuntimeException e) {
            // The map cannot be used by a roaming group (no valid spawn cell) : another map is selected
            if (roaming != null) {
                roaming.remove(this);
            }

            throw e;
        }

        this.map = map;

        // A roaming group is only spawned on its current map
        if (roaming != null && !roaming.active(this)) {
            return;
        }

        for (long i = groupStream().count(); i < data.maxCount(); ++i) {
            spawn();
        }
    }

    /**
     * Spawn on the map a group released from a full soul stone
     * The position is linked to the map without spawning the groups of its data
     *
     * @param map The arena map
     * @param monsters The monsters captured into the soul stone
     * @param ownerId The player which has released the group
     * @param ownedUntil Until when only the owner can attack the group
     *
     * @return The spawned group
     */
    public MonsterGroup spawnReleased(ExplorationMap map, List<Monster> monsters, int ownerId, Instant ownedUntil) {
        this.map = map;
        this.cellSelector.setMap(map);

        final MonsterGroup group = factory.createReleased(this, monsters, ownerId, ownedUntil);

        map.add(group);

        return group;
    }

    /**
     * Spawn a new group on the map
     *
     * Note: this method will not check the max count of monsters : if called manually, the group count can exceed max count
     *
     * @return The spawned group
     */
    public MonsterGroup spawn() {
        if (map == null) {
            throw new IllegalStateException("Monster group is not on map");
        }

        final MonsterGroup group = factory.create(data, this);

        map.add(group);

        return group;
    }

    /**
     * Respawn a group on the map
     *
     * Unlike {@link LivingMonsterGroupPosition#spawn()} the maximum number of groups is checked,
     * and this method will do nothing if the map is already full
     */
    public void respawn() {
        // A roaming group respawns on a random map
        if (roaming != null) {
            roaming.respawn();
            return;
        }

        if (map == null) {
            throw new IllegalStateException("Monster group is not on map");
        }

        if (groupStream().count() < data.maxCount()) {
            map.add(factory.create(data, this));
        }
    }

    /**
     * Spawn a group on the map if the map is loaded and not full
     * If the map is not loaded, the group will be spawned on map load
     *
     * @see RoamingMonsterGroup#respawn()
     */
    void spawnIfLoaded() {
        if (map != null && groupStream().count() < data.maxCount()) {
            map.add(factory.create(data, this));
        }
    }

    /**
     * Get list of available monster groups on the map
     */
    public List<MonsterGroup> available() {
        if (map == null) {
            return Collections.emptyList();
        }

        return groupStream().collect(Collectors.toList());
    }

    /**
     * Find the group spawn cell
     *
     * If the cell is fixed (not -1 on {@link MonsterGroupPosition#cell()}), this cell is returned
     * If not, a random free (without creatures, objects, and walkable) cell is returned
     *
     * @see fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell#free()
     * @see SpawnCellSelector#cell()
     */
    public ExplorationMapCell cell() {
        return cellSelector.cell();
    }

    /**
     * Does the current monster group is fixed ?
     * If true, the group cannot move
     */
    public boolean fixed() {
        return fixed;
    }

    /**
     * Does the group is a dungeon group ?
     * A dungeon group always joins the fight on the second team (i.e. fixed team number)
     *
     * @see MonsterGroupData#fixedTeamNumber()
     */
    public boolean dungeon() {
        return data.fixedTeamNumber();
    }

    /**
     * Start a fight with the group
     * If the group is not on the map, no fight will be returned (null)
     *
     * Note: only one fight can be started with a group
     *
     * @param group The monster group. Must be handled by the current instance
     * @param player The player
     *
     * @return The created fight, or null if the group is not on the map
     */
    public @Nullable Fight startFight(MonsterGroup group, ExplorationPlayer player) {
        // The existence of the MonsterGroup instance ensure that the map is already set
        final ExplorationMap map = NullnessUtil.castNonNull(this.map);

        // The group is not on map, so no fight can be started
        if (!map.remove(group)) {
            return null;
        }

        if (respawn) {
            environmentService.respawn(this, data.respawnTime());
        }

        final Fight fight = fightService.handler(PvmBuilder.class).start(
            builder -> builder
                .randomize(!data.fixedTeamNumber())
                .map(map)
                .initiator(player.player())
                .monsterGroup(group)
        );

        fight.dispatcher().register(new MonsterGroupFightEnded(this, group));
        fight.attach(group);

        return fight;
    }

    /**
     * Get stream of groups related to the current group position
     */
    /**
     * Put back a group which has won a fight, with its bonus (stars)
     * The group is restored only if no other group has respawned in its place, i.e. if the maximum number of groups is not reached
     *
     * @param group The group to restore
     *
     * @return true if the group has been restored
     */
    public boolean restore(MonsterGroup group) {
        // A roaming group which has won a fight leaves : it will respawn on another map
        if (roaming != null) {
            return false;
        }

        if (this.map == null || groupStream().count() >= data.maxCount() || this.map.has(group.id())) {
            return false;
        }

        factory.wonFight(group);
        this.map.add(group);

        return true;
    }

    /**
     * Replace the groups of aligned guards which are enemies of the new alignment of the territory
     * Used when a conquest village or a territory changes of owner : the guards defend the new owner
     * The groups into a fight are not replaced, and the roaming groups are ignored
     *
     * @param subAreas The subareas with a new alignment
     */
    public void replaceEnemyGuards(Collection<ExplorationSubArea> subAreas) {
        final ExplorationMap map = this.map;

        if (map == null || roaming != null || !subAreas.contains(map.subArea())) {
            return;
        }

        final Alignment territory = map.subArea().alignment();

        if (!aligned(territory)) {
            return;
        }

        for (MonsterGroup group : available()) {
            if (aligned(group.alignment()) && group.alignment() != territory) {
                map.remove(group);
                release(group);
                spawn();
            }
        }
    }

    /**
     * Release the monsters of a group which has left the world without being captured
     * Its archmonsters become available again
     *
     * @param group The group to release
     */
    public void release(MonsterGroup group) {
        factory.release(group);
    }

    private static boolean aligned(Alignment alignment) {
        return alignment == Alignment.BONTARIAN || alignment == Alignment.BRAKMARIAN;
    }

    @RequiresNonNull("map")
    private Stream<MonsterGroup> groupStream() {
        return map.creatures().stream()
            .filter(MonsterGroup.class::isInstance)
            .map(creature -> (MonsterGroup) creature)
            .filter(group -> this.equals(group.handler()))
        ;
    }
}
