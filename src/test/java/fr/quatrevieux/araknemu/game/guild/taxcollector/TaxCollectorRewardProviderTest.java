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

package fr.quatrevieux.araknemu.game.guild.taxcollector;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.monster.MonsterRewardItem;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.AdditionalReward;
import fr.quatrevieux.araknemu.game.fight.ending.reward.FightRewardsSheet;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.pvm.provider.PvmXpProvider;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.out.fight.FightEnd;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaxCollectorRewardProviderTest extends FightBaseCase {
    private TaxCollectorService service;
    private TaxCollectorRewardProvider provider;
    private ItemService itemService;
    private GameGuild guild;
    private Fight fight;
    private List<MonsterFighter> monsterFighters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        container.get(GuildService.class).init(container.get(Logger.class));
        service = container.get(TaxCollectorService.class);
        itemService = container.get(ItemService.class);
        provider = new TaxCollectorRewardProvider(() -> service, new PvmXpProvider(), itemService, configuration.guild(), 1.0);

        guild = container.get(GuildService.class).create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        fight = createPvmFight();

        monsterFighters = new ArrayList<>();

        for (Fighter fighter : fight.team(1).fighters()) {
            monsterFighters.add((MonsterFighter) fighter);
            ((MonsterFighter) fighter).reward().items().clear();
        }
    }

    private GameTaxCollector placeTaxCollector() {
        TaxCollector entity = dataSet.push(new TaxCollector(-1, container.get(GameConfiguration.class).id(), guild.id(), new Position(10340, 123), Direction.SOUTH_WEST, 3, 4, player.id(), Instant.now()));
        service.init(container.get(Logger.class));

        return service.get(entity.id());
    }

    private EndFightResults playersWin() {
        return new EndFightResults(fight, Collections.singletonList(player.fighter()), new ArrayList<>(monsterFighters));
    }

    @Test
    void withoutTaxCollector() {
        service.init(container.get(Logger.class));

        assertTrue(provider.generate(playersWin(), Collections.emptyList()).isEmpty());
    }

    @Test
    void monstersWin() {
        placeTaxCollector();

        EndFightResults results = new EndFightResults(fight, new ArrayList<>(monsterFighters), Collections.singletonList(player.fighter()));

        assertTrue(provider.generate(results, Collections.emptyList()).isEmpty());
    }

    @Test
    void experienceAndKamas() {
        GameTaxCollector taxCollector = placeTaxCollector();
        EndFightResults results = playersWin();

        List<AdditionalReward> rewards = provider.generate(results, Collections.emptyList());

        assertEquals(1, rewards.size());

        TaxCollectorReward reward = (TaxCollectorReward) rewards.get(0);

        int minKamas = 0;
        int maxKamas = 0;

        for (MonsterFighter monster : monsterFighters) {
            minKamas += monster.reward().kamas().min();
            maxKamas += monster.reward().kamas().max();
        }

        assertEquals(taxCollector, reward.taxCollector());
        assertEquals(new PvmXpProvider().computeXp(results, 1, 100) / 10, reward.experience());
        assertTrue(reward.experience() > 0);
        assertTrue(reward.kamas() >= minKamas / 10 && reward.kamas() <= maxKamas / 10);
        assertTrue(reward.items().isEmpty());
    }

    @Test
    void divider() {
        setConfigValue("guild.taxCollector.rewardDivider", "1");
        placeTaxCollector();
        EndFightResults results = playersWin();

        TaxCollectorReward reward = (TaxCollectorReward) provider.generate(results, Collections.emptyList()).get(0);

        assertEquals(new PvmXpProvider().computeXp(results, 1, 100), reward.experience());
    }

    @Test
    void itemsShouldUseGuildProspecting() {
        placeTaxCollector();

        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 284, 1, 100, 100));
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 40, 1, 100, 100));
        monsterFighters.get(1).reward().items().add(new MonsterRewardItem(0, 284, 1, 100, 100));
        monsterFighters.get(1).reward().items().add(new MonsterRewardItem(0, 39, 1, 200, 100)); // Not enough prospecting

        TaxCollectorReward reward = (TaxCollectorReward) provider.generate(playersWin(), Collections.emptyList()).get(0);
        Map<Item, Integer> items = reward.items();

        assertEquals(2, (int) items.get(itemService.create(284)));
        assertEquals(1, items.keySet().stream().filter(item -> item.template().id() == 40).count());
        assertEquals(0, items.keySet().stream().filter(item -> item.template().id() == 39).count());
    }

    @Test
    void itemsWithConditionsShouldBeIgnored() {
        placeTaxCollector();

        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 284, 1, 100, 100));
        monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 40, 1, 100, 100, "QO=58")); // Quest item

        TaxCollectorReward reward = (TaxCollectorReward) provider.generate(playersWin(), Collections.emptyList()).get(0);
        Map<Item, Integer> items = reward.items();

        assertEquals(1, (int) items.get(itemService.create(284)));
        assertEquals(0, items.keySet().stream().filter(item -> item.template().id() == 40).count());
    }

    @Test
    void itemsShouldBeLimitedByPods() {
        GameTaxCollector taxCollector = placeTaxCollector();
        service.collect(taxCollector, 0, 0, Collections.singletonMap(itemService.create(284), 995)); // 1000 pods

        for (int i = 0; i < 6; ++i) {
            monsterFighters.get(0).reward().items().add(new MonsterRewardItem(0, 284, 1, 100, 100));
        }

        monsterFighters.get(0).reward().items().add(0, new MonsterRewardItem(0, 40, 1, 100, 100)); // 20 pods : too heavy

        TaxCollectorReward reward = (TaxCollectorReward) provider.generate(playersWin(), Collections.emptyList()).get(0);

        assertEquals(1, reward.items().size());
        assertEquals(5, (int) reward.items().get(itemService.create(284)));
    }

    @Test
    void renderAndApply() {
        GameTaxCollector taxCollector = placeTaxCollector();
        Item salt = itemService.create(284);
        TaxCollectorReward reward = new TaxCollectorReward(service, taxCollector, 150, 42, Collections.singletonMap(salt, 3));

        assertEquals(
            "5;" + taxCollector.id() + ";3,4;1;0;" + guild.currentLevelExperience() + ";" + guild.experience() + ";" + guild.nextLevelExperience() + ";150;;;284~3;42",
            reward.render()
        );
        assertEquals(
            "5;" + taxCollector.id() + ";3,4;1;0;" + guild.currentLevelExperience() + ";" + guild.experience() + ";" + guild.nextLevelExperience() + ";;;;;",
            new TaxCollectorReward(service, taxCollector, 0, 0, Collections.emptyMap()).render()
        );

        reward.apply();

        assertEquals(150, taxCollector.experience());
        assertEquals(42, taxCollector.kamas());
        assertEquals(3, taxCollector.entry(salt).quantity());
    }

    @Test
    void functionalOnPvmFight() {
        placeTaxCollector();
        fight.nextState();

        FightRewardsSheet sheet = fight.type().rewards().generate(playersWin());

        assertEquals(1, sheet.additionalRewards().size());
        assertTrue(new FightEnd(sheet).toString().contains("|" + sheet.additionalRewards().get(0).render()));
    }
}
