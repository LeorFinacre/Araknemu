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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.guild;

import fr.quatrevieux.araknemu.data.living.entity.guild.Guild;
import fr.quatrevieux.araknemu.data.living.entity.guild.GuildMember;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.data.world.entity.environment.MapTrigger;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.BlockingAction;
import fr.quatrevieux.araknemu.game.exploration.interaction.guild.GuildCreationDialog;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.network.game.out.guild.CloseGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreationError;
import fr.quatrevieux.araknemu.network.game.out.guild.OpenGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuildCreationPedestalTest extends GameBaseCase {
    private ExplorationPlayer player;
    private GuildService service;
    private GuildCreationPedestal pedestal;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet
            .use(Guild.class)
            .use(GuildMember.class)
        ;
        dataSet.pushItemTemplate(new ItemTemplate(GuildCreationDialog.GUILDALOGEMME, 50, "Guildalogemme", 1, Collections.emptyList(), 5, "", 0, "", 1000));

        player = explorationPlayer();
        service = container.get(GuildService.class);
        pedestal = new GuildCreationPedestal(253, service);
        requestStack.clear();
    }

    private void giveGuildalogemme() {
        player.inventory().add(container.get(ItemService.class).create(GuildCreationDialog.GUILDALOGEMME), 2);
    }

    private int guildalogemmes() {
        return player.inventory().stream()
            .filter(entry -> entry.templateId() == GuildCreationDialog.GUILDALOGEMME)
            .mapToInt(entry -> entry.quantity())
            .sum()
        ;
    }

    @Test
    void factory() {
        GuildCreationPedestal action = (GuildCreationPedestal) new GuildCreationPedestalFactory(service).create(new MapTrigger(2196, 253, GuildCreationPedestal.ACTION_ID, "", "-1"));

        assertEquals(253, action.cell());
    }

    @Test
    void withoutGuildalogemme() {
        pedestal.perform(player);

        requestStack.assertLast(new Error(GuildCreationDialog.MISSING_ITEM_ERROR));
        assertFalse(player.interactions().interacting());
    }

    @Test
    void alreadyInGuild() {
        giveGuildalogemme();
        service.create(player.player(), "My Guild", new GuildEmblem(1, 2, 3, 4));
        requestStack.clear();

        pedestal.perform(player);

        requestStack.assertLast(GuildCreationError.alreadyInGuild());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void createConsumesTheGuildalogemme() {
        giveGuildalogemme();
        requestStack.clear();

        pedestal.perform(player);

        requestStack.assertLast(new OpenGuildCreation());
        assertInstanceOf(GuildCreationDialog.class, player.interactions().get(GuildCreationDialog.class));

        assertNotNull(player.interactions().get(GuildCreationDialog.class).create("My Guild", new GuildEmblem(1, 2, 3, 4)));
        assertNotNull(service.byPlayer(player.player()));
        assertEquals(1, guildalogemmes());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void performedAtTheEndOfTheMove() {
        giveGuildalogemme();
        // The move is the current game action when the adjacent cell actions are performed
        PendingMove move = new PendingMove();
        player.interactions().push(move);
        assertTrue(player.interactions().busy());
        requestStack.clear();

        pedestal.perform(player);
        requestStack.assertEmpty();

        // The dialog is opened once the move is terminated
        assertTrue(player.interactions().end(move.id()));
        requestStack.assertLast(new OpenGuildCreation());
        assertTrue(player.interactions().interacting());
    }

    @Test
    void notPerformedDuringADialog() {
        giveGuildalogemme();
        player.interactions().start(new GuildCreationDialog(player, service));
        requestStack.clear();

        pedestal.perform(player);

        requestStack.assertEmpty();
    }

    @Test
    void invalidNameDoesNotConsumeTheGuildalogemme() {
        giveGuildalogemme();
        pedestal.perform(player);

        assertNull(player.interactions().get(GuildCreationDialog.class).create("ab", new GuildEmblem(1, 2, 3, 4)));
        assertEquals(2, guildalogemmes());
        assertTrue(player.interactions().interacting());
    }

    @Test
    void guildalogemmeRemovedDuringTheDialog() {
        giveGuildalogemme();
        pedestal.perform(player);
        GuildCreationDialog dialog = player.interactions().get(GuildCreationDialog.class);
        GuildCreationDialog.guildalogemme(player).remove(2);
        requestStack.clear();

        assertNull(dialog.create("My Guild", new GuildEmblem(1, 2, 3, 4)));
        assertNull(service.byPlayer(player.player()));
        requestStack.assertAll(new Error(GuildCreationDialog.MISSING_ITEM_ERROR), new CloseGuildCreation());
        assertFalse(player.interactions().interacting());
    }

    @Test
    void adminDialogIsFree() {
        player.interactions().start(new GuildCreationDialog(player, service));

        assertNotNull(player.interactions().get(GuildCreationDialog.class).create("My Guild", new GuildEmblem(1, 2, 3, 4)));
    }

    /**
     * Game action kept pending, like a move which is not yet ended
     */
    private static class PendingMove implements BlockingAction {
        private int id;

        @Override
        public void cancel(String argument) {}

        @Override
        public void end() {}

        @Override
        public int id() {
            return id;
        }

        @Override
        public void setId(int id) {
            this.id = id;
        }

        @Override
        public void start(ActionQueue queue) {
            queue.setPending(this);
        }

        @Override
        public ExplorationPlayer performer() {
            return null;
        }

        @Override
        public ActionType type() {
            return ActionType.MOVE;
        }

        @Override
        public Object[] arguments() {
            return new Object[0];
        }
    }
}
