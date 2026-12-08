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

package fr.quatrevieux.araknemu.game.exploration.interaction.mount;

import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.mountpark.GameMountPark;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildRight;
import fr.quatrevieux.araknemu.game.mountpark.ParkMountService;
import fr.quatrevieux.araknemu.network.game.out.mount.ParkMountAdded;
import fr.quatrevieux.araknemu.network.game.out.mount.ParkMountRemoved;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.mount.MountData;
import fr.quatrevieux.araknemu.network.game.out.mount.MountEquipError;
import fr.quatrevieux.araknemu.network.game.out.mount.MountEquipped;
import fr.quatrevieux.araknemu.network.game.out.mount.MountUnequipped;
import fr.quatrevieux.araknemu.network.game.out.mount.MountXpPercent;
import fr.quatrevieux.araknemu.network.game.out.mount.ShedMountAdded;
import fr.quatrevieux.araknemu.network.game.out.mount.ShedMountRemoved;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.stream.Collectors;

/**
 * The shed of a mount park : store the mounts of the player
 */
public final class MountShedDialog implements ExchangeInteraction {
    public static final char FROM_CERTIFICATE = 'C';
    public static final char TO_CERTIFICATE = 'c';
    public static final char EQUIP = 'g';
    public static final char UNEQUIP = 'p';
    public static final char FREE = 'f';

    public static final char TO_PARK = 'p';
    public static final char TO_SHED = 'g';
    public static final char FREE_IN_PARK = 'f';

    private final ExplorationPlayer player;
    private final MountService service;
    private final ParkMountService parkService;
    private final GameMountPark park;

    public MountShedDialog(ExplorationPlayer player, MountService service, ParkMountService parkService, GameMountPark park) {
        this.player = player;
        this.service = service;
        this.parkService = parkService;
        this.park = park;
    }

    @Override
    public Interaction start() {
        final String shed = service.byLocation(player.player(), Mount.LOCATION_SHED).stream()
            .map(MountData::serialize)
            .collect(Collectors.joining(";"))
        ;

        final String parkMounts = parkService.byOwner(player.player(), park.mapId()).stream()
            .map(MountData::serialize)
            .collect(Collectors.joining(";"))
        ;

        player.send(ExchangeCreated.withData(ExchangeType.MOUNT_PARK, shed + "~" + parkMounts));

        return this;
    }

    @Override
    public void stop() {
        player.send(ExchangeLeaved.accepted());
    }

    @Override
    public void leave() {
        player.interactions().remove();
        stop();
    }

    /**
     * Perform a movement of a mount
     *
     * @param action The action. Use constants of this class
     * @param id The mount id, or the certificate inventory entry id for {@link MountShedDialog#FROM_CERTIFICATE}
     *
     * @return false if the movement is not valid
     */
    public boolean move(char action, int id) {
        switch (action) {
            case FROM_CERTIFICATE:
                return fromCertificate(id);

            case TO_CERTIFICATE:
                return toCertificate(id);

            case EQUIP:
                return equip(id);

            case UNEQUIP:
                return unequip(id);

            case FREE:
                return free(id);

            default:
                return false;
        }
    }

    /**
     * Perform a movement of a mount between the shed and the park
     *
     * @param action The action. Use constants TO_PARK, TO_SHED and FREE_IN_PARK
     * @param id The mount id
     *
     * @return false if the movement is not valid
     */
    public boolean moveInPark(char action, int id) {
        if (!canUsePark()) {
            return false;
        }

        switch (action) {
            case TO_PARK:
                return toPark(id);

            case TO_SHED:
                return toShed(id);

            case FREE_IN_PARK:
                return freeInPark(id);

            default:
                return false;
        }
    }

    private boolean toPark(int mountId) {
        final GameMount mount = shedMount(mountId);
        final ExplorationMap map = player.map();

        if (mount == null || map == null || map.id() != park.mapId() || parkService.isFull(park)) {
            return false;
        }

        parkService.put(map, park, mount, player.player());
        player.send(new ShedMountRemoved(mount));
        player.send(new ParkMountAdded(mount));

        return true;
    }

    private boolean toShed(int mountId) {
        if (parkService.get(player.player(), park.mapId(), mountId) == null) {
            return false;
        }

        final GameMount mount = parkService.take(mountId);

        if (mount == null) {
            return false;
        }

        player.send(new ParkMountRemoved(mount));
        player.send(new ShedMountAdded(mount));

        return true;
    }

    private boolean freeInPark(int mountId) {
        if (parkService.get(player.player(), park.mapId(), mountId) == null) {
            return false;
        }

        final GameMount mount = parkService.take(mountId);

        if (mount == null) {
            return false;
        }

        service.delete(mount);
        player.send(new ParkMountRemoved(mount));

        return true;
    }

    /**
     * Check if the player can put or take mounts in the park
     * A guild park can only be used by the members having the right
     */
    private boolean canUsePark() {
        if (park.isPublic() || park.owner() == null) {
            return true;
        }

        final GameGuildMember member = player.player().guildMember();

        return member != null && park.ownedBy(member.guild().id()) && member.can(GuildRight.USE_MOUNT_PARK);
    }

    private boolean fromCertificate(int itemEntryId) {
        final GameMount mount = service.fromCertificate(player.player(), itemEntryId);

        if (mount == null) {
            return false;
        }

        player.send(new ShedMountAdded(mount));

        return true;
    }

    private boolean toCertificate(int mountId) {
        final GameMount mount = shedMount(mountId);

        if (mount == null) {
            return false;
        }

        service.toCertificate(player.player(), mount);
        player.send(new ShedMountRemoved(mount));

        return true;
    }

    private boolean equip(int mountId) {
        final GameMount mount = shedMount(mountId);

        if (mount == null) {
            return false;
        }

        if (!service.equip(player.player(), mount)) {
            player.send(new MountEquipError(MountEquipError.ALREADY_HAVE_ONE));
            return false;
        }

        player.send(new ShedMountRemoved(mount));
        player.send(new MountEquipped(mount));
        player.send(new MountXpPercent(mount.entity().xpPercent()));

        return true;
    }

    private boolean unequip(int mountId) {
        final GameMount equipped = player.player().mount();

        if (equipped == null || equipped.id() != mountId) {
            return false;
        }

        if (service.hasItems(equipped)) {
            player.send(new MountEquipError(MountEquipError.INVENTORY_NOT_EMPTY));
            return false;
        }

        final GameMount mount = service.unequip(player.player());

        if (mount == null) {
            return false;
        }

        player.send(new MountUnequipped());
        player.send(new ShedMountAdded(mount));

        return true;
    }

    private boolean free(int mountId) {
        final GameMount mount = shedMount(mountId);

        if (mount == null) {
            return false;
        }

        service.delete(mount);
        player.send(new ShedMountRemoved(mount));

        return true;
    }

    private @Nullable GameMount shedMount(int mountId) {
        final GameMount mount = service.find(mountId);

        if (mount == null || mount.entity().ownerId() != player.player().id() || mount.entity().location() != Mount.LOCATION_SHED) {
            return null;
        }

        return mount;
    }
}
