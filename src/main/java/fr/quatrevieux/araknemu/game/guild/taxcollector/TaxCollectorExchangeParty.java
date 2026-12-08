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

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeParty;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.world.creature.Creature;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.exchange.StorageList;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageKamas;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageMovementError;
import fr.quatrevieux.araknemu.network.game.out.exchange.movement.storage.StorageObject;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildTaxCollectorRemoved;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorMessage;
import fr.quatrevieux.araknemu.util.Asserter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Harvest of a tax collector by a guild member
 * The member can only take items and kamas. When the exchange is left,
 * the experience is given to the guild and the tax collector is removed
 */
public final class TaxCollectorExchangeParty implements ExchangeParty {
    private final ExplorationPlayer player;
    private final GameTaxCollector taxCollector;
    private final TaxCollectorService service;

    /**
     * Taken items quantity, indexed by item template id
     */
    private final Map<Integer, Integer> takenItems = new LinkedHashMap<>();
    private boolean started = false;
    private boolean finished = false;

    public TaxCollectorExchangeParty(ExplorationPlayer player, GameTaxCollector taxCollector, TaxCollectorService service) {
        this.player = player;
        this.taxCollector = taxCollector;
        this.service = service;
    }

    @Override
    public ExchangeType type() {
        return ExchangeType.COLLECTOR;
    }

    @Override
    public Creature actor() {
        return player;
    }

    @Override
    public Creature target() {
        return taxCollector;
    }

    @Override
    public ExchangeInteraction dialog() {
        return new ExchangeDialog(this);
    }

    @Override
    public void initialize() {
        final GameGuildMember member = player.player().guildMember();

        if (member == null) {
            throw new GuildException(GuildException.Reason.NOT_A_MEMBER);
        }

        service.startHarvest(member, taxCollector);
        started = true;

        send(new StorageList(taxCollector.items(), taxCollector.kamas()));
    }

    @Override
    public void leave() {
        player.interactions().remove();
        send(ExchangeLeaved.accepted());

        if (!started || finished) {
            return;
        }

        finished = true;

        final ExplorationMap map = taxCollector.map();
        final long experience = service.finishHarvest(taxCollector);

        if (experience < 0) {
            return;
        }

        final GameGuild guild = taxCollector.guild();

        guild.send(new GuildTaxCollectorRemoved(taxCollector));

        if (map != null) {
            guild.send(TaxCollectorMessage.harvested(taxCollector, map.geolocation(), player.player().name(), experience, takenItems));
        }
    }

    @Override
    public void toggleAccept() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void kamas(long quantity) {
        // Kamas can only be taken from the tax collector
        if (quantity >= 0 || finished) {
            send(new StorageMovementError());
            return;
        }

        final long taken = service.takeKamas(taxCollector, Asserter.castPositive(-quantity));

        if (taken > 0) {
            player.inventory().addKamas(Asserter.castPositive(taken));
        }

        send(new StorageKamas(taxCollector.kamas()));
    }

    @Override
    public void item(int itemEntryId, int quantity) {
        final TaxCollectorEntry entry = taxCollector.item(itemEntryId);

        // Items can only be taken from the tax collector
        if (quantity >= 0 || finished || entry == null) {
            send(new StorageMovementError());
            return;
        }

        final int taken = service.takeItem(taxCollector, entry, Asserter.castPositive(-quantity));

        if (taken > 0) {
            player.inventory().add(entry.item(), Asserter.castPositive(taken));
            takenItems.merge(entry.templateId(), taken, Integer::sum);
        }

        send(new StorageObject(entry));
    }

    @Override
    public void send(Object packet) {
        player.send(packet);
    }
}
