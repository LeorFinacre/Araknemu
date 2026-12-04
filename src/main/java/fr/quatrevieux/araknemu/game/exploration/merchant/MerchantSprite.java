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
import fr.quatrevieux.araknemu.game.world.creature.Sprite;

/**
 * Sprite of a player in merchant mode
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L630
 */
public final class MerchantSprite implements Sprite {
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
            "0" // Offline type
        ;
    }
}
