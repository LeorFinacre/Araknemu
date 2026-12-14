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

package fr.quatrevieux.araknemu.game.marketplace;

import fr.quatrevieux.araknemu.data.world.entity.job.CraftRecipe;
import fr.quatrevieux.araknemu.data.world.entity.job.JobSkill;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.data.world.repository.job.CraftRecipeRepository;
import fr.quatrevieux.araknemu.data.world.repository.job.JobSkillRepository;
import fr.quatrevieux.araknemu.data.world.repository.monster.MonsterRewardItemRepository;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemRarityTest extends GameBaseCase {
    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(MonsterRewardItem.class)
            .use(JobSkill.class)
            .use(CraftRecipe.class)
        ;

        // Common fish, harvested
        dataSet.pushJobSkill(new JobSkill(1000, 36, 1782, 1));

        // Rare fish, dropped at 0.001%, and gutted rare fish crafted from it
        dataSet.pushRewardItem(new MonsterRewardItem(725, 1790, 1, 100, 0.001));
        dataSet.pushRewardItem(new MonsterRewardItem(726, 1790, 1, 100, 0.0005));
        dataSet.pushCraftRecipe(new CraftRecipe(1001, 1791, Map.of(1790, 1, 1782, 2)));

        // Common drop
        dataSet.pushRewardItem(new MonsterRewardItem(31, 100, 1, 100, 5));
        // Uncommon drop
        dataSet.pushRewardItem(new MonsterRewardItem(31, 101, 1, 100, 0.1));
        // Extremely rare drop
        dataSet.pushRewardItem(new MonsterRewardItem(31, 102, 1, 100, 0.00001));

        // Rare drop, but also harvested
        dataSet.pushRewardItem(new MonsterRewardItem(31, 103, 1, 100, 0.001));
        dataSet.pushJobSkill(new JobSkill(1002, 36, 103, 1));

        // Rare drop, but also crafted from common items
        dataSet.pushRewardItem(new MonsterRewardItem(31, 104, 1, 100, 0.001));
        dataSet.pushCraftRecipe(new CraftRecipe(1001, 104, Map.of(1782, 10)));

        // Recipe cycle : 105 is crafted from 106, which is crafted from 105 or dropped
        dataSet.pushCraftRecipe(new CraftRecipe(1001, 105, Map.of(106, 1)));
        dataSet.pushCraftRecipe(new CraftRecipe(1001, 106, Map.of(105, 1)));
        dataSet.pushRewardItem(new MonsterRewardItem(31, 106, 1, 100, 0.1));
    }

    private ItemRarity rarity(double referenceRate, double exponent, double maxRarity) {
        return new ItemRarity(
            container.get(MonsterRewardItemRepository.class),
            container.get(JobSkillRepository.class),
            container.get(CraftRecipeRepository.class),
            referenceRate,
            exponent,
            maxRarity
        );
    }

    @Test
    void harvestedAndUnknownItemsAreCommon() {
        ItemRarity rarity = rarity(1, .75, 1000);

        assertEquals(1, rarity.get(1782));
        assertEquals(1, rarity.get(103));
        assertEquals(1, rarity.get(404));
    }

    @Test
    void droppedItems() {
        ItemRarity rarity = rarity(1, .75, 1000);

        assertEquals(1, rarity.get(100));
        assertEquals(Math.pow(10, .75), rarity.get(101), 0.001);
        assertEquals(Math.pow(1000, .75), rarity.get(1790), 0.001, "The best drop rate is used");
        assertEquals(1000, rarity.get(102), "Limited to the max rarity");
    }

    @Test
    void craftedItems() {
        ItemRarity rarity = rarity(1, .75, 1000);

        assertEquals(Math.pow(1000, .75), rarity.get(1791), 0.001, "Rarity of the rarest ingredient");
        assertEquals(1, rarity.get(104), "The easiest way to obtain the item is used");
        assertEquals(Math.pow(10, .75), rarity.get(105), 0.001);
        assertEquals(Math.pow(10, .75), rarity.get(106), 0.001);
    }

    @Test
    void configuration() {
        assertEquals(1, rarity(1, 0, 1000).get(1790), "Disabled");
        assertEquals(1000, rarity(1, 1, 1000000).get(1790), 0.001);
        assertEquals(100, rarity(1, 1, 100).get(1790));
        assertEquals(1, rarity(0.0001, .75, 1000).get(1790));
    }
}
