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
import fr.quatrevieux.araknemu.core.event.Dispatcher;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.game.conquest.event.ConquestWorldChanged;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.event.ExplorationPlayerCreated;
import fr.quatrevieux.araknemu.game.exploration.event.MapJoined;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.move.TeleportationTarget;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.exploration.map.event.MapLoaded;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.info.Pvp;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Handle the attacks of the conquest villages
 *
 * 1. The gate opens when the players of the enemy alignment win a fight against the guards of the gate map
 * 2. When the gate closes, the prism room opens for half of the gate duration : the heart can be attacked
 * 3. When the prism room closes, the alignment which has destroyed the heart becomes the owner of the village
 *    one minute later. If the heart is still fighting, the result of the fight decides.
 *
 * A neutral village has no heart : the alignment which has opened the gate takes it.
 */
public final class VillageAttackService implements EventsSubscriber {
    /**
     * Delay between the closing of the prism room and the change of owner
     */
    public static final Duration OWNER_CHANGE_DELAY = Duration.ofMinutes(1);

    /**
     * "Vous avez été expulsé du village suite à sa capture par vos ennemis."
     */
    public static final int EXPELLED_MESSAGE = 186;

    /**
     * "Suite à la capture du village par vos ennemis, vous en serez expulsé à la fin du combat."
     */
    public static final int EXPELLED_AFTER_FIGHT_MESSAGE = 187;

    private final ConquestService conquestService;
    private final PlayerService playerService;
    private final ExplorationMapService mapService;
    private final ScheduledExecutorService executor;
    private final Dispatcher dispatcher;

    /**
     * Players of the enemy alignments which were fighting into a village during its capture
     * They are expelled from the village when they join a map at the end of the fight
     */
    private final Set<Integer> expelledAfterFight = ConcurrentHashMap.newKeySet();

    public VillageAttackService(ConquestService conquestService, PlayerService playerService, ExplorationMapService mapService, ScheduledExecutorService executor, Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.conquestService = conquestService;
        this.playerService = playerService;
        this.mapService = mapService;
        this.executor = executor;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<ExplorationPlayerCreated>() {
                @Override
                public void on(ExplorationPlayerCreated event) {
                    event.player().dispatcher().add(new ExpelAfterFight(event.player()));
                }

                @Override
                public Class<ExplorationPlayerCreated> event() {
                    return ExplorationPlayerCreated.class;
                }
            },
            new Listener<MapLoaded>() {
                @Override
                public void on(MapLoaded event) {
                    // Display the hearts of the villages
                    for (Village village : conquestService.villages()) {
                        final GamePrism heart = village.heart();

                        if (heart != null && heart.position().map() == event.map().id()) {
                            heart.join(event.map());
                        }
                    }
                }

                @Override
                public Class<MapLoaded> event() {
                    return MapLoaded.class;
                }
            },
            new Listener<PrismAttackFinished>() {
                @Override
                public void on(PrismAttackFinished event) {
                    final Village village = event.attack().prism().village();

                    if (village != null) {
                        heartFightFinished(village, event.survived());
                    }
                }

                @Override
                public Class<PrismAttackFinished> event() {
                    return PrismAttackFinished.class;
                }
            },
        };
    }

    /**
     * Get the village whose gate is on the given map
     *
     * @return The village, or null if the map is not the gate of a village
     */
    public @Nullable Village byGateMap(int mapId) {
        for (Village village : conquestService.villages()) {
            if (village.entity().gateMap() == mapId) {
                return village;
            }
        }

        return null;
    }

    /**
     * The player has won a fight against the guards of a gate map : open the gate if the player can attack the village
     *
     * @param player The winner
     * @param mapId The map of the fight
     *
     * @return true if the gate is opened
     */
    public boolean guardsDefeated(GamePlayer player, int mapId) {
        final Village village = byGateMap(mapId);

        if (village == null) {
            return false;
        }

        final PlayerAlignment alignment = player.properties().alignment();

        if (!ConquestService.canConquer(alignment.side()) || alignment.side() == village.owner() || !alignment.pvpEnabled()) {
            return false;
        }

        return openDoor(village, alignment.side());
    }

    /**
     * Open the gate of the village, and start the attack
     *
     * @param village The attacked village
     * @param attacker The alignment of the attackers
     *
     * @return false if the village is already attacked
     */
    public synchronized boolean openDoor(Village village, Alignment attacker) {
        if (village.attacked() || !ConquestService.canConquer(attacker) || attacker == village.owner()) {
            return false;
        }

        village.startAttack(attacker);
        dispatcher.dispatch(new ConquestWorldChanged());

        final int area = area(village);

        sendToAlignment(village.owner(), Pvp.villageAttacked(area));
        sendToAlignment(attacker, Pvp.villageAttackedByAllies(area));

        schedule(() -> openPrismRoom(village), village.entity().doorDuration());

        return true;
    }

    /**
     * The gate is closed : the prism room opens for half of the gate duration
     */
    synchronized void openPrismRoom(Village village) {
        if (!village.doorOpen()) {
            return;
        }

        village.openPrismRoom();
        dispatcher.dispatch(new ConquestWorldChanged());

        final int area = area(village);
        final Alignment attacker = village.attacker();

        sendToAlignment(village.owner(), Pvp.villageHeartOpenToEnemies(area));

        if (attacker != null) {
            sendToAlignment(attacker, Pvp.villageHeartOpenedByAllies(area));
        }

        schedule(() -> closePrismRoom(village), village.entity().doorDuration().dividedBy(2));
    }

    /**
     * The prism room is closed : the owner changes if the heart has been destroyed
     * If the heart is still fighting, the end of the fight decides
     */
    synchronized void closePrismRoom(Village village) {
        if (!village.prismRoomOpen()) {
            return;
        }

        village.closePrismRoom();
        dispatcher.dispatch(new ConquestWorldChanged());

        // A neutral village has no heart : the attackers take it
        final Alignment attacker = village.attacker();

        if (village.heart() == null && attacker != null) {
            village.setConqueror(attacker);
        }

        if (village.conqueror() != null) {
            conquered(village);
        } else if (!village.prismRoom().attacked()) {
            village.stopAttack();
        }
    }

    /**
     * Change the owner of the village, and expel the players of the other alignments
     */
    synchronized void changeOwner(Village village) {
        final Alignment conqueror = village.conqueror();

        village.stopAttack();
        dispatcher.dispatch(new ConquestWorldChanged());

        if (conqueror == null) {
            return;
        }

        conquestService.changeVillageOwner(village, conqueror);

        playerService.filter(player -> player.isExploring() && player.properties().alignment().side() != conqueror).forEach(player -> {
            final ExplorationPlayer exploration = player.exploration();
            final ExplorationMap map = exploration.map();

            if (map != null && village.subAreas().contains(map.subArea())) {
                expel(exploration);
            }
        });

        playerService.filter(player -> player.isFighting() && player.properties().alignment().side() != conqueror).forEach(player -> {
            final ExplorationSubArea subArea = subAreaOfFight(player);

            if (subArea != null && village.subAreas().contains(subArea)) {
                player.send(new Information(EXPELLED_AFTER_FIGHT_MESSAGE));
                expelledAfterFight.add(player.id());
            }
        });
    }

    private synchronized void heartFightFinished(Village village, boolean survived) {
        final Alignment attacker = village.attacker();

        if (!survived && attacker != null && village.attacked()) {
            village.setConqueror(attacker);
        }

        // The prism room is already closed : the fight decides
        if (village.attacked() && !village.doorOpen() && !village.prismRoomOpen()) {
            if (village.conqueror() != null) {
                conquered(village);
            } else {
                village.stopAttack();
            }
        }
    }

    private void conquered(Village village) {
        final Alignment conqueror = village.conqueror();

        if (conqueror != null) {
            sendToAlignment(conqueror, Pvp.villageHeartClosed(area(village)));
        }

        schedule(() -> changeOwner(village), OWNER_CHANGE_DELAY);
    }

    private void expel(ExplorationPlayer player) {
        final Position saved = player.player().savedPosition();

        try {
            new TeleportationTarget(mapService.load(saved.map()), saved.cell()).ensureCellWalkable().apply(player);
            player.send(new Information(EXPELLED_MESSAGE));
        } catch (EntityNotFoundException e) {
            // The save position is not valid : the player stays here
        }
    }

    private @Nullable ExplorationSubArea subAreaOfFight(GamePlayer player) {
        try {
            return mapService.load(player.fighter().fight().map().id()).subArea();
        } catch (EntityNotFoundException e) {
            return null;
        }
    }

    private void schedule(Runnable task, Duration delay) {
        executor.schedule(task, delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    private void sendToAlignment(Alignment alignment, Object packet) {
        playerService.filter(player -> player.properties().alignment().side() == alignment).forEach(player -> player.send(packet));
    }

    private static int area(Village village) {
        return village.prismRoom().area().id();
    }

    /**
     * Expel the player from the captured village when it joins a map after its fight
     */
    private final class ExpelAfterFight implements Listener<MapJoined> {
        private final ExplorationPlayer player;

        private ExpelAfterFight(ExplorationPlayer player) {
            this.player = player;
        }

        @Override
        public void on(MapJoined event) {
            if (!expelledAfterFight.remove(player.id())) {
                return;
            }

            final Village village = conquestService.village(event.map().subArea());

            // The player has left the village, or it has been taken back by its alignment
            if (village == null || village.owner() == player.player().properties().alignment().side()) {
                return;
            }

            // Teleport after the end of the map join
            executor.execute(() -> expel(player));
        }

        @Override
        public Class<MapJoined> event() {
            return MapJoined.class;
        }
    }
}
