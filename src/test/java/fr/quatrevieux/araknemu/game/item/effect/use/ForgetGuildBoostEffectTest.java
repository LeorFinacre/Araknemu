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

package fr.quatrevieux.araknemu.game.item.effect.use;

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.guild.GuildBoost;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.effect.UseEffect;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForgetGuildBoostEffectTest extends GameBaseCase {
    private ForgetGuildBoostEffect effect;
    private ExplorationPlayer player;
    private GuildService service;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        service = container.get(GuildService.class);
        service.init(container.get(Logger.class));

        effect = new ForgetGuildBoostEffect();
        player = explorationPlayer();
        requestStack.clear();
    }

    @Test
    void checkWithoutGuild() {
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player));
        requestStack.assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void checkNothingToForget() {
        service.create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        requestStack.clear();

        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player));
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {1, 0, 0}), player));
        assertFalse(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {404, 0, 0}), player));
        requestStack.assertLast(Error.cantDoOnCurrentState());
    }

    @Test
    void checkOk() {
        GameGuild guild = createBoostedGuild();
        guild.boostSpell(boss(guild), 451);
        guild.boost(boss(guild), GuildBoost.PODS);
        requestStack.clear();

        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player));
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {1, 0, 0}), player));
        assertTrue(effect.check(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {0, 0, 451}), player));
        requestStack.assertEmpty();
    }

    @Test
    void checkTarget() {
        assertFalse(effect.checkTarget(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player, null, null));
    }

    @Test
    void applySpell() {
        GameGuild guild = createBoostedGuild();
        guild.boostSpell(boss(guild), 451);
        guild.boostSpell(boss(guild), 451);
        assertEquals(5, guild.boostPoints());

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player);

        assertEquals(1, guild.spells().get(451));
        assertEquals(10, guild.boostPoints());
    }

    @Test
    void applyCharacteristics() {
        GameGuild guild = createBoostedGuild();
        guild.boost(boss(guild), GuildBoost.PODS);
        guild.boost(boss(guild), GuildBoost.TAX_COLLECTORS);
        guild.boost(boss(guild), GuildBoost.PROSPECTING);
        guild.boost(boss(guild), GuildBoost.WISDOM);
        assertEquals(2, guild.boostPoints());

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {1, 0, 0}), player);
        assertEquals(1000, guild.characteristic(GuildBoost.PODS));

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {2, 0, 0}), player);
        assertEquals(1, guild.characteristic(GuildBoost.TAX_COLLECTORS));

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {3, 0, 0}), player);
        assertEquals(100, guild.characteristic(GuildBoost.PROSPECTING));

        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {4, 0, 0}), player);
        assertEquals(100, guild.characteristic(GuildBoost.WISDOM));

        assertEquals(15, guild.boostPoints());
    }

    /**
     * Create a guild with 15 boost points
     */
    private GameGuild createBoostedGuild() {
        GameGuild guild = service.create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        guild.addExperience(15000);

        return guild;
    }

    private GameGuildMember boss(GameGuild guild) {
        return guild.member(player.player().id());
    }

    @Test
    void applyWithoutGuild() {
        effect.apply(new UseEffect(effect, Effect.FORGOT_SPELL_LEVEL, new int[] {451, 0, 0}), player);
        requestStack.assertEmpty();
    }
}
