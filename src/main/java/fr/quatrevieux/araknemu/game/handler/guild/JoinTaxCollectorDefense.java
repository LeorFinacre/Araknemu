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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.taxcollector.GameTaxCollector;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackService;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorService;
import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.guild.JoinTaxCollectorDefenseRequest;
import fr.quatrevieux.araknemu.network.game.out.guild.TaxCollectorAttackError;

/**
 * Register the player as defender of an attacked tax collector
 */
public final class JoinTaxCollectorDefense extends AbstractPlayingPacketHandler<JoinTaxCollectorDefenseRequest> {
    private final TaxCollectorService taxCollectorService;
    private final TaxCollectorAttackService attackService;

    public JoinTaxCollectorDefense(TaxCollectorService taxCollectorService, TaxCollectorAttackService attackService) {
        this.taxCollectorService = taxCollectorService;
        this.attackService = attackService;
    }

    @Override
    public void handle(GameSession session, GamePlayer player, JoinTaxCollectorDefenseRequest packet) {
        final GameTaxCollector taxCollector = taxCollectorService.get(packet.taxCollectorId());

        if (taxCollector == null) {
            player.send(TaxCollectorAttackError.fromReason(GuildException.Reason.TAX_COLLECTOR_NOT_ATTACKED));
            return;
        }

        try {
            attackService.defend(player, taxCollector);
        } catch (GuildException e) {
            player.send(TaxCollectorAttackError.fromReason(e.reason()));
        }
    }

    @Override
    public Class<JoinTaxCollectorDefenseRequest> packet() {
        return JoinTaxCollectorDefenseRequest.class;
    }
}
