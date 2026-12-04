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

package fr.quatrevieux.araknemu.game.listener.guild;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.value.Geolocation;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackFinished;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttacked;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackerJoined;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorAttackerLeft;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderJoined;
import fr.quatrevieux.araknemu.game.guild.taxcollector.event.TaxCollectorDefenderLeft;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectors;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackMessage;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackers;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorDefenders;

import java.util.Collections;

/**
 * Send the tax collector attack notifications to the guild members
 */
public final class SendTaxCollectorAttackNotifications implements EventsSubscriber {
    private final ExplorationMapService mapService;

    public SendTaxCollectorAttackNotifications(ExplorationMapService mapService) {
        this.mapService = mapService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new OnAttacked(),
            new OnAttackFinished(),
            new OnDefenderJoined(),
            new OnDefenderLeft(),
            new OnAttackerJoined(),
            new OnAttackerLeft(),
        };
    }

    private Geolocation geolocation(GameTaxCollector taxCollector) {
        try {
            return mapService.load(taxCollector.position().map()).geolocation();
        } catch (EntityNotFoundException e) {
            return new Geolocation(0, 0);
        }
    }

    public final class OnAttacked implements Listener<TaxCollectorAttacked> {
        @Override
        public void on(TaxCollectorAttacked event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            taxCollector.guild().send(new GuildTaxCollectors(taxCollector));
            taxCollector.guild().send(TaxCollectorAttackers.add(taxCollector, event.attack().attackers()));
            taxCollector.guild().send(TaxCollectorAttackMessage.attacked(taxCollector, geolocation(taxCollector)));
        }

        @Override
        public Class<TaxCollectorAttacked> event() {
            return TaxCollectorAttacked.class;
        }
    }

    public final class OnAttackFinished implements Listener<TaxCollectorAttackFinished> {
        @Override
        public void on(TaxCollectorAttackFinished event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            if (event.survived()) {
                taxCollector.guild().send(new GuildTaxCollectors(taxCollector));
                taxCollector.guild().send(TaxCollectorAttackMessage.survived(taxCollector, geolocation(taxCollector)));
            } else {
                taxCollector.guild().send(new GuildTaxCollectorRemoved(taxCollector));
                taxCollector.guild().send(TaxCollectorAttackMessage.died(taxCollector, geolocation(taxCollector)));
            }
        }

        @Override
        public Class<TaxCollectorAttackFinished> event() {
            return TaxCollectorAttackFinished.class;
        }
    }

    public static final class OnDefenderJoined implements Listener<TaxCollectorDefenderJoined> {
        @Override
        public void on(TaxCollectorDefenderJoined event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            taxCollector.guild().send(TaxCollectorDefenders.add(taxCollector, event.player()));
        }

        @Override
        public Class<TaxCollectorDefenderJoined> event() {
            return TaxCollectorDefenderJoined.class;
        }
    }

    public static final class OnDefenderLeft implements Listener<TaxCollectorDefenderLeft> {
        @Override
        public void on(TaxCollectorDefenderLeft event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            taxCollector.guild().send(TaxCollectorDefenders.remove(taxCollector, event.player()));
        }

        @Override
        public Class<TaxCollectorDefenderLeft> event() {
            return TaxCollectorDefenderLeft.class;
        }
    }

    public static final class OnAttackerJoined implements Listener<TaxCollectorAttackerJoined> {
        @Override
        public void on(TaxCollectorAttackerJoined event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            taxCollector.guild().send(TaxCollectorAttackers.add(taxCollector, Collections.singleton(event.fighter())));
        }

        @Override
        public Class<TaxCollectorAttackerJoined> event() {
            return TaxCollectorAttackerJoined.class;
        }
    }

    public static final class OnAttackerLeft implements Listener<TaxCollectorAttackerLeft> {
        @Override
        public void on(TaxCollectorAttackerLeft event) {
            final GameTaxCollector taxCollector = event.attack().taxCollector();

            taxCollector.guild().send(TaxCollectorAttackers.remove(taxCollector, event.fighter()));
        }

        @Override
        public Class<TaxCollectorAttackerLeft> event() {
            return TaxCollectorAttackerLeft.class;
        }
    }
}
