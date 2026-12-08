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

package fr.quatrevieux.araknemu.game.mountpark;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

/**
 * Sprite of a mount stored into a mount park
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L716
 */
public final class ParkMountSprite implements Sprite {
    /**
     * The default gfx of the dragoturkeys
     */
    public static final int DRAGOTURKEY_GFX = 7002;

    private final ParkMount mount;

    public ParkMountSprite(ParkMount mount) {
        this.mount = mount;
    }

    @Override
    public int id() {
        return mount.id();
    }

    @Override
    public int cell() {
        return mount.cell().id();
    }

    @Override
    public int gfxId() {
        switch (mount.mount().entity().modelId()) {
            case 75: // Skeleton dragoturkey
                return 7003;

            case 88: // Armoured dragoturkey
                return 7005;

            default:
                return DRAGOTURKEY_GFX;
        }
    }

    @Override
    public Direction orientation() {
        return mount.orientation();
    }

    @Override
    public Type type() {
        return Type.MOUNT_PARK;
    }

    @Override
    public String name() {
        return mount.mount().name();
    }

    @Override
    public String toString() {
        final GameMount gameMount = mount.mount();

        return
            cell() + ";" +
            orientation().ordinal() + ";" +
            "0;" + // Bonus
            id() + ";" +
            name() + ";" +
            type().id() + ";" +
            gfxId() + "^" + gameMount.size() + ";" +
            mount.ownerName() + ";" +
            gameMount.level() + ";" +
            gameMount.entity().modelId()
        ;
    }
}
