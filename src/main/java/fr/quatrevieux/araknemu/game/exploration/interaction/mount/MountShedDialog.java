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

    private final ExplorationPlayer player;
    private final MountService service;

    public MountShedDialog(ExplorationPlayer player, MountService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    public Interaction start() {
        final String shed = service.byLocation(player.player(), Mount.LOCATION_SHED).stream()
            .map(MountData::serialize)
            .collect(Collectors.joining(";"))
        ;

        player.send(ExchangeCreated.withData(ExchangeType.MOUNT_PARK, shed + "~"));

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
