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

package fr.quatrevieux.araknemu.game.listener.player.incarnation;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.incarnation.Incarnation;
import fr.quatrevieux.araknemu.game.player.incarnation.IncarnationService;
import fr.quatrevieux.araknemu.game.player.inventory.event.EquipmentChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;

/**
 * Transform the player when an incarnation weapon is equipped, or restore it when the weapon is unequipped :
 * send the new spell list, and replace the sprite on the map
 * The player riding its mount is dismounted when the weapon is equipped
 */
public final class SendIncarnationChanged implements Listener<EquipmentChanged> {
    private final GamePlayer player;
    private final IncarnationService service;

    public SendIncarnationChanged(GamePlayer player, IncarnationService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(EquipmentChanged event) {
        if (event.slot() != WeaponSlot.SLOT_ID || !Incarnation.byWeapon(event.entry().templateId()).isPresent()) {
            return;
        }

        player.send(service.spellListPacket(player));

        // The sprite is replaced by the dismount
        if (service.dismount(player)) {
            return;
        }

        if (player.isExploring()) {
            final ExplorationPlayer exploration = player.exploration();
            final ExplorationMap map = exploration.map();

            if (map != null) {
                map.send(new ReplaceSprite(exploration.sprite()));
            }
        }
    }

    @Override
    public Class<EquipmentChanged> event() {
        return EquipmentChanged.class;
    }
}
