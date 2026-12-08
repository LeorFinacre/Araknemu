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

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.fight.team.TaxCollectorTeam;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Field;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Base test case for tax collector attacks
 *
 * A guild owned by "owner" has a tax collector on map 10340, and "attacker" (without guild) is on the same map
 * The owner is on map 10300
 */
public abstract class TaxCollectorAttackTestCase extends GameBaseCase {
    protected TaxCollectorAttackService attackService;
    protected TaxCollectorService service;
    protected GuildService guildService;
    protected ExplorationMapService mapService;
    protected ExplorationPlayer attacker;
    protected ExplorationPlayer owner;
    protected GameGuild guild;
    protected GameTaxCollector taxCollector;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience().pushItemTemplates();
        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        guildService = container.get(GuildService.class);
        guildService.init(container.get(Logger.class));
        mapService = container.get(ExplorationMapService.class);
        service = container.get(TaxCollectorService.class);
        service.init(container.get(Logger.class));
        attackService = container.get(TaxCollectorAttackService.class);

        setConfigValue("guild.validMembers", "1");
        setConfigValue("guild.taxCollector.attackPreparation", "0.1s");
        setConfigValue("guild.taxCollector.defendersPlacement", "0.1s");

        attacker = explorationPlayer();
        owner = makeOtherExplorationPlayer();

        owner.changeMap(mapService.load(10340), 123);
        owner.inventory().addKamas(5000);
        guild = guildService.create(owner.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        taxCollector = service.hire(owner);

        owner.leave();
        owner.changeMap(mapService.load(10300), 279);
        attacker.leave();
        attacker.changeMap(mapService.load(10340), 200);
    }

    protected static void assertGuildError(GuildException.Reason reason, Runnable action) {
        assertEquals(reason, assertThrows(GuildException.class, action::run).reason());
    }

    protected static void waitUntil(BooleanSupplier condition) throws InterruptedException {
        for (int i = 0; i < 100 && !condition.getAsBoolean(); ++i) {
            Thread.sleep(50);
        }

        assertTrue(condition.getAsBoolean(), "Condition not reached");
    }

    /**
     * Wait until the fight is started and its listeners are registered
     */
    protected static void waitUntilActive(Fight fight) throws InterruptedException {
        waitUntil(() -> fight.state() instanceof ActiveState && fight.active() && fight.turnList().current().isPresent());
        Thread.sleep(100);
    }

    /**
     * Get the session of another player
     */
    protected GameSession sessionOf(GamePlayer player) throws Exception {
        final Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return (GameSession) field.get(player);
    }

    /**
     * Get the packets sent to another player
     */
    protected SendingRequestStack stackOf(GamePlayer player) throws Exception {
        return new SendingRequestStack((DummyChannel) sessionOf(player).channel());
    }

    protected static TaxCollectorTeam taxCollectorTeam(Fight fight) {
        return (TaxCollectorTeam) fight.teams().stream().filter(team -> team instanceof TaxCollectorTeam).findFirst().get();
    }
}
