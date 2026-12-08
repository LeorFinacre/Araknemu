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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop.taxcollector;

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttack;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorAttackTestCase;
import fr.quatrevieux.araknemu.game.guild.taxcollector.TaxCollectorLoot;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorRewardsGeneratorTest extends TaxCollectorAttackTestCase {
    private TaxCollectorRewardsGenerator generator;
    private TaxCollectorAttack attack;
    private Fight fight;
    private PlayerFighter first;
    private PlayerFighter second;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        generator = (TaxCollectorRewardsGenerator) container.get(TaxCollectorType.class).rewards();
        attack = attackService.attack(attacker, taxCollector);
        fight = attack.fight();
        first = attacker.player().fighter();

        final ExplorationPlayer other = makeExplorationPlayer(makeSimpleGamePlayer(10));
        other.leave();
        other.changeMap(mapService.load(10340), 210);

        second = container.get(FighterFactory.class).create(other.player());
        fight.state(PlacementState.class).joinTeam(second, first.team());
    }

    private void setLoot(TaxCollectorLoot loot) throws Exception {
        final Method method = TaxCollectorAttack.class.getDeclaredMethod("setLoot", TaxCollectorLoot.class);
        method.setAccessible(true);
        method.invoke(attack, loot);
    }

    @Test
    void supports() {
        assertTrue(generator.supports(first));
        assertFalse(generator.supports(taxCollectorTeam(fight).taxCollector()));
    }

    @Test
    void attackersWinWithoutLoot() {
        final FightRewardsSheet sheet = generator.generate(new EndFightResults(fight, Arrays.asList(first, second), Collections.emptyList()));

        assertEquals(2, sheet.rewards().size());
        assertEquals(RewardType.WINNER, sheet.rewards().get(0).type());
        assertEquals(0, sheet.rewards().get(0).kamas());
        assertTrue(sheet.rewards().get(0).items().isEmpty());
    }

    @Test
    void attackersWinShouldShareTheLoot() throws Exception {
        final GameGuild attackerGuild = guildService.create(attacker.player(), "Attackers", new GuildEmblem(5, 6, 7, 8));
        final GameGuildMember member = attacker.player().guildMember();
        attackerGuild.changeMember(member, member, member.rank(), 50, member.rights());

        final Item sel = container.get(ItemService.class).create(284);
        final Item other = container.get(ItemService.class).create(39);
        final Map<Item, Integer> items = new LinkedHashMap<>();
        items.put(sel, 3);
        items.put(other, 1);

        setLoot(new TaxCollectorLoot(items, 101, 1000));

        final FightRewardsSheet sheet = generator.generate(new EndFightResults(fight, Arrays.asList(first, second), Collections.emptyList()));
        final DropReward firstReward = sheet.rewards().get(0);
        final DropReward secondReward = sheet.rewards().get(1);

        assertSame(first, firstReward.fighter());
        assertEquals(51, firstReward.kamas());
        assertEquals(250, firstReward.guildXp());
        assertEquals(0, firstReward.xp());
        assertEquals(2, firstReward.items().get(284));
        assertFalse(firstReward.items().containsKey(39));

        assertSame(second, secondReward.fighter());
        assertEquals(50, secondReward.kamas());
        assertEquals(0, secondReward.guildXp());
        assertEquals(1, secondReward.items().get(284));
        assertEquals(1, secondReward.items().get(39));

        final long kamas = attacker.inventory().kamas();
        final long guildExperience = attackerGuild.experience();

        sheet.apply();

        assertEquals(kamas + 51, attacker.inventory().kamas());
        assertEquals(guildExperience + 250, attackerGuild.experience());
        assertEquals(2, quantity(attacker.player().inventory(), 284));
        assertEquals(1, quantity(second.player().inventory(), 39));
    }

    @Test
    void defendersWin() throws Exception {
        setLoot(new TaxCollectorLoot(Collections.emptyMap(), 100, 100));

        final Fighter taxCollectorFighter = taxCollectorTeam(fight).taxCollector();
        final FightRewardsSheet sheet = generator.generate(new EndFightResults(fight, Collections.emptyList(), Arrays.asList(first, second)));

        assertEquals(2, sheet.rewards().size());
        assertEquals(RewardType.LOOSER, sheet.rewards().get(0).type());
        assertEquals(0, sheet.rewards().get(0).kamas());
        assertFalse(sheet.rewards().stream().anyMatch(reward -> reward.fighter() == taxCollectorFighter));
    }

    private static int quantity(PlayerInventory inventory, int templateId) {
        int quantity = 0;

        for (InventoryEntry entry : inventory) {
            if (entry.templateId() == templateId) {
                quantity += entry.quantity();
            }
        }

        return quantity;
    }
}
