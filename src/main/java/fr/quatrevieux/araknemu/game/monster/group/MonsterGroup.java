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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.monster.group;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.maps.path.Path;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.creature.Operation;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.CreatureMoving;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Group of monsters
 * The group is the only creature which can be found on exploration for interacting with {@link Monster}
 */
public final class MonsterGroup implements ExplorationCreature {
    public static final int DEFAULT_BONUS_PER_HOUR = 2;
    public static final int DEFAULT_MAX_BONUS = 200;
    public static final int DEFAULT_WON_FIGHT_BONUS_RATE = 2;

    private final @Nullable LivingMonsterGroupPosition handler;
    private final int id;
    private final List<Monster> monsters;
    private final Position winFightTeleportPosition;

    // The bonus is bonusBase + (hours since bonusSince) * bonusPerHour * bonusRate
    private Instant bonusSince;
    private @NonNegative int bonusBase = 0;
    private @Positive int bonusRate = 1;
    private final @NonNegative int bonusPerHour;
    private final @NonNegative int maxBonus;
    private final MonsterGroupSprite sprite;
    private final int ownerId;
    private final Instant ownedUntil;
    private final boolean capturable;

    private Direction orientation;
    private ExplorationMapCell cell;

    public MonsterGroup(@Nullable LivingMonsterGroupPosition handler, int id, List<Monster> monsters, Direction orientation, ExplorationMapCell cell, Position winFightTeleportPosition) {
        this(handler, id, monsters, orientation, cell, winFightTeleportPosition, Instant.now());
    }

    public MonsterGroup(@Nullable LivingMonsterGroupPosition handler, int id, List<Monster> monsters, Direction orientation, ExplorationMapCell cell, Position winFightTeleportPosition, Instant spawnedAt) {
        this(handler, id, monsters, orientation, cell, winFightTeleportPosition, spawnedAt, DEFAULT_BONUS_PER_HOUR, DEFAULT_MAX_BONUS);
    }

    public MonsterGroup(@Nullable LivingMonsterGroupPosition handler, int id, List<Monster> monsters, Direction orientation, ExplorationMapCell cell, Position winFightTeleportPosition, Instant spawnedAt, @NonNegative int bonusPerHour, @NonNegative int maxBonus) {
        this(handler, id, monsters, orientation, cell, winFightTeleportPosition, spawnedAt, bonusPerHour, maxBonus, 0, Instant.MIN, true);
    }

    /**
     * @param ownerId The player which can attack the group until ownedUntil, or 0 if the group can be attacked by anyone
     * @param ownedUntil Until when only the owner can attack the group
     * @param capturable Can the soul of the group be captured into a soul stone at the end of the fight ?
     */
    @SuppressWarnings({"assignment", "argument"})
    public MonsterGroup(@Nullable LivingMonsterGroupPosition handler, int id, List<Monster> monsters, Direction orientation, ExplorationMapCell cell, Position winFightTeleportPosition, Instant spawnedAt, @NonNegative int bonusPerHour, @NonNegative int maxBonus, int ownerId, Instant ownedUntil, boolean capturable) {
        this.bonusSince = spawnedAt;
        this.ownerId = ownerId;
        this.ownedUntil = ownedUntil;
        this.capturable = capturable;
        this.bonusPerHour = bonusPerHour;
        this.maxBonus = maxBonus;
        this.handler = handler;
        this.id = id;
        this.monsters = monsters;
        this.orientation = orientation;
        this.cell = cell;
        this.winFightTeleportPosition = winFightTeleportPosition;

        this.sprite = new MonsterGroupSprite(this);
    }

    @Override
    public Sprite sprite() {
        return sprite;
    }

    @Override
    public int id() {
        return Sprite.Type.MONSTER_GROUP.toSpriteId(id);
    }

    @Override
    public ExplorationMapCell cell() {
        return cell;
    }

    @Override
    public Direction orientation() {
        return orientation;
    }

    @Override
    public <R> @Nullable R apply(Operation<R> operation) {
        return operation.onMonsterGroup(this);
    }

    /**
     * Monsters that compose the group
     */
    public List<Monster> monsters() {
        return monsters;
    }

    /**
     * Get the group position handler
     */
    /**
     * Get the bonus of the group, in percent, applied on the experience and the item drops
     * The group earns a configured percent per hour since its spawn (2% by default), up to a maximum (200% by default)
     * The bonus is displayed as stars by the client : one star for 20%, red stars after 100%
     *
     * @see MonsterGroup#accelerateBonus(int) for a group which has won a fight
     */
    public @NonNegative int bonus() {
        final long hours = Duration.between(bonusSince, Instant.now()).toHours();

        return (int) Math.max(0, Math.min(maxBonus, bonusBase + hours * bonusPerHour * bonusRate));
    }

    /**
     * Change the bonus of the group, by moving back the start of its increase
     * The bonus will continue to increase normally, up to the maximum bonus
     * If the bonus is not a multiple of the bonus per hour, it will be rounded up
     *
     * @param percent The new bonus, in percent
     *
     * @return The bonus of the group after the change
     */
    public @NonNegative int setBonus(@NonNegative int percent) {
        if (bonusPerHour > 0) {
            final int perHour = bonusPerHour * bonusRate;
            final long hours = (Math.min(percent, maxBonus) + perHour - 1) / perHour;

            bonusBase = 0;
            bonusSince = Instant.now().minus(Duration.ofHours(hours));
        }

        return bonus();
    }

    /**
     * Increase faster the bonus of the group, used when the group has won a fight against players
     * The current bonus is kept, and the next hours will give the bonus per hour multiplied by the rate
     * The rate is not cumulative : winning another fight keeps the same rate
     *
     * @param rate The bonus increase multiplier
     */
    public void accelerateBonus(@Positive int rate) {
        final long hours = Math.max(0, Duration.between(bonusSince, Instant.now()).toHours());

        bonusBase = (int) Math.min(maxBonus, bonusBase + hours * bonusPerHour * bonusRate);
        bonusSince = bonusSince.plus(Duration.ofHours(hours));
        bonusRate = rate;
    }

    /**
     * The multiplier of the bonus increase (1 by default, more after a won fight)
     */
    public @Positive int bonusRate() {
        return bonusRate;
    }

    /**
     * The distance, in cells, from which the group attacks the players
     * This is the highest aggression distance of its monsters, so 0 means that the group is not aggressive
     */
    public @NonNegative int aggressionDistance() {
        int distance = 0;

        for (Monster monster : monsters) {
            distance = Math.max(distance, monster.aggressionDistance());
        }

        return distance;
    }

    /**
     * The alignment of the group : the alignment shared by all its monsters, or NONE if they have different alignments
     *
     * @see Monster#alignment()
     */
    public Alignment alignment() {
        @Nullable Alignment alignment = null;

        for (Monster monster : monsters) {
            if (alignment == null) {
                alignment = monster.alignment();
            } else if (alignment != monster.alignment()) {
                return Alignment.NONE;
            }
        }

        return alignment != null ? alignment : Alignment.NONE;
    }

    public @Nullable LivingMonsterGroupPosition handler() {
        return handler;
    }

    /**
     * Can the soul of the group be captured into a soul stone at the end of the fight ?
     * The groups released from a soul stone into an arena cannot be captured again
     */
    public boolean capturable() {
        return capturable;
    }

    /**
     * Check if the player can attack the group
     * A group released from a soul stone can only be attacked by its owner during the first minutes
     *
     * @param player The attacker
     */
    public boolean canBeAttackedBy(ExplorationPlayer player) {
        return ownerId == 0 || player.id() == ownerId || Instant.now().isAfter(ownedUntil);
    }

    /**
     * Attack the group and start a PvM fight
     * After this call, the monster group and the player will be removed from map to join the fight
     *
     * Null is returned if the group is not on the map, or if the player cannot attack the group (see {@link MonsterGroup#canBeAttackedBy(ExplorationPlayer)})
     *
     * Note: only one fight can be started with a group
     *
     * @param player The attacker
     *
     * @return The created fight, or null if the group is not on the map
     *
     * @see fr.quatrevieux.araknemu.game.fight.type.PvmType
     */
    public @Nullable Fight startFight(ExplorationPlayer player) {
        // Dead players (tomb or ghost) cannot fight
        if (!player.player().properties().energy().alive() || !canBeAttackedBy(player)) {
            return null;
        }

        final LivingMonsterGroupPosition handler = this.handler;

        // The group is not on a map (started by a script) : the fight must be started by the script
        if (handler == null) {
            return null;
        }

        final Fight fight = handler.startFight(this, player);

        // The player joins the fight in the fight thread : the actions sent with the move (like the use of a resource
        // under the group) must not be started meanwhile
        if (fight != null) {
            player.interactions().stop();
        }

        return fight;
    }

    /**
     * Move the group
     * The cell will be set at the path target
     *
     * @param path The move path
     */
    public void move(Path<ExplorationMapCell> path) {
        cell = path.target();
        cell.map().dispatch(new CreatureMoving(this, path));
    }

    /**
     * Get the teleport position when win a fight with the group
     * The position may be null, to not teleport after the fight
     *
     * @see Position#isNull()
     * @see fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData#winFightTeleport()
     */
    public Position winFightTeleportPosition() {
        return winFightTeleportPosition;
    }
}
