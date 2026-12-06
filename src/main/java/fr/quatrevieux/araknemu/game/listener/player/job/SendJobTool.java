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

package fr.quatrevieux.araknemu.game.listener.player.job;

import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.game.job.JobService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.event.EquipmentChanged;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.job.JobToolEquipped;

/**
 * Send the job of the tool when the weapon is changed
 */
public final class SendJobTool implements Listener<EquipmentChanged> {
    private final GamePlayer player;
    private final JobService service;

    public SendJobTool(GamePlayer player, JobService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public void on(EquipmentChanged event) {
        if (event.slot() != WeaponSlot.SLOT_ID) {
            return;
        }

        player.send(new JobToolEquipped(
            event.equiped() ? service.toolJob(player, event.entry().item().template().id()) : null
        ));
    }

    @Override
    public Class<EquipmentChanged> event() {
        return EquipmentChanged.class;
    }
}
