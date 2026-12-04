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

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.store.PlayerStoreService;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MerchantSpriteTest extends GameBaseCase {
    @Test
    void values() throws Exception {
        dataSet.pushItemTemplates();
        ExplorationPlayer player = explorationPlayer();
        container.get(PlayerStoreService.class).load(player.id()).add(container.get(ItemService.class).create(40), 5, 100);
        container.get(MerchantService.class).start(player);

        GameMerchant merchant = container.get(MerchantService.class).get(player.id());
        MerchantSprite sprite = new MerchantSprite(merchant);

        assertEquals(merchant.id(), sprite.id());
        assertEquals(279, sprite.cell());
        assertEquals(player.player().spriteInfo().gfxId(), sprite.gfxId());
        assertEquals(player.orientation(), sprite.orientation());
        assertEquals(Sprite.Type.OFFLINE_CHARACTER, sprite.type());
        assertEquals("Bob", sprite.name());
        assertEquals("279;1;0;" + merchant.id() + ";Bob;-5;" + sprite.gfxId() + "^100x100;7b;1c8;315;,,,,;;;0", sprite.toString());
    }
}
