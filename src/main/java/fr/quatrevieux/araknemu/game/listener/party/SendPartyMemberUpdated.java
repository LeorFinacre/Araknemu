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

package fr.quatrevieux.araknemu.game.listener.party;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.party.Party;
import fr.quatrevieux.araknemu.game.party.PartyService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.characteristic.event.CharacteristicsChanged;
import fr.quatrevieux.araknemu.game.player.characteristic.event.LifeChanged;
import fr.quatrevieux.araknemu.game.player.experience.event.PlayerLevelUp;
import fr.quatrevieux.araknemu.game.player.inventory.event.EquipmentChanged;
import fr.quatrevieux.araknemu.network.game.out.party.PartyMembers;

/**
 * Send the updated member information (life, level, characteristics, accessories) to its party
 */
public final class SendPartyMemberUpdated implements EventsSubscriber {
    private final GamePlayer player;
    private final PartyService service;

    public SendPartyMemberUpdated(GamePlayer player, PartyService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<LifeChanged>() {
                @Override
                public void on(LifeChanged event) {
                    send();
                }

                @Override
                public Class<LifeChanged> event() {
                    return LifeChanged.class;
                }
            },
            new Listener<PlayerLevelUp>() {
                @Override
                public void on(PlayerLevelUp event) {
                    send();
                }

                @Override
                public Class<PlayerLevelUp> event() {
                    return PlayerLevelUp.class;
                }
            },
            new Listener<CharacteristicsChanged>() {
                @Override
                public void on(CharacteristicsChanged event) {
                    send();
                }

                @Override
                public Class<CharacteristicsChanged> event() {
                    return CharacteristicsChanged.class;
                }
            },
            new Listener<EquipmentChanged>() {
                @Override
                public void on(EquipmentChanged event) {
                    send();
                }

                @Override
                public Class<EquipmentChanged> event() {
                    return EquipmentChanged.class;
                }
            },
        };
    }

    private void send() {
        final Party party = service.get(player);

        if (party != null) {
            party.send(PartyMembers.update(player));
        }
    }
}
