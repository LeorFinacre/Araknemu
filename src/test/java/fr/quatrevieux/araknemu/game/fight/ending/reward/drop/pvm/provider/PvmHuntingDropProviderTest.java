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
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.game.condition.ConditionParser;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PvmHuntingDropProviderTest extends FightBaseCase {
    private PvmHuntingDropProvider provider;
    private Fight fight;
    private List<MonsterFighter> monsterFighters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMonsterTemplates();
        dataSet.pushItemTemplate(new ItemTemplate(1934, 6, "Couteau de Chasse", 20, Arrays.asList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_NEUTRAL, 4, 6, 0, "1d3+3"),
            new ItemTemplateEffectEntry(Effect.HUNTER_WEAPON, 1, 0, 0, "0d0+1")
        ), 20, "", 0, "4;1;1;50;30;5;0", 200));

        provider = new PvmHuntingDropProvider(1.0, container.get(ConditionParser.class), fighter -> 1);
        fight = createPvmFight();

        monsterFighters = new ArrayList<>();

        for (Fighter fighter : fight.team(1).fighters()) {
            monsterFighters.add((MonsterFighter) fighter);
            ((MonsterFighter) fighter).reward().items().clear();
        }
    }

    @Test
    void isHunting() {
        assertTrue(PvmHuntingDropProvider.isHunting(new MonsterRewardItem(0, 1896, 1, 0, 60, "Ph=1")));
        assertTrue(PvmHuntingDropProvider.isHunting(new MonsterRewardItem(0, 1896, 1, 0, 60, "PJ=41,1&Ph=1")));
        assertFalse(PvmHuntingDropProvider.isHunting(new MonsterRewardItem(0, 1896, 1, 0, 60, "QO=58")));
        assertFalse(PvmHuntingDropProvider.isHunting(new MonsterRewardItem(0, 1896, 1, 0, 60)));
    }

    @Test
    void withoutHuntingWeapon() {
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 100, "Ph=1"));

        assertTrue(drop().items().isEmpty());
    }

    @Test
    void withoutHuntingDrop() {
        equipHuntingWeapon();
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 13, 1, 0, 100));

        assertTrue(drop().items().isEmpty());
    }

    @Test
    void meatsInAdditionOfTheOtherDrops() {
        equipHuntingWeapon();
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 13, 1, 0, 100));
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 100, "Ph=1"));
        monsterFighters.get(1).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 100, "Ph=1"));

        EndFightResults results = new EndFightResults(fight, Collections.singletonList(player.fighter()), new ArrayList<>(monsterFighters));
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());

        new PvmItemDropProvider(1.0, container.get(ConditionParser.class)).initialize(results).provide(reward);

        // The other drops ignore the meats
        assertEquals(1, reward.items().size());
        assertEquals(1, (int) reward.items().get(13));

        provider.initialize(results).provide(reward);

        // One meat for each monster
        assertEquals(2, reward.items().size());
        assertEquals(1, (int) reward.items().get(13));
        assertEquals(2, (int) reward.items().get(1896));
    }

    @Test
    void conditionsOnTheJob() {
        equipHuntingWeapon();
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 100, "PJ=41,1&Ph=1"));

        // Not a hunter
        assertTrue(drop().items().isEmpty());
    }

    @Test
    void withRandomRate() {
        equipHuntingWeapon();
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 10, "Ph=1"));

        int count = 0;

        for (int i = 0; i < 1000; ++i) {
            count += drop().items().getOrDefault(1896, 0);
        }

        assertBetween(70, 130, count);
    }

    @Test
    void notGivenToAMonster() {
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 1896, 1, 0, 100, "Ph=1"));

        EndFightResults results = new EndFightResults(fight, Collections.singletonList(monsterFighters.get(1)), Collections.singletonList(monsterFighters.get(0)));
        DropReward reward = new DropReward(RewardType.WINNER, monsterFighters.get(1), Collections.emptyList());

        provider.initialize(results).provide(reward);

        assertTrue(reward.items().isEmpty());
    }

    private DropReward drop() {
        EndFightResults results = new EndFightResults(fight, Collections.singletonList(player.fighter()), Collections.singletonList(monsterFighters.get(0)));
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());

        provider.initialize(results).provide(reward);

        return reward;
    }

    private void equipHuntingWeapon() {
        player.inventory().add(container.get(ItemService.class).create(1934), 1, 1);
    }
}
