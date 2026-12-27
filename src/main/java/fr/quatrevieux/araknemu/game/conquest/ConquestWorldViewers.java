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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.game.conquest.attack.PrismAttackService;
import fr.quatrevieux.araknemu.game.conquest.event.ConquestWorldChanged;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttacked;
import fr.quatrevieux.araknemu.game.conquest.event.TerritoryAlignmentChanged;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.network.game.out.alignment.ConquestWorldData;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Players viewing the "World" tab of the conquest panel
 *
 * The client notifies the opening (CWJ) and the closing (CWV) of the tab : while it's open,
 * the conquest state of the world is sent again on each change (alignment of a subarea, attack of a prism, gate of a village)
 */
public final class ConquestWorldViewers implements EventsSubscriber {
    private final Supplier<ConquestService> conquestService;
    private final Supplier<PrismAttackService> attackService;
    private final PlayerService playerService;
    private final Set<Integer> viewers = ConcurrentHashMap.newKeySet();

    /**
     * The services are lazy loaded, because they are created after the listeners registration
     */
    public ConquestWorldViewers(Supplier<ConquestService> conquestService, Supplier<PrismAttackService> attackService, PlayerService playerService) {
        this.conquestService = conquestService;
        this.attackService = attackService;
        this.playerService = playerService;
    }

    /**
     * The player opens the "World" tab : the state of the world is sent, and will be refreshed on changes
     */
    public void join(GamePlayer player) {
        viewers.add(player.id());
        player.send(data(player));
    }

    /**
     * The player closes the "World" tab : the world is not refreshed anymore
     */
    public void leave(GamePlayer player) {
        viewers.remove(player.id());
    }

    /**
     * Check if the player views the "World" tab
     */
    public boolean viewing(GamePlayer player) {
        return viewers.contains(player.id());
    }

    /**
     * Send the state of the world to all the online viewers
     * The disconnected viewers are removed
     */
    public void refresh() {
        if (viewers.isEmpty()) {
            return;
        }

        final Set<Integer> online = ConcurrentHashMap.newKeySet();

        for (GamePlayer player : playerService.online()) {
            if (viewers.contains(player.id())) {
                online.add(player.id());
                player.send(data(player));
            }
        }

        viewers.retainAll(online);
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new OnWorldChanged(),
            new OnTerritoryAlignmentChanged(),
            new OnPrismAttacked(),
            new OnPrismAttackFinished(),
        };
    }

    /**
     * Build the conquest state of the world for the player
     */
    public ConquestWorldData data(GamePlayer player) {
        final ConquestService service = conquestService.get();
        final Alignment alignment = player.properties().alignment().side();
        final Collection<ConquestWorldData.Zone> zones = service.conquestableSubAreas().stream()
            .map(this::zone)
            .toList()
        ;
        final Collection<ConquestWorldData.Village> villages = service.villages().stream()
            .map(village -> new ConquestWorldData.Village(village.prismRoom().area().id(), village.owner(), village.doorOpen(), village.prismRoomOpen()))
            .toList()
        ;

        return new ConquestWorldData(
            ConquestService.canConquer(alignment) ? service.owned(alignment) : 0,
            service.possible(alignment),
            zones,
            ConquestService.canConquer(alignment) ? service.ownedVillages(alignment) : 0,
            villages
        );
    }

    private ConquestWorldData.Zone zone(ExplorationSubArea subArea) {
        final Prism prism = conquestService.get().prism(subArea);
        final PrismAttackService attacks = attackService.get();

        return new ConquestWorldData.Zone(
            subArea.id(),
            subArea.alignment(),
            attacks.attack(subArea) != null,
            prism != null ? prism.position().map() : 0,
            prism == null || attacks.attackable(prism)
        );
    }

    /**
     * Refresh the viewers on an event
     * Each event has its own listener class : the listeners are registered by class
     */
    private abstract class AbstractRefreshOn<E> implements Listener<E> {
        private final Class<E> event;

        private AbstractRefreshOn(Class<E> event) {
            this.event = event;
        }

        @Override
        public final void on(E event) {
            refresh();
        }

        @Override
        public final Class<E> event() {
            return event;
        }
    }

    private final class OnWorldChanged extends AbstractRefreshOn<ConquestWorldChanged> {
        private OnWorldChanged() {
            super(ConquestWorldChanged.class);
        }
    }

    private final class OnTerritoryAlignmentChanged extends AbstractRefreshOn<TerritoryAlignmentChanged> {
        private OnTerritoryAlignmentChanged() {
            super(TerritoryAlignmentChanged.class);
        }
    }

    private final class OnPrismAttacked extends AbstractRefreshOn<PrismAttacked> {
        private OnPrismAttacked() {
            super(PrismAttacked.class);
        }
    }

    private final class OnPrismAttackFinished extends AbstractRefreshOn<PrismAttackFinished> {
        private OnPrismAttackFinished() {
            super(PrismAttackFinished.class);
        }
    }
}
