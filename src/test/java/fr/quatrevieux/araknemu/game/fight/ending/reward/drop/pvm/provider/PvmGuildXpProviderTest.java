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

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.EndFightResults;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.DropReward;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PvmGuildXpProviderTest extends FightBaseCase {
    private PvmGuildXpProvider provider;
    private GuildService service;
    private EndFightResults results;
    private List<Fighter> monsterFighters;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMonsterTemplates();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(GuildService.class);
        provider = new PvmGuildXpProvider();

        Fight fight = createPvmFight();
        monsterFighters = new ArrayList<>(fight.team(1).fighters());
        results = new EndFightResults(fight, Collections.singletonList(player.fighter()), Collections.singletonList(monsterFighters.get(0)));
    }

    private GameGuild createGuild(int percent, int levelDiff) {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        guild.changeMember(guild.member(player.id()), guild.member(player.id()), 1, percent, 0);
        guild.addExperience(service.experienceForLevel(player.properties().experience().level() + levelDiff));

        return guild;
    }

    private DropReward provide(long xp) {
        DropReward reward = new DropReward(RewardType.WINNER, player.fighter(), Collections.emptyList());
        reward.setXp(xp);

        provider.initialize(results).provide(reward);

        return reward;
    }

    @Test
    void withoutGuild() {
        DropReward reward = provide(1000);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.guildXp());
    }

    @Test
    void withoutPercent() {
        createGuild(0, 0);
        DropReward reward = provide(1000);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.guildXp());
    }

    @Test
    void withoutXp() {
        createGuild(50, 0);
        DropReward reward = provide(0);

        assertEquals(0, reward.xp());
        assertEquals(0, reward.guildXp());
    }

    @Test
    void sameLevel() {
        createGuild(50, 0);
        DropReward reward = provide(1000);

        assertEquals(500, reward.xp());
        assertEquals(50, reward.guildXp());
    }

    @Test
    void maxPercent() {
        createGuild(90, 9);
        DropReward reward = provide(1000);

        assertEquals(100, reward.xp());
        assertEquals(90, reward.guildXp());
    }

    @Test
    void levelDifferenceBetween10And30() {
        createGuild(50, 15);
        assertEquals(40, provide(1000).guildXp());
    }

    @Test
    void levelDifference30() {
        createGuild(50, 30);
        assertEquals(20, provide(1000).guildXp());
    }

    @Test
    void levelDifferenceBetween31And69() {
        createGuild(50, 45);
        DropReward reward = provide(1000);

        assertEquals(500, reward.xp());
        assertEquals(15, reward.guildXp());
    }

    @Test
    void levelDifferenceHigherThan70() {
        createGuild(50, 70);
        DropReward reward = provide(1000);

        assertEquals(500, reward.xp());
        assertEquals(5, reward.guildXp());
    }

    @Test
    void notAPlayer() {
        DropReward reward = new DropReward(RewardType.WINNER, monsterFighters.get(0), Collections.emptyList());
        reward.setXp(1000);

        provider.initialize(results).provide(reward);

        assertEquals(1000, reward.xp());
        assertEquals(0, reward.guildXp());
    }
}
