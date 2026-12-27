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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import fr.quatrevieux.araknemu.game.monster.group.generator.MonsterListGenerator;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Creates monster groups
 */
public final class MonsterGroupFactory {
    private final MonsterListGenerator generator;
    private final @NonNegative int bonusPerHour;
    private final @NonNegative int maxBonus;
    private final @Positive int wonFightBonusRate;

    /**
     * Last group id for generate id sequence
     */
    private final AtomicInteger lastGroupId = new AtomicInteger();

    public MonsterGroupFactory(MonsterListGenerator generator) {
        this(generator, MonsterGroup.DEFAULT_BONUS_PER_HOUR, MonsterGroup.DEFAULT_MAX_BONUS, MonsterGroup.DEFAULT_WON_FIGHT_BONUS_RATE);
    }

    /**
     * @param generator The monster list generator
     * @param bonusPerHour The bonus (stars), in percent, earned by a group per hour
     * @param maxBonus The maximum bonus of a group, in percent
     */
    public MonsterGroupFactory(MonsterListGenerator generator, @NonNegative int bonusPerHour, @NonNegative int maxBonus) {
        this(generator, bonusPerHour, maxBonus, MonsterGroup.DEFAULT_WON_FIGHT_BONUS_RATE);
    }

    /**
     * @param generator The monster list generator
     * @param bonusPerHour The bonus (stars), in percent, earned by a group per hour
     * @param maxBonus The maximum bonus of a group, in percent
     * @param wonFightBonusRate Multiplier of the bonus increase of a group which has won a fight against players
     */
    public MonsterGroupFactory(MonsterListGenerator generator, @NonNegative int bonusPerHour, @NonNegative int maxBonus, @Positive int wonFightBonusRate) {
        this.wonFightBonusRate = wonFightBonusRate;
        this.generator = generator;
        this.bonusPerHour = bonusPerHour;
        this.maxBonus = maxBonus;
    }

    /**
     * Create a monster group which is not on a map, for a fight started by a script (like a npc dialog)
     * The group has no bonus, and no teleport position after the fight
     *
     * @param monsters The monsters of the group
     * @param cell The cell of the group (the fight flag)
     */
    public MonsterGroup createStandalone(List<Monster> monsters, ExplorationMapCell cell) {
        return new MonsterGroup(
            null,
            lastGroupId.incrementAndGet(),
            monsters,
            Direction.SOUTH_EAST,
            cell,
            new Position(0, 0),
            Instant.now(),
            0,
            0
        );
    }

    /**
     * Create a group released from a full soul stone
     * Only the owner can attack the group during the given delay, and the group cannot be captured again
     *
     * @param handler The position of the group (without respawn)
     * @param monsters The monsters captured into the soul stone
     * @param ownerId The player which has released the group
     * @param ownedUntil Until when only the owner can attack the group
     */
    public MonsterGroup createReleased(LivingMonsterGroupPosition handler, List<Monster> monsters, int ownerId, Instant ownedUntil) {
        return new MonsterGroup(
            handler,
            lastGroupId.incrementAndGet(),
            monsters,
            Direction.SOUTH_EAST,
            handler.cell(),
            new Position(0, 0),
            Instant.now(),
            0,
            0,
            ownerId,
            ownedUntil,
            false
        );
    }

    /**
     * Create the monster group from data
     * The aligned monsters (guards) of the group data are generated with the alignment of the territory
     */
    public MonsterGroup create(MonsterGroupData data, LivingMonsterGroupPosition handler) {
        final ExplorationMapCell cell = handler.cell();
        final Alignment territory = cell.map().subArea().alignment();

        return new MonsterGroup(
            handler,
            lastGroupId.incrementAndGet(),
            generator.generate(data, territory),
            Direction.SOUTH_EAST,
            cell,
            data.winFightTeleport(),
            Instant.now(),
            bonusPerHour,
            maxBonus
        );
    }

    /**
     * Release the monsters of a group which has left the world without being captured (i.e. killed or fight cancelled)
     * This method is used to make the archmonsters of the group available again
     *
     * @param group The group to release
     */
    /**
     * Apply the faster bonus increase on a group which has won a fight against players
     *
     * @param group The winner group
     */
    public void wonFight(MonsterGroup group) {
        group.accelerateBonus(wonFightBonusRate);
    }

    public void release(MonsterGroup group) {
        generator.release(group.monsters());
    }
}
