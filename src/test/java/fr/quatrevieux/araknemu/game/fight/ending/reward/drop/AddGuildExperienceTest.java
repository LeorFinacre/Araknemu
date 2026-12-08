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

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddGuildExperience;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddGuildExperienceTest extends FightBaseCase {
    private AddGuildExperience action;
    private Fight fight;
    private PlayerFighter fighter;
    private GuildService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(GuildService.class);
        action = new AddGuildExperience();
        fight = createPvmFight();
        fight.nextState();

        fighter = player.fighter();
    }

    @Test
    void applyWithoutGuildXp() {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));

        action.apply(new DropReward(RewardType.WINNER, fighter, Collections.emptyList()), fighter);

        assertEquals(0, guild.experience());
        assertEquals(0, guild.member(player.id()).givenExperience());
    }

    @Test
    void applyWithGuildXp() {
        GameGuild guild = service.create(player, "My Guild", new GuildEmblem(1, 2, 3, 4));
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setGuildXp(15000);

        action.apply(reward, fighter);
        action.apply(reward, fighter);

        assertEquals(30000, guild.experience());
        assertEquals(30000, guild.member(player.id()).givenExperience());
        assertEquals(30000, container.get(fr.quatrevieux.araknemu.data.living.repository.guild.GuildMemberRepository.class).byGuild(guild.id()).iterator().next().givenExperience());
    }

    @Test
    void applyWithoutGuild() {
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setGuildXp(1000);

        action.apply(reward, fighter);
    }

    @Test
    void applyOnMonster() {
        MonsterFighter monster = (MonsterFighter) fight.team(1).fighters().stream().findFirst().get();
        DropReward reward = new DropReward(RewardType.WINNER, monster, Collections.emptyList());
        reward.setGuildXp(1000);

        action.apply(reward, monster);
    }
}
