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

package fr.quatrevieux.araknemu.game.quest;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Souls of monsters brought to a npc, for the "bring soul" objectives (like the quest "L'éternelle moisson")
 *
 * The souls are taken from the full soul stones of the player inventory : only the required monsters are removed from the stones,
 * and a stone is destroyed when it becomes empty
 */
public final class QuestSouls {
    /**
     * The perfect soul stone required to capture the soul of the giant Kralamoure
     */
    public static final int GARGANTUAN_STONE = 9718;

    /**
     * The monster "Kralamoure Géant"
     */
    public static final int GIANT_KRALAMOURE = 423;

    /**
     * The quest item "Ame du Kralamoure", brought to Otomaï at the end of the quest "L'éternelle moisson"
     */
    public static final int KRALAMOURE_SOUL = 9720;

    private final ItemService itemService;

    public QuestSouls(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Count the souls of a monster stored into the full soul stones of the player
     *
     * @param player The player
     * @param monsterId The monster template id
     */
    public int count(GamePlayer player, int monsterId) {
        int count = 0;

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == SoulStoneService.FULL_SOUL_STONE && entry.isDefaultPosition()) {
                count += souls(entry.effects(), monsterId) * entry.quantity();
            }
        }

        return count;
    }

    /**
     * Take the souls of a monster from the full soul stones of the player
     *
     * @param player The player
     * @param monsterId The monster template id
     * @param quantity Number of souls to take
     */
    public void take(GamePlayer player, int monsterId, int quantity) {
        final List<InventoryEntry> stones = new ArrayList<>();

        for (InventoryEntry entry : player.inventory()) {
            if (entry.templateId() == SoulStoneService.FULL_SOUL_STONE && entry.isDefaultPosition() && souls(entry.effects(), monsterId) > 0) {
                stones.add(entry);
            }
        }

        int remaining = quantity;

        for (InventoryEntry stone : stones) {
            while (remaining > 0 && souls(stone.effects(), monsterId) > 0) {
                --remaining;

                if (takeFromStone(player, stone, monsterId)) {
                    break;
                }
            }

            if (remaining <= 0) {
                return;
            }
        }
    }

    /**
     * Capture the soul of the giant Kralamoure at the end of a won fight
     * The player must have equipped the gargantuan perfect soul stone, which is replaced by the soul.
     * The capture spell is not required, and the player may have died during the fight.
     *
     * @param player The winner
     * @param monsters The defeated monsters
     *
     * @return true if the soul is captured
     */
    public boolean captureKralamoure(GamePlayer player, Collection<Integer> monsters) {
        if (!monsters.contains(GIANT_KRALAMOURE)) {
            return false;
        }

        final Optional<InventoryEntry> stone = player.inventory().bySlot(WeaponSlot.SLOT_ID);

        if (!stone.isPresent() || stone.get().templateId() != GARGANTUAN_STONE) {
            return false;
        }

        stone.get().remove(1);
        player.inventory().add(itemService.create(KRALAMOURE_SOUL));

        return true;
    }

    /**
     * Remove one soul of the monster from one stone of the entry
     * The entry must contain at least one soul of the monster
     *
     * @return true if the entry has been deleted (i.e. its last stone became empty)
     */
    private boolean takeFromStone(GamePlayer player, InventoryEntry stone, int monsterId) {
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();
        boolean taken = false;

        for (ItemTemplateEffectEntry effect : stone.effects()) {
            if (!taken && isSoul(effect, monsterId)) {
                taken = true;
            } else {
                effects.add(effect);
            }
        }

        final boolean empty = effects.stream().noneMatch(effect -> effect.effect() == Effect.SOUL_STONE_MONSTER);

        if (stone.quantity() > 1) {
            stone.remove(1);

            if (!empty) {
                player.inventory().add(itemService.retrieve(SoulStoneService.FULL_SOUL_STONE, effects));
            }

            return false;
        }

        if (empty) {
            stone.remove(1);

            return true;
        }

        stone.replace(itemService.retrieve(SoulStoneService.FULL_SOUL_STONE, effects));

        return false;
    }

    private static int souls(List<ItemTemplateEffectEntry> effects, int monsterId) {
        int count = 0;

        for (ItemTemplateEffectEntry effect : effects) {
            if (isSoul(effect, monsterId)) {
                ++count;
            }
        }

        return count;
    }

    /**
     * The monster id is the third argument of the soul effect
     */
    private static boolean isSoul(ItemTemplateEffectEntry effect, int monsterId) {
        return effect.effect() == Effect.SOUL_STONE_MONSTER && effect.special() == monsterId;
    }
}
