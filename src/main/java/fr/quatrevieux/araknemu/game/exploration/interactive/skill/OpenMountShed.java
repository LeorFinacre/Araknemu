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
import fr.quatrevieux.araknemu.game.exploration.interaction.mount.MountShedDialog;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.exploration.mountpark.MountParkService;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.mount.MountBreedingService;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.game.player.alignment.DishonorSanction;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Open the shed of a mount park
 * The shed can be opened on a public park, on a park without owner, or on a park owned by the guild of the player
 */
public final class OpenMountShed extends AbstractInstantSkill {
    public static final int ID = 175;

    private final MountParkService parkService;
    private final MountService mountService;
    private final ParkMountService parkMountService;
    private final MountBreedingService breedingService;

    public OpenMountShed(MountParkService parkService, MountService mountService, ParkMountService parkMountService, MountBreedingService breedingService) {
        this.breedingService = breedingService;
        this.parkService = parkService;
        this.mountService = mountService;
        this.parkMountService = parkMountService;
    }

    @Override
    public int id() {
        return ID;
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final GameMountPark park = parkService.get(object.map().id());

        if (park == null || player.interactions().busy() || !canAccess(park, player)) {
            return false;
        }

        // "Les hôtels de vente et les étables vous sont fermés" : fifth sanction of the dishonor
        if (player.player().properties().alignment().sanctioned(DishonorSanction.MOUNT_SHED)) {
            player.send(Error.dishonored());
            return false;
        }

        breedingService.giveBirth(player.player());
        player.interactions().start(new MountShedDialog(player, mountService, parkMountService, park));

        return true;
    }

    private static boolean canAccess(GameMountPark park, ExplorationPlayer player) {
        if (park.isPublic() || park.owner() == null) {
            return true;
        }

        final GameGuildMember member = player.player().guildMember();

        return member != null && park.ownedBy(member.guild().id());
    }
}
