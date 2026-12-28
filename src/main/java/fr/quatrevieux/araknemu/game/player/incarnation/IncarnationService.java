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

package fr.quatrevieux.araknemu.game.player.incarnation;

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.listener.player.incarnation.SendIncarnationChanged;
import fr.quatrevieux.araknemu.game.listener.player.incarnation.SendIncarnationSpells;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.game.spell.SpellService;
import org.checkerframework.checker.index.qual.NonNegative;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Handle the incarnations : the spells and the experience of the incarnation weapons
 *
 * @see Incarnation
 */
public final class IncarnationService implements EventsSubscriber {
    private final SpellService spellService;
    private final ItemService itemService;
    private final Supplier<MountService> mountService;
    private final Map<String, IncarnationSpellList> spellLists = new ConcurrentHashMap<>();

    /**
     * @param spellService The spells of the incarnations
     * @param itemService For update the experience of the weapons
     * @param mountService For dismount the player who equips an incarnation weapon
     */
    public IncarnationService(SpellService spellService, ItemService itemService, Supplier<MountService> mountService) {
        this.spellService = spellService;
        this.itemService = itemService;
        this.mountService = mountService;
    }

    @Override
    public Listener[] listeners() {
        return new Listener[] {
            new Listener<PlayerLoaded>() {
                @Override
                public void on(PlayerLoaded event) {
                    event.player().dispatcher().add(new SendIncarnationSpells(event.player(), IncarnationService.this));
                    event.player().dispatcher().add(new SendIncarnationChanged(event.player(), IncarnationService.this));
                }

                @Override
                public Class<PlayerLoaded> event() {
                    return PlayerLoaded.class;
                }
            },
        };
    }

    /**
     * Dismount the player who is transformed by an incarnation : the incarnation cannot ride
     *
     * @return true if the player has been dismounted
     */
    public boolean dismount(GamePlayer player) {
        if (!player.riding() || !Incarnation.equipped(player.inventory()).isPresent()) {
            return false;
        }

        return mountService.get().ride(player, false);
    }

    /**
     * Get the spells of the incarnation of the player, if it is transformed
     */
    public Optional<IncarnationSpellList> spells(GamePlayer player) {
        return player.inventory().bySlot(WeaponSlot.SLOT_ID).flatMap(weapon -> Incarnation.byWeapon(weapon.templateId())
            .map(incarnation -> {
                final int spellLevel = Incarnation.spellLevel(Incarnation.level(weapon.item()));

                return spellLists.computeIfAbsent(
                    incarnation.weapon() + ":" + spellLevel,
                    key -> new IncarnationSpellList(incarnation, spellLevel, spellService)
                );
            })
        );
    }

    /**
     * Get the spells usable by the player in fight
     * The list follows the equipped weapon : the spells of the incarnation while transformed, the spell book otherwise
     */
    public SpellList fighterSpells(GamePlayer player) {
        return new SpellList() {
            @Override
            public Spell get(int spellId) {
                return current().get(spellId);
            }

            @Override
            public boolean has(int spellId) {
                return current().has(spellId);
            }

            @Override
            public Iterator<Spell> iterator() {
                return current().iterator();
            }

            private SpellList current() {
                return IncarnationService.this.spells(player).<SpellList>map(list -> list).orElse(player.properties().spells());
            }
        };
    }

    /**
     * Get the packet of the spell list of the player : the spells of the incarnation, or the spell book
     */
    public Object spellListPacket(GamePlayer player) {
        return spells(player)
            .<Object>map(fr.quatrevieux.araknemu.network.game.out.spell.IncarnationSpellList::new)
            .orElseGet(() -> new fr.quatrevieux.araknemu.network.game.out.spell.SpellList(player.properties().spells()))
        ;
    }

    /**
     * Give the experience won in fight to the incarnation weapon
     * The spell list is sent when the level of the spells changes
     *
     * @param player The transformed player
     * @param experience The won experience
     *
     * @return false if the player is not transformed : the experience is not given
     */
    public boolean addExperience(GamePlayer player, @NonNegative long experience) {
        final Optional<InventoryEntry> weapon = player.inventory().bySlot(WeaponSlot.SLOT_ID);

        if (!weapon.isPresent() || !Incarnation.byWeapon(weapon.get().templateId()).isPresent()) {
            return false;
        }

        final InventoryEntry entry = weapon.get();
        final long current = Incarnation.experience(entry.item());
        final int previousSpellLevel = Incarnation.spellLevel(Incarnation.levelOf(current));
        final ItemTemplateEffectEntry newEffect = Incarnation.effect(current + experience);
        final List<ItemTemplateEffectEntry> effects = new ArrayList<>();
        boolean found = false;

        for (ItemTemplateEffectEntry effect : entry.effects()) {
            if (effect.effect() == Effect.INCARNATION_LEVEL) {
                effects.add(newEffect);
                found = true;
            } else {
                effects.add(effect);
            }
        }

        if (!found) {
            effects.add(newEffect);
        }

        entry.replace(itemService.retrieve(entry.templateId(), effects));

        if (Incarnation.spellLevel(Incarnation.levelOf(current + experience)) != previousSpellLevel) {
            player.send(spellListPacket(player));
        }

        return true;
    }
}
