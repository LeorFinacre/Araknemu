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

package fr.quatrevieux.araknemu.game.trace;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.Marketplace;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.ExchangeAccepted;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsBought;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsSold;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemAdded;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemBought;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemTakenBack;
import java.util.Collections;
import fr.quatrevieux.araknemu.core.event.DefaultListenerAggregate;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.arakne.utils.value.constant.Race;
import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.data.living.entity.account.Account;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.arakne.utils.value.Colors;
import fr.quatrevieux.araknemu.game.account.AccountCharacter;
import fr.quatrevieux.araknemu.game.account.AccountService;
import fr.quatrevieux.araknemu.game.account.GameAccount;
import fr.quatrevieux.araknemu.game.account.event.CharacterCreated;
import fr.quatrevieux.araknemu.game.account.event.PlayerDeleted;
import fr.quatrevieux.araknemu.game.event.SavingGame;
import fr.quatrevieux.araknemu.game.event.ShutdownScheduled;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.event.MapChanged;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.FightBaseCase;
import fr.quatrevieux.araknemu.game.fight.event.FightCancelled;
import fr.quatrevieux.araknemu.game.fight.event.FightCreated;
import fr.quatrevieux.araknemu.game.fight.event.FightStarted;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.experience.event.PlayerLevelUp;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.DefaultCharacteristics;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameTraceTest extends FightBaseCase {
    private Map<String, Logger> loggers;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        loggers = new HashMap<>();

        for (String category : new String[] {"connection", "character", "fight", "server", "map", "exchange", "marketplace"}) {
            loggers.put(category, Mockito.mock(Logger.class));
        }
    }

    private ListenerAggregate dispatcher() {
        ListenerAggregate dispatcher = new DefaultListenerAggregate();
        dispatcher.register(new GameTrace(configuration.trace(), loggers::get));

        return dispatcher;
    }

    private String describe(GamePlayer player) {
        return "player=" + player.name() + " (" + player.id() + "); account=" + player.account().id();
    }

    @Test
    void allDisabled() {
        for (String category : new String[] {"connection", "character", "fight", "server", "map", "exchange", "marketplace", "packets"}) {
            setConfigValue("trace." + category, "false");
        }

        assertEquals(0, new GameTrace(configuration.trace(), loggers::get).listeners().length);
    }

    @Test
    void server() {
        ListenerAggregate dispatcher = dispatcher();

        dispatcher.dispatch(new SavingGame());
        dispatcher.dispatch(new ShutdownScheduled(Duration.ofMinutes(5)));

        Mockito.verify(loggers.get("server")).info("Saving the game");
        Mockito.verify(loggers.get("server")).info("Shutdown scheduled in {}", Duration.ofMinutes(5));
    }

    @Test
    void character() {
        ListenerAggregate dispatcher = dispatcher();
        AccountCharacter character = new AccountCharacter(
            new GameAccount(new Account(5), container.get(AccountService.class), 1),
            new Player(12, 5, 1, "Bob", Race.ECAFLIP, Gender.MALE, new Colors(-1, -1, -1), 50, new DefaultCharacteristics())
        );

        dispatcher.dispatch(new CharacterCreated(character));
        dispatcher.dispatch(new PlayerDeleted(character));

        Mockito.verify(loggers.get("character")).info("Character created : {}", "Bob (12); level=50; account=5");
        Mockito.verify(loggers.get("character")).info("Character deleted : {}", "Bob (12); level=50; account=5");
    }

    @Test
    void player() throws Exception {
        ListenerAggregate dispatcher = dispatcher();
        GamePlayer player = gamePlayer();

        dispatcher.dispatch(new PlayerLoaded(player));
        player.dispatcher().dispatch(new GameJoined());
        player.dispatcher().dispatch(new PlayerLevelUp(5));

        Mockito.verify(loggers.get("connection")).info("[{}] Joined the game at {}", describe(player), player.position());
        Mockito.verify(loggers.get("character")).info("[{}] Level up to {}", describe(player), 5);
    }

    @Test
    void mapDisabledByDefault() throws Exception {
        ListenerAggregate dispatcher = dispatcher();
        ExplorationPlayer player = explorationPlayer();

        dispatcher.dispatch(new PlayerLoaded(player.player()));
        player.player().dispatcher().dispatch(new MapChanged(player.map()));

        Mockito.verifyNoInteractions(loggers.get("map"));
    }

    @Test
    void map() throws Exception {
        setConfigValue("trace.map", "true");

        ListenerAggregate dispatcher = dispatcher();
        ExplorationPlayer player = explorationPlayer();

        dispatcher.dispatch(new PlayerLoaded(player.player()));
        player.player().dispatcher().dispatch(new MapChanged(player.map()));

        Mockito.verify(loggers.get("map")).info("[{}] Map changed to {} (cell {})", describe(player.player()), player.map().id(), player.position().cell());
    }

    @Test
    void fight() throws Exception {
        ListenerAggregate dispatcher = dispatcher();
        Fight fight = createFight(false);

        dispatcher.dispatch(new FightCreated(fight));

        Mockito.verify(loggers.get("fight")).info(
            ArgumentMatchers.eq("[fight={}] Fight created : type={}; map={}; teams={}"),
            ArgumentMatchers.eq(1),
            ArgumentMatchers.eq("ChallengeType"),
            ArgumentMatchers.eq(10340),
            ArgumentMatchers.argThat(teams -> teams.toString().contains(" vs ") && teams.toString().contains(player.name()))
        );

        fight.dispatcher().dispatch(new FightStarted(fight));
        Mockito.verify(loggers.get("fight")).info(ArgumentMatchers.eq("[fight={}] Fight started : teams={}"), ArgumentMatchers.eq(1), ArgumentMatchers.<Object>any());

        fight.dispatcher().dispatch(new FightCancelled(fight));
        Mockito.verify(loggers.get("fight")).info("[fight={}] Fight cancelled", 1);
    }

    @Test
    void exchange() throws Exception {
        dataSet.pushItemTemplates();

        ListenerAggregate dispatcher = dispatcher();
        GamePlayer player = gamePlayer();
        Item item = container.get(ItemService.class).create(39);

        dispatcher.dispatch(new PlayerLoaded(player));
        player.dispatcher().dispatch(new ExchangeAccepted("npc 42", Collections.singletonMap(item, 2), 100, Collections.emptyMap(), 25));
        player.dispatcher().dispatch(new StoreItemsBought("npc 42", Collections.singletonMap(item, 3), 300));
        player.dispatcher().dispatch(new StoreItemsSold("npc 42", Collections.singletonMap(item, 1), 10));

        String name = item.template().name() + " (39)";

        Mockito.verify(loggers.get("exchange")).info(
            "[{}] Exchange with {} : gave {} kamas and items=[{}]; received {} kamas and items=[{}]",
            describe(player), "npc 42", 100L, name + " x2", 25L, ""
        );
        Mockito.verify(loggers.get("exchange")).info("[{}] Bought to {} : items=[{}]; price={}", describe(player), "npc 42", name + " x3", 300L);
        Mockito.verify(loggers.get("exchange")).info("[{}] Sold to {} : items=[{}]; price={}", describe(player), "npc 42", name + " x1", 10L);
    }

    @Test
    void marketplace() throws Exception {
        dataSet.pushItemTemplates();

        ListenerAggregate dispatcher = dispatcher();
        GamePlayer player = gamePlayer();
        Item item = container.get(ItemService.class).create(39);

        GameMarketplace marketplace = Mockito.mock(GameMarketplace.class);
        Mockito.when(marketplace.entity()).thenReturn(new Marketplace(546, new int[] {1}, 2, 10, 20, 72));

        MarketplaceListing listing = Mockito.mock(MarketplaceListing.class);
        Mockito.when(listing.item()).thenReturn(item);
        Mockito.when(listing.templateId()).thenReturn(39);
        Mockito.when(listing.quantity()).thenReturn(1);
        Mockito.when(listing.price()).thenReturn(500L);
        Mockito.when(listing.accountId()).thenReturn(7);

        dispatcher.dispatch(new PlayerLoaded(player));
        player.dispatcher().dispatch(new MarketplaceItemAdded(marketplace, listing, 10));
        player.dispatcher().dispatch(new MarketplaceItemTakenBack(marketplace, listing));
        player.dispatcher().dispatch(new MarketplaceItemBought(marketplace, listing));

        String description = item.template().name() + " (39) x1; price=500";

        Mockito.verify(loggers.get("marketplace")).info("[{}] Put on sale on {} : {}; tax={}", describe(player), "marketplace 546", description, 10L);
        Mockito.verify(loggers.get("marketplace")).info("[{}] Taken back from {} : {}", describe(player), "marketplace 546", description);
        Mockito.verify(loggers.get("marketplace")).info("[{}] Bought on {} : {}; seller account={}", describe(player), "marketplace 546", description, 7);
    }
}
