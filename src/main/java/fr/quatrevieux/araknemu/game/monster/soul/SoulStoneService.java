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

package fr.quatrevieux.araknemu.game.monster.soul;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Interval;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterGroupData;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.MonsterService;
import fr.quatrevieux.araknemu.game.monster.environment.FixedCellSelector;
import fr.quatrevieux.araknemu.game.monster.environment.LivingMonsterGroupPosition;
import fr.quatrevieux.araknemu.game.monster.environment.MonsterEnvironmentService;
import fr.quatrevieux.araknemu.game.monster.environment.RandomCellSelector;
import fr.quatrevieux.araknemu.game.monster.environment.SpawnCellSelector;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroupFactory;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.util.Asserter;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handle the full soul stones : a group of monsters captured at the end of a fight, which can be fought again into an arena
 *
 * Each captured monster is stored as an effect {@link Effect#SOUL_STONE_MONSTER} of the stone,
 * with the grade number as first argument, the level as second argument and the monster id as third argument
 *
 * @see fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmSoulCaptureProvider
 */
public final class SoulStoneService {
    /**
     * The item template of the full soul stone
     */
    public static final int FULL_SOUL_STONE = 7010;

    /**
     * The item type "Pierre d'âme pleine" : the full soul stones, and the spiritual gems ("Gemme Spirituelle de Bouftou Royal")
     * which contain a fixed group of monsters
     */
    public static final int FULL_SOUL_STONE_TYPE = 85;

    /**
     * The maps of the arenas of Bonta and Brâkmar, where the full soul stones can be released
     */
    public static final Set<Integer> ARENAS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        10131, 10132, 10133, 10134, // Bonta
        10135, 10136, 10137, 10138 // Brâkmar
    )));

    /**
     * During this delay, only the owner of the stone can attack the released group
     */
    public static final Duration OWNER_PRIORITY = Duration.ofMinutes(10);

    /**
     * Error "Certaines conditions ne sont pas satisfaites", sent when the stone is used outside an arena
     */
    public static final int CONDITIONS_NOT_SATISFIED = 1;

    private final ItemService itemService;
    private final MonsterService monsterService;
    private final MonsterGroupFactory groupFactory;
    private final MonsterEnvironmentService environmentService;
    private final FightService fightService;
    private final Set<Integer> arenas;

    public SoulStoneService(ItemService itemService, MonsterService monsterService, MonsterGroupFactory groupFactory, MonsterEnvironmentService environmentService, FightService fightService) {
        this(itemService, monsterService, groupFactory, environmentService, fightService, ARENAS);
    }

    /**
     * @param arenas The maps where the full soul stones can be released
     */
    public SoulStoneService(ItemService itemService, MonsterService monsterService, MonsterGroupFactory groupFactory, MonsterEnvironmentService environmentService, FightService fightService, Set<Integer> arenas) {
        this.arenas = arenas;
        this.itemService = itemService;
        this.monsterService = monsterService;
        this.groupFactory = groupFactory;
        this.environmentService = environmentService;
        this.fightService = fightService;
    }

    /**
     * Check if the item is a full soul stone, or a spiritual gem
     * Its monsters are released into an arena when the item is used
     */
    public boolean isFullStone(Item item) {
        return item.template().id() == FULL_SOUL_STONE || item.template().type() == FULL_SOUL_STONE_TYPE;
    }

    /**
     * Create a full soul stone which contains the given monsters
     *
     * @param monsters The captured monsters
     */
    public Item fill(List<Monster> monsters) {
        return itemService.retrieve(
            FULL_SOUL_STONE,
            monsters.stream()
                .map(monster -> new ItemTemplateEffectEntry(Effect.SOUL_STONE_MONSTER, monster.gradeNumber(), monster.level(), Asserter.castNonNegative(monster.id()), ""))
                .collect(Collectors.toList())
        );
    }

    /**
     * Get the monsters captured into the full soul stone
     * The unknown monsters or grades are ignored
     */
    public List<Monster> monsters(Item stone) {
        final List<Monster> monsters = new ArrayList<>();

        for (SpecialEffect effect : stone.specials()) {
            if (effect.effect() != Effect.SOUL_STONE_MONSTER) {
                continue;
            }

            final @Nullable Monster monster = monster(effect.arguments()[2], effect.arguments()[0]);

            if (monster != null) {
                monsters.add(monster);
            }
        }

        return monsters;
    }

    /**
     * Release the group captured into the full soul stone on the current map
     * The map must be an arena, and the stone must contain at least one monster
     * Only the player can attack the group during {@link SoulStoneService#OWNER_PRIORITY}, and the group cannot be captured again
     *
     * @param player The owner of the stone
     * @param stone The full soul stone
     *
     * @return true if the group is released : the stone must be consumed
     */
    public boolean release(ExplorationPlayer player, Item stone) {
        final ExplorationMap map = player.map();

        if (player.interactions().busy()) {
            player.send(Error.cantDoOnCurrentState());
            return false;
        }

        if (map == null || !arenas.contains(map.id()) || !map.canLaunchFight()) {
            player.send(new Error(CONDITIONS_NOT_SATISFIED));
            return false;
        }

        final List<Monster> monsters = monsters(stone);

        if (monsters.isEmpty()) {
            return false;
        }

        final LivingMonsterGroupPosition position = new LivingMonsterGroupPosition(
            groupFactory,
            environmentService,
            fightService,
            new MonsterGroupData(
                -1,
                Duration.ZERO,
                monsters.size(),
                1,
                monsters.stream().map(monster -> new MonsterGroupData.Monster(monster.id(), new Interval(monster.level(), monster.level()), 1)).collect(Collectors.toList()),
                "Soul stone of " + player.player().name(),
                new Position(0, 0),
                false
            ),
            spawnCellSelector(player, map),
            true,
            false
        );

        position.spawnReleased(map, monsters, player.id(), Instant.now().plus(OWNER_PRIORITY));

        return true;
    }

    /**
     * The group is placed in front of the player if the cell is free, else on a free cell around the player
     * If there is no free cell around the player, the group is placed on a random fight place
     */
    private static SpawnCellSelector spawnCellSelector(ExplorationPlayer player, ExplorationMap map) {
        final int cell = player.cell().id();
        final List<Direction> directions = new ArrayList<>();

        directions.add(player.orientation());
        directions.addAll(Arrays.asList(Direction.restrictedDirections()));
        directions.addAll(Arrays.asList(Direction.values()));

        for (Direction direction : directions) {
            final int target = cell + direction.nextCellIncrement(map.dimensions().width());

            if (target >= 0 && target < map.size() && map.get(target).free()) {
                return new FixedCellSelector(target);
            }
        }

        return new RandomCellSelector();
    }

    private @Nullable Monster monster(int monsterId, int grade) {
        try {
            return monsterService.load(monsterId).get(grade);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
