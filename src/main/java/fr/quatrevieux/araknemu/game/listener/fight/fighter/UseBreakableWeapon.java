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

package fr.quatrevieux.araknemu.game.listener.fight.fighter;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.fight.event.FightFinished;
import fr.quatrevieux.araknemu.game.fight.event.FightLeaved;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.item.effect.SpecialEffect;
import fr.quatrevieux.araknemu.game.item.effect.special.BreakableItemEffect;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Decrease the durability of the breakable weapon (i.e. ethereal weapon) of the player at the end of the fight
 * The weapon is destroyed when its durability reaches 0
 *
 * The durability is decreased when the fight is finished, or when the player has left the fight with a penalty (lost)
 */
public final class UseBreakableWeapon implements EventsSubscriber {
    private final PlayerFighter fighter;
    private final ItemService service;

    public UseBreakableWeapon(PlayerFighter fighter, ItemService service) {
        this.fighter = fighter;
        this.service = service;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] { new OnFinish(), new OnLeave() };
    }

    private void use() {
        final GamePlayer player = fighter.player();
        final Optional<InventoryEntry> weapon = player.inventory().bySlot(WeaponSlot.SLOT_ID);

        if (!weapon.isPresent()) {
            return;
        }

        final InventoryEntry entry = weapon.get();

        for (SpecialEffect effect : entry.item().specials()) {
            if (effect.effect() == Effect.BREAKABLE_ITEM_POINTS) {
                decreaseDurability(player, entry, effect);
                return;
            }
        }
    }

    private void decreaseDurability(GamePlayer player, InventoryEntry entry, SpecialEffect durability) {
        final int newDurability = BreakableItemEffect.durability(durability) - 1;

        if (newDurability <= 0) {
            player.inventory().delete(entry.id());
            player.send(Error.etherealWeaponBroken());
            return;
        }

        final List<ItemTemplateEffectEntry> effects = entry.effects().stream()
            .map(effect -> effect.effect() == Effect.BREAKABLE_ITEM_POINTS ? BreakableItemEffect.withDurability(durability, newDurability) : effect)
            .collect(Collectors.toList())
        ;

        entry.replace(service.retrieve(entry.templateId(), effects));
    }

    public final class OnFinish implements Listener<FightFinished> {
        @Override
        public void on(FightFinished event) {
            use();
        }

        @Override
        public Class<FightFinished> event() {
            return FightFinished.class;
        }
    }

    public final class OnLeave implements Listener<FightLeaved> {
        @Override
        public void on(FightLeaved event) {
            // Leaving without reward means that the fight has not started, or has been cancelled
            if (event.reward().isPresent()) {
                use();
            }
        }

        @Override
        public Class<FightLeaved> event() {
            return FightLeaved.class;
        }
    }
}
