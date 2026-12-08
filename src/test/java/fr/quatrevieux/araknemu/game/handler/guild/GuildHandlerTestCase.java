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

package fr.quatrevieux.araknemu.game.handler.guild;

import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollector;
import fr.quatrevieux.araknemu.data.living.entity.guild.TaxCollectorItem;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import org.junit.jupiter.api.BeforeEach;

import java.lang.reflect.Field;

/**
 * Base test case for guild handlers
 */
abstract class GuildHandlerTestCase extends GameBaseCase {
    protected GuildService service;
    protected ExplorationPlayer player;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
            .use(TaxCollector.class)
            .use(TaxCollectorItem.class)
        ;

        service = container.get(GuildService.class);
        player = explorationPlayer();
        requestStack.clear();
    }

    /**
     * Create a guild with the current player as leader
     */
    protected GameGuild createGuild() {
        GameGuild guild = service.create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        requestStack.clear();

        return guild;
    }

    /**
     * Get the packets sent to another player
     */
    protected SendingRequestStack stackOf(GamePlayer other) throws Exception {
        Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return new SendingRequestStack((DummyChannel) ((GameSession) field.get(other)).channel());
    }
}
