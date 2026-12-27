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

package fr.quatrevieux.araknemu.game.monster.aggression;

import fr.arakne.utils.maps.CoordinateCell;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.creature.ExplorationCreature;
import fr.quatrevieux.araknemu.game.exploration.map.cell.ExplorationMapCell;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.listener.map.monster.LaunchAggressiveMonsterFight;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the aggressive monster groups, which attack the players coming near them
 *
 * The aggression distance of a group is the highest distance of its monsters (see {@link MonsterGroup#aggressionDistance()})
 * Some players can be ignored by the aggressive monsters (e.g. for testing purpose). This state is not persisted.
 *
 * The aligned groups (like the guards of the cities or of the conquest villages) only attack the players of the enemy alignment :
 * a bontarian group attacks the brakmarians, and a brakmarian group attacks the bontarians.
 * The neutral and not aligned players are ignored by them.
 */
public final class MonsterAggressionService implements EventsSubscriber {
    private final Set<Integer> ignoredPlayers = ConcurrentHashMap.newKeySet();

    /**
     * Get the monster group which attacks the player when he is on the given cell
     * If several groups can attack the player, the nearest one is returned
     *
     * @param player The player to attack
     * @param cell The cell of the player. Should be on the player's map.
     *
     * @return The aggressive group, or null if there is none, or if the player is ignored by monsters
     */
    public @Nullable MonsterGroup aggressor(ExplorationPlayer player, ExplorationMapCell cell) {
        if (ignoredPlayers.contains(player.id())) {
            return null;
        }

        final CoordinateCell<ExplorationMapCell> coordinate = cell.coordinate();

        MonsterGroup aggressor = null;
        int aggressorDistance = Integer.MAX_VALUE;

        for (ExplorationCreature creature : cell.map().creatures()) {
            if (!(creature instanceof MonsterGroup)) {
                continue;
            }

            final MonsterGroup group = (MonsterGroup) creature;
            final int distance = coordinate.distance(group.cell());

            // A group which is not aggressive (distance 0) is ignored, even when the player is on its cell
            if (group.aggressionDistance() > 0 && distance <= group.aggressionDistance() && distance < aggressorDistance && attacks(group, player)) {
                aggressor = group;
                aggressorDistance = distance;
            }
        }

        return aggressor;
    }

    /**
     * Check if the alignment of the group allows it to attack the player
     */
    private static boolean attacks(MonsterGroup group, ExplorationPlayer player) {
        final Alignment groupAlignment = group.alignment();

        if (!isConquering(groupAlignment)) {
            return true;
        }

        final Alignment playerAlignment = player.player().properties().alignment().side();

        return isConquering(playerAlignment) && playerAlignment != groupAlignment;
    }

    private static boolean isConquering(Alignment alignment) {
        return alignment == Alignment.BONTARIAN || alignment == Alignment.BRAKMARIAN;
    }

    /**
     * Check if the player can be attacked by aggressive monsters
     */
    public boolean canBeAttacked(GamePlayer player) {
        return !ignoredPlayers.contains(player.id());
    }

    /**
     * Define if the player can be attacked by aggressive monsters
     *
     * @param player The player
     * @param value true to allow aggressions, false to ignore the player
     */
    public void setCanBeAttacked(GamePlayer player, boolean value) {
        if (value) {
            ignoredPlayers.remove(player.id());
        } else {
            ignoredPlayers.add(player.id());
        }
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    event.map().dispatcher().add(new LaunchAggressiveMonsterFight(MonsterAggressionService.this));
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
        };
    }
}
