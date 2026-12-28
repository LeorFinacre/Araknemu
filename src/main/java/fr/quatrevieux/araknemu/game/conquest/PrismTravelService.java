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

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.interaction.waypoint.PrismDialog;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.waypoint.GameWaypoint;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import fr.quatrevieux.araknemu.network.game.out.waypoint.PrismList;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Travel between the prisms of the player alignment
 *
 * - With the prism dialog (action "use prism" on a prism of the player alignment), for the price of a zaap
 * - With the prismatic recall potion, to the nearest prism of the player alignment
 * - With a village potion, to the heart of a conquest village owned by the player alignment
 *
 * The PvP mode must be enabled, and the player must not have dishonour points.
 * The prisms under attack cannot be used as destination.
 */
public final class PrismTravelService {
    /**
     * The prismatic recall potion : teleport to the nearest allied prism
     */
    public static final int RECALL_POTION = 9039;

    /**
     * The village potions, by item template id : teleport to the heart of the village, if it's owned by the player alignment
     * The value is the village id (i.e. the subarea of its prism room)
     */
    private static final Map<Integer, Integer> VILLAGE_POTIONS = Map.of(
        7426, 121, // Feudala
        7427, 120, // Aerdala
        7428, 123, // Terrdala
        7429, 122, // Akwadala
        7430, 81,  // Village des Brigandins
        7431, 63,  // Territoire des Dopeuls
        9036, 477  // Village des Zoths
    );

    private final ConquestService conquestService;
    private final AreaService areaService;
    private final ExplorationMapService mapService;

    public PrismTravelService(ConquestService conquestService, AreaService areaService, ExplorationMapService mapService) {
        this.conquestService = conquestService;
        this.areaService = areaService;
        this.mapService = mapService;
    }

    /**
     * Open the prism dialog
     * An error is sent if the player cannot use the prisms
     *
     * @param player The player. Must not be busy.
     * @param prism The used prism. Must be of the player alignment.
     */
    public void open(ExplorationPlayer player, GamePrism prism) {
        final PlayerAlignment alignment = player.player().properties().alignment();

        if (alignment.side() != prism.alignment() || player.interactions().busy()) {
            return;
        }

        if (!alignment.pvpEnabled()) {
            player.send(Error.prismTravelRequiresWings());
            return;
        }

        if (alignment.sanctioned(DishonorSanction.PRISM)) {
            player.send(Error.prismCantAccess());
            return;
        }

        player.interactions().start(new PrismDialog(player, prism, this));
    }

    /**
     * Get all the destinations of the prism dialog
     *
     * @param player The player
     * @param from The used prism
     *
     * @return The destinations, indexed by the map of the prism
     */
    public Map<Integer, PrismList.Destination> destinations(ExplorationPlayer player, GamePrism from) {
        final Geolocation source = geolocation(from);
        final Map<Integer, PrismList.Destination> destinations = new LinkedHashMap<>();

        for (GamePrism prism : prisms(player)) {
            final int mapId = prism.position().map();

            destinations.put(mapId, new PrismList.Destination(
                mapId == from.position().map() ? 0 : cost(source, geolocation(prism)),
                attackNear(prism)
            ));
        }

        return destinations;
    }

    /**
     * Travel to the prism of the map, from the used prism
     *
     * @param player The traveler
     * @param from The used prism
     * @param mapId The map of the destination prism
     *
     * @return true on success. On failure, an error is sent to the player.
     */
    public boolean travel(ExplorationPlayer player, GamePrism from, int mapId) {
        final GamePrism target = prisms(player).stream()
            .filter(prism -> prism.position().map() == mapId)
            .findFirst()
            .orElse(null)
        ;

        final ExplorationSubArea targetSubArea = target != null ? subArea(target) : null;

        if (target == null || targetSubArea == null || targetSubArea.attacked()) {
            player.send(Error.prismCantAccess());
            return false;
        }

        final long cost = mapId == from.position().map() ? 0 : cost(geolocation(from), geolocation(target));

        if (cost > player.inventory().kamas()) {
            player.send(Error.prismCantAccess());
            return false;
        }

        if (cost > 0) {
            player.inventory().removeKamas(cost);
        }

        return teleport(player, target.position());
    }

    /**
     * Teleport to the nearest prism of the player alignment, which is not attacked (prismatic recall potion)
     *
     * @return true on success, so the potion must be consumed. On failure, an error is sent to the player.
     */
    public boolean recall(ExplorationPlayer player) {
        final ExplorationMap map = player.map();
        final PlayerAlignment alignment = player.player().properties().alignment();

        if (map == null || !ConquestService.canConquer(alignment.side()) || alignment.sanctioned(DishonorSanction.PRISM)) {
            player.send(Error.prismCantAccess());
            return false;
        }

        final Geolocation source = map.geolocation();
        final GamePrism nearest = prisms(player).stream()
            .filter(prism -> {
                final ExplorationSubArea subArea = subArea(prism);

                return subArea != null && !subArea.attacked();
            })
            .min(Comparator.comparingLong(prism -> distance(source, geolocation(prism))))
            .orElse(null)
        ;

        if (nearest == null) {
            player.send(Error.prismCantAccess());
            return false;
        }

        return teleport(player, nearest.position());
    }

    /**
     * Check if the item is a village potion
     *
     * @param itemTemplateId The item template id
     */
    public static boolean isVillagePotion(int itemTemplateId) {
        return VILLAGE_POTIONS.containsKey(itemTemplateId);
    }

    /**
     * Teleport to the heart of a conquest village with its potion
     * The village must be owned by the player alignment, and not be attacked
     *
     * @param player The player
     * @param itemTemplateId The used potion. Must be a village potion.
     *
     * @return true on success, so the potion must be consumed. On failure, an error is sent to the player.
     *
     * @see PrismTravelService#isVillagePotion(int)
     */
    public boolean villageRecall(ExplorationPlayer player, int itemTemplateId) {
        final Integer villageId = VILLAGE_POTIONS.get(itemTemplateId);
        final Alignment side = player.player().properties().alignment().side();
        final Village village = conquestService.villages().stream()
            .filter(other -> villageId != null && other.id() == villageId)
            .findFirst()
            .orElse(null)
        ;

        if (village == null || village.owner() != side || !ConquestService.canConquer(side) || village.attacked()) {
            player.send(Error.prismCantAccess());
            return false;
        }

        return teleport(player, village.entity().prismPosition());
    }

    @SuppressWarnings("argument") // The prism cell is valid on its map
    private boolean teleport(ExplorationPlayer player, Position position) {
        final ExplorationMap map;

        try {
            map = mapService.load(position.map());
        } catch (EntityNotFoundException e) {
            player.send(Error.prismCantAccess());
            return false;
        }

        new TeleportationTarget(map, position.cell()).ensureCellWalkable().apply(player);

        return true;
    }

    /**
     * All the prisms of the player alignment
     */
    private List<GamePrism> prisms(ExplorationPlayer player) {
        final List<GamePrism> prisms = new ArrayList<>();

        for (ExplorationSubArea subArea : conquestService.conquestableSubAreas()) {
            final GamePrism prism = conquestService.gamePrism(subArea);

            if (prism != null && prism.alignment() == player.player().properties().alignment().side()) {
                prisms.add(prism);
            }
        }

        return prisms;
    }

    /**
     * Is the prism, or a prism of a neighbour subarea, under attack ?
     */
    private boolean attackNear(GamePrism prism) {
        final ExplorationSubArea subArea = subArea(prism);

        if (subArea == null) {
            return false;
        }

        if (subArea.attacked()) {
            return true;
        }

        for (int neighbourId : subArea.neighbours()) {
            try {
                if (areaService.get(neighbourId).attacked()) {
                    return true;
                }
            } catch (EntityNotFoundException e) {
                // Ignore unknown subareas
            }
        }

        return false;
    }

    private @Nullable ExplorationSubArea subArea(GamePrism prism) {
        try {
            return areaService.get(prism.entity().subAreaId());
        } catch (EntityNotFoundException e) {
            return null;
        }
    }

    private Geolocation geolocation(GamePrism prism) {
        try {
            return mapService.load(prism.position().map()).geolocation();
        } catch (EntityNotFoundException e) {
            return new Geolocation(0, 0);
        }
    }

    private static @NonNegative long cost(Geolocation from, Geolocation to) {
        return (long) GameWaypoint.ZAAP_COST_PER_MAP * Math.max(0, distance(from, to) - 1);
    }

    private static int distance(Geolocation from, Geolocation to) {
        return Math.abs(from.x() - to.x()) + Math.abs(from.y() - to.y());
    }
}
