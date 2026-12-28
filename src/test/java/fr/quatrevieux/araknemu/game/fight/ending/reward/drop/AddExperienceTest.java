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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.fight.ending.reward.drop;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.value.ItemTemplateEffectEntry;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.ending.reward.RewardType;
import fr.quatrevieux.araknemu.game.fight.ending.reward.drop.action.AddExperience;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.player.PlayerFighter;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.incarnation.Incarnation;
import fr.quatrevieux.araknemu.game.player.incarnation.IncarnationService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddExperienceTest extends FightBaseCase {
    private AddExperience action;
    private Fight fight;
    private PlayerFighter fighter;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        action = new AddExperience();
        fight = createPvmFight();
        fight.nextState();

        fighter = player.fighter();
    }

    @Test
    void applyWithoutXp() {
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());

        long lastXp = player.properties().experience().current();

        action.apply(reward, fighter);

        assertEquals(lastXp, player.properties().experience().current());
    }

    @Test
    void applyWithXp() {
        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setXp(1000);

        long lastXp = player.properties().experience().current();

        action.apply(reward, fighter);

        assertEquals(1000, player.properties().experience().current() - lastXp);
    }

    @Test
    void applyOnIncarnation() throws Exception {
        dataSet.pushIncarnationSpells();
        dataSet.pushItemTemplate(new ItemTemplate(10126, 6, "Epée du bandit fine-lame", 30, Collections.singletonList(
            new ItemTemplateEffectEntry(Effect.INFLICT_DAMAGE_FIRE, 1, 5, 0, "1d5+0")
        ), 10, "", 0, "5;1;1;40;40;5;1", 3000));

        InventoryEntry weapon = player.inventory().add(container.get(ItemService.class).create(10126), 1, 1);

        action = new AddExperience(() -> container.get(IncarnationService.class));

        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setXp(1000);

        long lastXp = player.properties().experience().current();

        action.apply(reward, fighter);

        assertEquals(lastXp, player.properties().experience().current());
        assertEquals(1000, Incarnation.experience(player.inventory().get(weapon.id()).item()));
    }

    @Test
    void applyWithIncarnationServiceNotTransformed() {
        action = new AddExperience(() -> container.get(IncarnationService.class));

        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setXp(1000);

        long lastXp = player.properties().experience().current();

        action.apply(reward, fighter);

        assertEquals(1000, player.properties().experience().current() - lastXp);
    }

    @Test
    void applyOnMonster() {
        MonsterFighter fighter = (MonsterFighter) fight.team(1).fighters().stream().findFirst().get();

        DropReward reward = new DropReward(RewardType.WINNER, fighter, Collections.emptyList());
        reward.setXp(1000);

        action.apply(reward, fighter);
    }
}
