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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.network.game.out.spell.IncarnationSpellList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncarnationServiceTest extends GameBaseCase {
    private IncarnationService service;
    private GamePlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushSpells().pushIncarnationSpells();
        dataSet.pushItemTemplate(new ItemTemplate(10126, 6, "Epée du bandit fine-lame", 30, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 1, 5, 0, "1d5+0"),
            new ItemTemplateEffectEntry(Effect.ADD_STRENGTH, 1, 5, 0, "1d5+0")
        ), 10, "", 0, "5;1;1;40;40;5;1", 3000));

        service = container.get(IncarnationService.class);
        player = gamePlayer(true);
        requestStack.clear();
    }

    @Test
    void spellsNotTransformed() {
        assertFalse(service.spells(player).isPresent());
    }

    @Test
    void spellsTransformed() {
        equip(0);

        IncarnationSpellList packet = new IncarnationSpellList(service.spells(player).get());
        List<Spell> spells = new ArrayList<>();
        service.spells(player).get().forEach(spells::add);

        assertEquals(20, spells.size());
        assertEquals(1541, spells.get(0).id());
        assertEquals(1, spells.get(0).level());
        assertEquals(1560, spells.get(19).id());
        assertTrue(service.spells(player).get().has(1545));
        assertFalse(service.spells(player).get().has(3));
        assertEquals(1545, service.spells(player).get().get(1545).id());
        assertTrue(packet.toString().startsWith("SL1541~1~b;1542~1~c;"));
        assertTrue(packet.toString().endsWith(";1560~1~u"));
    }

    @Test
    void spellsLevelFollowsTheWeaponLevel() {
        equip(Incarnation.experienceAt(20));

        assertEquals(3, service.spells(player).get().get(1541).level());
        assertSame(service.spells(player).get(), service.spells(player).get());
    }

    @Test
    void fighterSpellsFollowTheWeapon() {
        SpellList spells = service.fighterSpells(player);

        assertTrue(spells.has(3));
        assertFalse(spells.has(1541));

        InventoryEntry entry = equip(0);

        assertFalse(spells.has(3));
        assertTrue(spells.has(1541));
        assertEquals(1541, spells.get(1541).id());
        assertEquals(20, countSpells(spells));

        entry.unequip();

        assertTrue(spells.has(3));
    }

    @Test
    void addExperienceNotTransformed() {
        assertFalse(service.addExperience(player, 1000));
    }

    @Test
    void addExperience() {
        InventoryEntry entry = equip(0);
        requestStack.clear();

        assertTrue(service.addExperience(player, 1000));

        assertEquals(1000, Incarnation.experience(entry.item()));
        assertEquals(1, Incarnation.level(entry.item()));
        assertEquals(1, entry.effects().stream().filter(effect -> effect.effect() == Effect.INCARNATION_LEVEL).count());
        assertTrue(entry.effects().stream().anyMatch(effect -> effect.effect() == Effect.INFLICT_DAMAGE_FIRE));

        assertTrue(service.addExperience(player, 1000));
        assertEquals(2000, Incarnation.experience(entry.item()));
        assertEquals(2, Incarnation.level(entry.item()));

        // The level of the spells has not changed
        requestStack.assertNotContainsPrefix("SL");
    }

    @Test
    void addExperienceRaisesTheSpells() {
        InventoryEntry entry = equip(Incarnation.experienceAt(10) - 10);
        requestStack.clear();

        assertTrue(service.addExperience(player, 100));

        assertEquals(10, Incarnation.level(entry.item()));
        requestStack.assertLast(new IncarnationSpellList(service.spells(player).get()));
        assertEquals(2, service.spells(player).get().get(1541).level());
    }

    @Test
    void sendSpellsOnJoinGame() {
        equip(0);
        requestStack.clear();

        player.dispatch(new GameJoined());

        requestStack.assertNotContainsPrefix("SL" + player.properties().spells().iterator().next().id());
        requestStack.assertOne(new IncarnationSpellList(service.spells(player).get()));
    }

    @Test
    void equipAndUnequipSendTheSpellList() {
        InventoryEntry entry = equip(0);

        requestStack.assertOne(new IncarnationSpellList(service.spells(player).get()));
        requestStack.clear();

        entry.unequip();

        requestStack.assertOne(new fr.quatrevieux.araknemu.network.game.out.spell.SpellList(player.properties().spells()));
    }

    @Test
    void spriteOfTheTransformedPlayer() {
        int gfxId = player.spriteInfo().gfxId();
        InventoryEntry entry = equip(0);

        assertEquals(8035, player.spriteInfo().gfxId());

        entry.unequip();

        assertEquals(gfxId, player.spriteInfo().gfxId());
    }

    private InventoryEntry equip(long experience) {
        ItemService itemService = container.get(ItemService.class);
        List<ItemTemplateEffectEntry> effects = new ArrayList<>(itemService.create(10126).effects().stream().map(effect -> effect.toTemplate()).collect(java.util.stream.Collectors.toList()));

        if (experience > 0) {
            effects.add(Incarnation.effect(experience));
        }

        return player.inventory().add(itemService.retrieve(10126, effects), 1, 1);
    }

    private int countSpells(SpellList spells) {
        int count = 0;

        for (Spell spell : spells) {
            ++count;
        }

        return count;
    }
}
