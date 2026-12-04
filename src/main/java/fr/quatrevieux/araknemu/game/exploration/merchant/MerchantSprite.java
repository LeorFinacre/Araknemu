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

package fr.quatrevieux.araknemu.game.exploration.merchant;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.living.entity.player.Merchant;
import fr.quatrevieux.araknemu.game.item.SuperType;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreEntry;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

import java.util.EnumSet;
import java.util.Set;

/**
 * Sprite of a player in merchant mode
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L630
 */
public final class MerchantSprite implements Sprite {
    private static final int MIXED = 0;
    private static final int EQUIPMENTS = 1;
    private static final int CONSUMABLES = 2;
    private static final int RESOURCES = 3;
    private static final Set<SuperType> EQUIPMENT_TYPES = EnumSet.of(
        SuperType.AMULET, SuperType.WEAPON, SuperType.RING, SuperType.BELT, SuperType.BOOT, SuperType.SHIELD,
        SuperType.CAPTURE_WEAPON, SuperType.HELMET, SuperType.MANTLE, SuperType.PET, SuperType.DOFUS
    );

    private final GameMerchant merchant;

    public MerchantSprite(GameMerchant merchant) {
        this.merchant = merchant;
    }

    @Override
    public int id() {
        return merchant.id();
    }

    @Override
    public int cell() {
        return merchant.entity().position().cell();
    }

    @Override
    public int gfxId() {
        return merchant.entity().gfxId();
    }

    @Override
    public Direction orientation() {
        return merchant.orientation();
    }

    @Override
    public Type type() {
        return Type.OFFLINE_CHARACTER;
    }

    @Override
    public String name() {
        return merchant.entity().name();
    }

    @Override
    public String toString() {
        final Merchant entity = merchant.entity();

        return
            cell() + ";" +
            orientation().ordinal() + ";" +
            "0;" + // Bonus
            id() + ";" +
            name() + ";" +
            type().id() + ";" +
            gfxId() + "^" + entity.size() + ";" +
            entity.colors().toHexString(";") + ";" +
            entity.accessories() + ";" +
            entity.guildName() + ";" +
            entity.guildEmblem() + ";" +
            offlineType()
        ;
    }

    /**
     * Get the bag displayed on the merchant, depending on the sold items
     * The file clips/extra/[type].swf is loaded by the client
     *
     * - 0 for mixed items (sword and log)
     * - 1 for equipments (sword)
     * - 2 for consumables (potions)
     * - 3 for resources (log)
     */
    int offlineType() {
        int type = -1;

        for (PlayerStoreEntry entry : merchant.store().entries()) {
            final int entryType = typeOf(entry.item().type().superType());

            if (type != -1 && type != entryType) {
                return MIXED;
            }

            type = entryType;
        }

        return type == -1 ? MIXED : type;
    }

    private static int typeOf(SuperType superType) {
        if (EQUIPMENT_TYPES.contains(superType)) {
            return EQUIPMENTS;
        }

        if (superType == SuperType.USABLE) {
            return CONSUMABLES;
        }

        if (superType == SuperType.RESOURCE) {
            return RESOURCES;
        }

        return MIXED;
    }
}
