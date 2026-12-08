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

package fr.quatrevieux.araknemu.game.player.spouse;

import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.inventory.slot.HelmetSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.RingSlot;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.out.chat.MessageSent;
import fr.quatrevieux.araknemu.network.game.out.chat.NpcMessage;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarriageServiceTest extends GameBaseCase {
    private MarriageService service;
    private ExplorationMap map;
    private ExplorationPlayer groom;
    private ExplorationPlayer bride;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        dataSet.pushItemTemplate(new ItemTemplate(MarriageService.GROOM_HAT, 16, "Chapeau du Marié", 1, Collections.emptyList(), 1, "", 0, "", 1000));
        dataSet.pushItemTemplate(new ItemTemplate(MarriageService.BRIDE_HAT, 16, "Chapeau de la Mariée", 1, Collections.emptyList(), 1, "", 0, "", 1000));
        dataSet.pushItemTemplate(new ItemTemplate(MarriageService.WEDDING_RING, 9, "Alliance", 1, Collections.emptyList(), 1, "", 0, "", 3000));

        service = new MarriageService(container.get(PlayerService.class), container.get(PlayerRepository.class), 10340, 123, 125);
        map = container.get(ExplorationMapService.class).load(10340);

        groom = explorationPlayer();
        groom.changeMap(map, 123);
        bride = new ExplorationPlayer(makeBride());
        bride.changeMap(map, 125);

        equip(groom, MarriageService.GROOM_HAT);
        equip(bride, MarriageService.BRIDE_HAT);
        requestStack.clear();
    }

    private GamePlayer makeBride() throws Exception {
        Player entity = dataSet.pushPlayer(new Player(20, 10020, 2, "Alice", Race.CRA, Gender.FEMALE, new Colors(-1, -1, -1), 1, new DefaultCharacteristics(), new Position(10340, 125), EnumSet.allOf(ChannelType.class), 0, 0, Integer.MAX_VALUE, 0, new Position(10340, 125), 0, 1));
        GameSession session = server.createSession();
        GameAccount account = new GameAccount(new Account(entity.accountId(), "ACCOUNT_20", "test", "ACCOUNT_20", EnumSet.noneOf(fr.quatrevieux.araknemu.common.account.Permission.class), "", ""), container.get(AccountService.class), 2);
        account.attach(session);

        return container.get(PlayerService.class).load(session, session.account(), 20);
    }

    private void equip(ExplorationPlayer player, int hat) {
        ItemService items = container.get(ItemService.class);

        player.inventory().add(items.create(hat), 1, HelmetSlot.SLOT_ID);
        player.inventory().add(items.create(MarriageService.WEDDING_RING), 1, RingSlot.RING2);
    }

    @Test
    void ready() {
        assertTrue(service.ready(groom));
        assertTrue(service.ready(bride));
    }

    @Test
    void notReadyOnBadCell() {
        groom.changeCell(124);

        assertFalse(service.ready(groom));
    }

    @Test
    void notReadyWithoutHat() {
        groom.inventory().bySlot(HelmetSlot.SLOT_ID).get().unequip();

        assertFalse(service.ready(groom));
    }

    @Test
    void notReadyWhenMarried() {
        groom.player().properties().spouse().marry(42);

        assertFalse(service.ready(groom));
    }

    @Test
    void notReadyOnOtherMap() throws Exception {
        MarriageService other = new MarriageService(container.get(PlayerService.class), container.get(PlayerRepository.class));

        assertFalse(other.ready(groom));
    }

    @Test
    void startWithoutPartner() {
        bride.changeCell(124);
        requestStack.clear();

        assertFalse(service.start(groom, -1));
        requestStack.assertEmpty();
    }

    @Test
    void successfulCeremony() {
        assertTrue(service.start(groom, -1));
        requestStack.assertOne(new GameActionResponse("", ActionType.MARRIAGE_ASK, groom.id(), groom.id() + "," + bride.id() + ",-1"));
        requestStack.assertOne(new NpcMessage(-1, "Prêtre", "Bob acceptez-vous d'épouser Alice ?"));

        service.accept(bride); // Not asked: ignored
        service.accept(groom);
        requestStack.assertOne(new GameActionResponse("", ActionType.MARRIAGE_ASK, bride.id(), bride.id() + "," + groom.id() + ",-1"));

        service.accept(bride);
        requestStack.assertOne(new GameActionResponse("", ActionType.MARRIAGE_ACCEPT, groom.id(), groom.id() + "," + bride.id() + ",-1"));
        requestStack.assertOne(new NpcMessage(-1, "Prêtre", "Je déclare Bob et Alice unis par les liens sacrés du mariage."));
        requestStack.assertOne(new MessageSent(bride.player(), ChannelType.MESSAGES, "Oui", ""));

        assertEquals(bride.id(), groom.player().properties().spouse().id());
        assertEquals(groom.id(), bride.player().properties().spouse().id());
        assertSame(bride.player(), service.onlineSpouse(groom.player()).get());
        assertEquals("Alice", service.spouse(groom.player()).get().name());

        // The ceremony is ended
        requestStack.clear();
        service.accept(bride);
        requestStack.assertEmpty();
    }

    @Test
    void refuse() {
        service.start(groom, -1);
        service.accept(groom);
        service.refuse(bride);

        requestStack.assertOne(new MessageSent(bride.player(), ChannelType.MESSAGES, "Non", ""));
        requestStack.assertOne(new NpcMessage(-1, "Prêtre", "Je ne déclare pas Bob et Alice unis par les liens sacrés du mariage, tant pis !"));
        requestStack.assertOne(new GameActionResponse("", ActionType.MARRIAGE_REFUSE, groom.id(), groom.id() + "," + bride.id() + ",-1"));
        assertFalse(groom.player().properties().spouse().married());
        assertFalse(bride.player().properties().spouse().married());
    }

    @Test
    void partnerNotReadyAnymore() {
        service.start(groom, -1);
        service.accept(groom);
        bride.changeCell(124);
        service.accept(bride);

        requestStack.assertOne(new GameActionResponse("", ActionType.MARRIAGE_REFUSE, groom.id(), groom.id() + "," + bride.id() + ",-1"));
        assertFalse(groom.player().properties().spouse().married());
    }

    @Test
    void divorceOnlineSpouse() {
        groom.player().properties().spouse().marry(bride.id());
        bride.player().properties().spouse().marry(groom.id());

        service.divorce(groom.player());

        assertFalse(groom.player().properties().spouse().married());
        assertFalse(bride.player().properties().spouse().married());
        requestStack.assertLast(new Information(MarriageService.MARRIAGE_CANCELLED_MESSAGE, "Alice"));
    }

    @Test
    void divorceOfflineSpouse() throws Exception {
        Player offline = dataSet.pushPlayer(dataSet.createPlayer(30));
        offline.setSpouseId(groom.id());
        container.get(PlayerRepository.class).save(offline);
        groom.player().properties().spouse().marry(30);

        assertFalse(service.onlineSpouse(groom.player()).isPresent());
        assertEquals("PLAYER_30", service.spouse(groom.player()).get().name());

        service.divorce(groom.player());

        assertFalse(groom.player().properties().spouse().married());
        assertEquals(0, container.get(PlayerRepository.class).get(new Player(30)).spouseId());
        requestStack.assertLast(new Information(MarriageService.MARRIAGE_CANCELLED_MESSAGE, "PLAYER_30"));
    }

    @Test
    void notMarried() {
        assertFalse(service.spouse(groom.player()).isPresent());
        assertFalse(service.onlineSpouse(groom.player()).isPresent());

        service.divorce(groom.player());
        requestStack.assertEmpty();
    }
}
