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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.mount.Mount;
import fr.quatrevieux.araknemu.data.living.entity.mount.MountItem;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddMountExperience;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.CaptureMount;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import org.mockito.Mockito;
import fr.quatrevieux.araknemu.game.spell.effect.SpellEffect;
import fr.quatrevieux.araknemu.game.spell.Spell;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.FightBuff;
import fr.quatrevieux.araknemu.game.fight.castable.effect.buff.BuffHook;
import fr.quatrevieux.araknemu.game.mount.MountExperience;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import fr.quatrevieux.araknemu.network.game.out.mount.MountEquipped;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PvmMountRewardsTest extends FightBaseCase {
    private MountService service;
    private EndFightResults results;
    private List<Fighter> monsterFighters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMonsterTemplates();
        dataSet.pushExperience();
        dataSet.pushMountTemplates();
        dataSet
            .use(Mount.class)
            .use(MountItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(MountService.class);
        service.preload(container.get(Logger.class));

        Fight fight = createPvmFight();
        monsterFighters = new ArrayList<>(fight.team(1).fighters());
        results = new EndFightResults(fight, Collections.singletonList(player.fighter()), Collections.singletonList(monsterFighters.get(0)));
    }

    private GameMount ridden(int level, int percent) {
        GameMount mount = service.create(player, 18, false);

        service.addExperience(mount, MountExperience.min(level));
        mount.entity().setXpPercent(percent);
        service.equip(player, mount);
        mount.entity().setRiding(true);

        return mount;
    }

    private DropReward provide(long xp) {
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        reward.setXp(xp);

        new PvmMountXpProvider().initialize(results).provide(reward);

        return reward;
    }

    @Test
    void withoutMount() {
        DropReward reward = provide(1000);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.mountXp());
    }

    @Test
    void notRidden() {
        ridden(50, 50).entity().setRiding(false);
        DropReward reward = provide(1000);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.mountXp());
    }

    @Test
    void withoutPercent() {
        ridden(50, 0);
        DropReward reward = provide(1000);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.mountXp());
    }

    @Test
    void sameLevel() {
        ridden(player.properties().experience().level(), 50);
        DropReward reward = provide(1000);

        assertEquals(500, reward.xp());
        assertEquals(50, reward.mountXp());
    }

    @Test
    void levelDifference() {
        ridden(1, 50);
        assertEquals(15, provide(1000).mountXp());

        player.setMount(null);
        ridden(30, 50);
        assertEquals(30, provide(1000).mountXp());
    }

    @Test
    void tamingSpellBonus() {
        ridden(player.properties().experience().level(), 50);

        SpellEffect effect = Mockito.mock(SpellEffect.class);
        Mockito.when(effect.effect()).thenReturn(PvmMountXpProvider.MOUNT_XP_BONUS_EFFECT);
        Mockito.when(effect.min()).thenReturn(25);
        Mockito.when(effect.duration()).thenReturn(2);

        player.fighter().buffs().add(new FightBuff(effect, Mockito.mock(Spell.class), player.fighter(), player.fighter(), new BuffHook() {}));

        DropReward reward = provide(1000);
        assertEquals(500, reward.xp());
        assertEquals(63, reward.mountXp()); // 50 + 25%

        // The buff is terminated : no bonus
        player.fighter().buffs().removeAll();
        assertEquals(50, provide(1000).mountXp());
    }

    @Test
    void addMountExperience() {
        GameMount mount = ridden(1, 50);
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        AddMountExperience action = new AddMountExperience(() -> service);

        action.apply(reward, player.fighter());
        assertEquals(0, mount.experience());

        reward.setMountXp(MountExperience.min(10));
        action.apply(reward, player.fighter());
        assertEquals(10, service.find(mount.id()).level());
    }

    @Test
    void captureWithoutWildMount() {
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());

        new PvmMountCaptureProvider().initialize(results).provide(reward);

        assertEquals(-1, reward.capturedMount());
    }

    @Test
    void captureMountAction() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(597, 99, "Filet simple de capture", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MOUNT_CAPTURE, 10, 0, 0, "0d0+10")), 10, "", 0, "", 0));
        player.inventory().add(container.get(ItemService.class).create(597), 1, WeaponSlot.SLOT_ID);

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        CaptureMount action = new CaptureMount(() -> service);

        action.apply(reward, player.fighter());
        assertNull(player.mount());

        reward.setCapturedMount(404);
        action.apply(reward, player.fighter());
        assertNull(player.mount());

        reward.setCapturedMount(1);
        action.apply(reward, player.fighter());

        assertNotNull(player.mount());
        assertTrue(player.mount().entity().wild());
        assertEquals(Mount.LOCATION_EQUIPPED, player.mount().entity().location());
        assertFalse(player.inventory().bySlot(WeaponSlot.SLOT_ID).isPresent());
        assertFalse(player.inventory().stream().anyMatch(entry -> entry.templateId() == 7807));
        assertTrue(reward.render().contains(";7807~1;"));
        requestStack.assertOne(new MountEquipped(player.mount()));
    }

    @Test
    void captureInFight() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(597, 99, "Filet simple de capture", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MOUNT_CAPTURE, 10, 0, 0, "0d0+10")), 10, "", 0, "", 0));
        java.util.Map<Integer, Integer> wild = new java.util.HashMap<>();
        wild.put(((fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter) monsterFighters.get(0)).monster().id(), 1);

        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());

        // Without net nor state
        new PvmMountCaptureProvider(wild, 10).initialize(results).provide(reward);
        assertEquals(-1, reward.capturedMount());

        // With net, without state
        player.inventory().add(container.get(ItemService.class).create(597), 1, WeaponSlot.SLOT_ID);
        new PvmMountCaptureProvider(wild, 10).initialize(results).provide(reward);
        assertEquals(-1, reward.capturedMount());

        // With net and state : 10% * 10 = 100%
        player.fighter().states().push(PvmMountCaptureProvider.TAMING_STATE, 3);
        new PvmMountCaptureProvider(wild, 10).initialize(results).provide(reward);
        assertEquals(1, reward.capturedMount());

        // Rate 0 : never captured
        DropReward other = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        new PvmMountCaptureProvider(wild, 0).initialize(results).provide(other);
        assertEquals(-1, other.capturedMount());

        // Already an equipped mount
        new CaptureMount(() -> service).apply(reward, player.fighter());
        assertNotNull(player.mount());

        DropReward third = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        player.inventory().add(container.get(ItemService.class).create(597), 1, WeaponSlot.SLOT_ID);
        new PvmMountCaptureProvider(wild, 10).initialize(results).provide(third);
        assertEquals(-1, third.capturedMount());
    }

    @Test
    void captureNetShouldBeEquippedOnWeaponSlot() throws Exception {
        dataSet.pushItemTemplate(new ItemTemplate(597, 99, "Filet simple de capture", 1, Arrays.asList(new ItemTemplateEffectEntry(Effect.MOUNT_CAPTURE, 100, 0, 0, "0d0+100")), 10, "", 0, "", 0));

        player.inventory().add(container.get(ItemService.class).create(597), 1, WeaponSlot.SLOT_ID);

        assertEquals(597, player.inventory().bySlot(WeaponSlot.SLOT_ID).get().templateId());
    }
}
