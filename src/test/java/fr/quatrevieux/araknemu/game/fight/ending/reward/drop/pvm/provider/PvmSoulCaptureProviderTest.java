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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.BuffHook;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.CaptureSoul;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.monster.Monster;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.monster.soul.SoulStoneService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PvmSoulCaptureProviderTest extends FightBaseCase {
    private Fight fight;
    private EndFightResults results;
    private List<Fighter> monsterFighters;
    private List<Monster> monsters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMonsterTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(7007, 83, "Petite Pierre d'âme", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MONSTER_CAPTURE, 100, 0, 500, "")), 1, "", 0, "", 2500));
        dataSet.pushItemTemplate(new ItemTemplate(7008, 83, "Pierre d'âme faible", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MONSTER_CAPTURE, 0, 0, 1, "")), 1, "", 0, "", 2500));
        dataSet.pushItemTemplate(new ItemTemplate(7009, 83, "Pierre d'âme sans chance", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MONSTER_CAPTURE, 0, 0, 500, "")), 1, "", 0, "", 2500));
        dataSet.pushItemTemplate(new ItemTemplate(7010, 85, "Pierre d'âme pleine", 1, Collections.emptyList(), 1, "", 0, "", 10));

        fight = createPvmFight();
        monsterFighters = new ArrayList<>(fight.team(1).fighters());
        monsters = monsterFighters.stream().map(fighter -> ((MonsterFighter) fighter).monster()).collect(Collectors.toList());
        results = new EndFightResults(fight, Collections.singletonList(player.fighter()), monsterFighters);
    }

    private void equip(int stoneId) throws Exception {
        player.inventory().add(container.get(ItemService.class).create(stoneId), 1, WeaponSlot.SLOT_ID);
    }

    private DropReward provide() {
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());

        new PvmSoulCaptureProvider().initialize(results).provide(reward);

        return reward;
    }

    @Test
    void withoutStateNorStone() throws Exception {
        assertTrue(provide().capturedSoul().isEmpty());

        equip(7007);
        assertTrue(provide().capturedSoul().isEmpty());
    }

    @Test
    void withStateWithoutStone() {
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        assertTrue(provide().capturedSoul().isEmpty());
    }

    @Test
    void powerTooLow() throws Exception {
        equip(7008);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        assertTrue(provide().capturedSoul().isEmpty());
    }

    @Test
    void success() throws Exception {
        equip(7007);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        assertEquals(monsters, provide().capturedSoul());
    }

    @Test
    void onlyOneCapture() throws Exception {
        equip(7007);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        DropReward first = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        DropReward second = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        DropRewardProvider.Scope provider = new PvmSoulCaptureProvider().initialize(results);

        provider.provide(first);
        provider.provide(second);

        assertEquals(monsters, first.capturedSoul());
        assertTrue(second.capturedSoul().isEmpty());
    }

    @Test
    void spellBonus() throws Exception {
        equip(7009);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        // 0% chance
        assertTrue(provide().capturedSoul().isEmpty());

        SpellEffect effect = Mockito.mock(SpellEffect.class);
        Mockito.when(effect.effect()).thenReturn(PvmSoulCaptureProvider.CAPTURE_BONUS_EFFECT);
        Mockito.when(effect.min()).thenReturn(100);
        Mockito.when(effect.duration()).thenReturn(2);
        player.fighter().buffs().add(new FightBuff(effect, Mockito.mock(Spell.class), player.fighter(), player.fighter(), new BuffHook() {}));

        assertEquals(monsters, provide().capturedSoul());
    }

    @Test
    void invocationsAreNotCaptured() throws Exception {
        equip(7007);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);
        ((MonsterFighter) monsterFighters.get(1)).setInvoker(monsterFighters.get(0));

        assertEquals(Collections.singletonList(monsters.get(0)), provide().capturedSoul());
    }

    @Test
    void groupReleasedFromStoneCannotBeCapturedAgain() throws Exception {
        equip(7007);
        player.fighter().states().push(PvmSoulCaptureProvider.CAPTURE_STATE, 3);

        // Capturable group
        fight.attach(new MonsterGroup(null, 1, monsters, Direction.WEST, container.get(ExplorationMapService.class).load(10340).get(123), new Position(0, 0)));
        assertEquals(monsters, provide().capturedSoul());

        // Released from a soul stone
        fight.attach(new MonsterGroup(null, 1, monsters, Direction.WEST, container.get(ExplorationMapService.class).load(10340).get(123), new Position(0, 0), Instant.now(), 0, 0, 1, Instant.now(), false));
        assertTrue(provide().capturedSoul().isEmpty());
    }

    @Test
    void captureSoulAction() throws Exception {
        equip(7007);

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        CaptureSoul action = new CaptureSoul(() -> container.get(SoulStoneService.class));

        // Nothing captured
        action.apply(reward, player.fighter());
        assertTrue(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());

        reward.addItem(39);
        reward.addItem(2425, 2);
        reward.setCapturedSoul(monsters);
        action.apply(reward, player.fighter());

        assertFalse(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());
        assertFalse(player.inventory().stream().anyMatch(entry -> entry.templateId() == 7007));

        InventoryEntry stone = player.inventory().stream().filter(entry -> entry.templateId() == 7010).findFirst().get();

        assertEquals(monsters, container.get(SoulStoneService.class).monsters(stone.item()));
        assertTrue(reward.render().contains("7010~1;"), reward.render());
    }
}
