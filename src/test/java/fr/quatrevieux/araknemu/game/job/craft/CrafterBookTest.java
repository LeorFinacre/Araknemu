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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.quatrevieux.araknemu.core.network.exception.ErrorPacket;
import fr.quatrevieux.araknemu.data.constant.Job;
import fr.quatrevieux.araknemu.data.living.entity.player.PlayerJob;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerJobRepository;
import fr.quatrevieux.araknemu.data.world.entity.environment.InteractiveObjectTemplate;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.OpenCrafterBook;
import fr.quatrevieux.araknemu.game.handler.exchange.craft.ListCrafters;
import fr.quatrevieux.araknemu.game.handler.job.SetJobOptions;
import fr.quatrevieux.araknemu.game.job.GameJob;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;
import fr.quatrevieux.araknemu.network.game.in.exchange.CrafterListRequest;
import fr.quatrevieux.araknemu.network.game.in.job.ChangeJobOptions;
import fr.quatrevieux.araknemu.network.game.out.basic.Noop;
import fr.quatrevieux.araknemu.network.game.out.exchange.CrafterListEntry;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeLeaved;
import fr.quatrevieux.araknemu.network.game.out.job.JobOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrafterBookTest extends AbstractPublicModeTestCase {
    private CrafterBook book;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        PlayerService players = Mockito.mock(PlayerService.class);
        Mockito.when(players.online()).thenReturn(Arrays.asList(player.player(), other.player()));

        service = new CraftPublicModeService(jobService, craftService, interactiveObjectService, players);
        book = service.book();
    }

    @Test
    void jobs() {
        assertEquals(Collections.singletonList(2), book.jobs());
        assertEquals(book, service.book());
    }

    @Test
    void openAndSelect() throws Exception {
        GameJob job = crafter(other);
        CrafterBookDialog dialog = open();

        requestStack.assertLast(ExchangeCreated.withData(ExchangeType.CRAFTERS_BOOK, "2"));
        requestStack.clear();

        dialog.select(2);
        requestStack.assertAll(CrafterListEntry.added(other.player(), job, true));

        requestStack.clear();
        dialog.select(24);
        requestStack.assertAll(new Noop());
    }

    @Test
    void selectShouldIgnoreCraftersNotInPublicMode() throws Exception {
        crafter(other);
        other.player().jobs().setPublicMode(false);

        CrafterBookDialog dialog = open();
        requestStack.clear();

        dialog.select(2);
        requestStack.assertAll(new Noop());
    }

    @Test
    void updateCrafter() throws Exception {
        GameJob job = crafter(other);
        open().select(2);
        requestStack.clear();

        other.changeCell(400);
        service.refresh(other);
        requestStack.assertOne(CrafterListEntry.added(other.player(), job, false));

        requestStack.clear();
        service.toggle(other, false);
        requestStack.assertOne(CrafterListEntry.removed(other.id(), 2));
    }

    @Test
    void removeAndLeave() throws Exception {
        crafter(other);
        CrafterBookDialog dialog = open();
        dialog.select(2);
        requestStack.clear();

        book.remove(other);
        requestStack.assertOne(CrafterListEntry.removed(other.id(), 2));

        dialog.leave();
        requestStack.assertLast(ExchangeLeaved.accepted());
        assertFalse(player.interactions().busy());

        // Only the public mode state is sent to the map
        requestStack.clear();
        service.refresh(other);
        requestStack.assertAll(fr.quatrevieux.araknemu.network.game.out.job.CraftPublicMode.crafter(other.id(), Collections.singletonList(101)));
    }

    @Test
    void entryPacket() throws Exception {
        GameJob job = crafter(other);
        SpriteInfo sprite = other.player().spriteInfo();

        assertEquals(
            "EJ+2;" + other.id() + ";" + other.player().name() + ";1;" + other.player().position().map() + ";1;" +
                sprite.race().ordinal() + ";" + sprite.gender().ordinal() + ";" + sprite.colors().toHexString(",") + ";" + sprite.accessories() + ";0,2",
            CrafterListEntry.added(other.player(), job, true).toString()
        );
        assertEquals("EJ-2;5", CrafterListEntry.removed(5, 2).toString());
    }

    @Test
    void skillAndHandler() throws Exception {
        crafter(other);
        OpenCrafterBook skill = new OpenCrafterBook(service);
        InteractiveObject object = new InteractiveObject(player.map().get(100), new InteractiveObjectTemplate(7035, "Livre", new int[] {170}, 0, 0, 0), executor);

        assertEquals(170, skill.id());
        assertTrue(skill.start(player, object));
        assertInstanceOf(CrafterBookDialog.class, player.interactions().get(CrafterBookDialog.class));
        assertFalse(skill.start(player, object));

        requestStack.clear();
        new ListCrafters().handle(session, new CrafterListRequest(2));
        requestStack.assertOne(CrafterListEntry.added(other.player(), other.player().jobs().get(Job.LUMBERJACK), true));
    }

    @Test
    void jobOptions() throws Exception {
        GameJob job = crafter(player);
        SetJobOptions handler = new SetJobOptions(jobService, service);

        handler.handle(session, new ChangeJobOptions(0, 13, 8));

        // Unknown flag and too many slots for the level
        assertEquals(5, job.options());
        assertEquals(2, job.minSlots());
        requestStack.assertOne(new JobOptions(0, job));
        requestStack.assertOne("JO0|5|2");

        PlayerJob saved = container.get(PlayerJobRepository.class).get(job.entity());
        assertEquals(5, saved.options());

        assertThrows(ErrorPacket.class, () -> handler.handle(session, new ChangeJobOptions(3, 1, 2)));
        assertEquals(ChangeJobOptions.class, handler.packet());
    }

    private CrafterBookDialog open() {
        CrafterBookDialog dialog = new CrafterBookDialog(player, book);
        player.interactions().start(dialog);

        return dialog;
    }
}
