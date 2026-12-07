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

package fr.quatrevieux.araknemu.game.exploration.interactive.skill;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.house.GameHouse;
import fr.quatrevieux.araknemu.game.exploration.house.GuildHouseRight;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.exploration.house.HouseService;
import fr.quatrevieux.araknemu.game.exploration.interaction.house.HouseCodeDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;

/**
 * Enter a house
 * The house code is asked if the house is locked, unless the player is the owner
 */
public final class EnterHouse extends AbstractInstantSkill {
    public static final int SKILL_ID = 84;

    private final HouseService service;

    public EnterHouse(HouseService service) {
        this.service = service;
    }

    @Override
    public int id() {
        return SKILL_ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameHouse house = service.byDoor(object.map().id(), object.cell().id());

        if (house == null || player.interactions().busy()) {
            return false;
        }

        final int accountId = player.account().id();
        final GameGuildMember member = player.player().guildMember();

        if (house.forbidden(accountId, member, GuildHouseRight.FORBID_DOOR_OTHERS)) {
            return false;
        }

        if (!house.locked() || house.freeAccess(accountId, member, GuildHouseRight.ALLOW_DOOR_GUILD)) {
            return service.enter(player, house);
        }

        player.interactions().start(new HouseCodeDialog(player, house, service, HouseCodeDialog.Mode.UNLOCK));

        return true;
    }
}
