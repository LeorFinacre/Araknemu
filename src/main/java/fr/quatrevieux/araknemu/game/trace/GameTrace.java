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

import fr.quatrevieux.araknemu.core.event.EventsSubscriber;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.account.AccountCharacter;
import fr.quatrevieux.araknemu.game.account.event.CharacterCreated;
import fr.quatrevieux.araknemu.game.account.event.PlayerDeleted;
import fr.quatrevieux.araknemu.game.event.GameSaved;
import fr.quatrevieux.araknemu.game.event.GameStarted;
import fr.quatrevieux.araknemu.game.event.GameStopped;
import fr.quatrevieux.araknemu.game.event.SavingGame;
import fr.quatrevieux.araknemu.game.event.ShutdownScheduled;
import fr.quatrevieux.araknemu.game.exploration.event.MapChanged;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.ExchangeAccepted;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsBought;
import fr.quatrevieux.araknemu.game.exploration.exchange.event.StoreItemsSold;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.event.FightCancelled;
import fr.quatrevieux.araknemu.game.fight.event.FightCreated;
import fr.quatrevieux.araknemu.game.fight.event.FightStarted;
import fr.quatrevieux.araknemu.game.fight.event.FightStopped;
import fr.quatrevieux.araknemu.game.fight.fighter.Fighter;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.item.Item;
import fr.quatrevieux.araknemu.game.marketplace.GameMarketplace;
import fr.quatrevieux.araknemu.game.marketplace.MarketplaceListing;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemAdded;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemBought;
import fr.quatrevieux.araknemu.game.marketplace.event.MarketplaceItemTakenBack;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.event.GameJoined;
import fr.quatrevieux.araknemu.game.player.event.PlayerLoaded;
import fr.quatrevieux.araknemu.game.player.experience.event.PlayerLevelUp;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Trace the actions of the players and the behavior of the server, for debugging purpose
 *
 * Each category of traces is written by its own logger, named "araknemu.trace.[category]",
 * and can be enabled or disabled in the configuration (see {@link GameConfiguration.TraceConfiguration})
 */
public final class GameTrace implements EventsSubscriber {
    /**
     * Prefix of the names of the trace loggers
     */
    public static final String LOGGER_PREFIX = "araknemu.trace.";

    private final GameConfiguration.TraceConfiguration configuration;
    private final Function<String, Logger> loggers;

    /**
     * @param configuration The trace configuration
     * @param loggers Get the logger of a category
     */
    public GameTrace(GameConfiguration.TraceConfiguration configuration, Function<String, Logger> loggers) {
        this.configuration = configuration;
        this.loggers = loggers;
    }

    public GameTrace(GameConfiguration.TraceConfiguration configuration) {
        this(configuration, GameTrace::logger);
    }

    @Override
    public Listener[] listeners() {
        final List<Listener> listeners = new ArrayList<>();

        if (configuration.server()) {
            server(loggers.apply("server"), listeners);
        }

        if (configuration.character()) {
            final Logger logger = loggers.apply("character");

            listeners.add(new AbstractTraceListener<CharacterCreated>(CharacterCreated.class) {
                @Override
                public void on(CharacterCreated event) {
                    logger.info("Character created : {}", character(event.character()));
                }
            });

            listeners.add(new AbstractTraceListener<PlayerDeleted>(PlayerDeleted.class) {
                @Override
                public void on(PlayerDeleted event) {
                    logger.info("Character deleted : {}", character(event.character()));
                }
            });
        }

        if (configuration.fight()) {
            final Logger logger = loggers.apply("fight");

            listeners.add(new AbstractTraceListener<FightCreated>(FightCreated.class) {
                @Override
                public void on(FightCreated event) {
                    fightCreated(logger, event.fight());
                }
            });
        }

        if (playerTraced()) {
            listeners.add(new AbstractTraceListener<PlayerLoaded>(PlayerLoaded.class) {
                @Override
                public void on(PlayerLoaded event) {
                    playerLoaded(event.player());
                }
            });
        }

        return listeners.toArray(new Listener[0]);
    }

    /**
     * Get the trace logger of a category
     *
     * @param category The category name
     */
    public static Logger logger(String category) {
        return LogManager.getLogger(LOGGER_PREFIX + category);
    }

    private void server(Logger logger, List<Listener> listeners) {
        listeners.add(new AbstractTraceListener<GameStarted>(GameStarted.class) {
            @Override
            public void on(GameStarted event) {
                logger.info("Game server started");
            }
        });

        listeners.add(new AbstractTraceListener<GameStopped>(GameStopped.class) {
            @Override
            public void on(GameStopped event) {
                logger.info("Game server stopped");
            }
        });

        listeners.add(new AbstractTraceListener<SavingGame>(SavingGame.class) {
            @Override
            public void on(SavingGame event) {
                logger.info("Saving the game");
            }
        });

        listeners.add(new AbstractTraceListener<GameSaved>(GameSaved.class) {
            @Override
            public void on(GameSaved event) {
                logger.info("Game saved");
            }
        });

        listeners.add(new AbstractTraceListener<ShutdownScheduled>(ShutdownScheduled.class) {
            @Override
            public void on(ShutdownScheduled event) {
                logger.info("Shutdown scheduled in {}", event.delay());
            }
        });
    }

    /**
     * Check if at least one category of traces of the players is enabled
     */
    private boolean playerTraced() {
        final boolean[] categories = {
            configuration.connection(),
            configuration.character(),
            configuration.map(),
            configuration.exchange(),
            configuration.marketplace(),
        };

        for (boolean enabled : categories) {
            if (enabled) {
                return true;
            }
        }

        return false;
    }

    /**
     * Register the listeners on the loaded player
     */
    private void playerLoaded(GamePlayer player) {
        final ListenerAggregate dispatcher = player.dispatcher();

        if (configuration.connection()) {
            final Logger logger = loggers.apply("connection");

            dispatcher.add(new AbstractTraceListener<GameJoined>(GameJoined.class) {
                @Override
                public void on(GameJoined event) {
                    logger.info("[{}] Joined the game at {}", player(player), player.position());
                }
            });
        }

        if (configuration.character()) {
            final Logger logger = loggers.apply("character");

            dispatcher.add(new AbstractTraceListener<PlayerLevelUp>(PlayerLevelUp.class) {
                @Override
                public void on(PlayerLevelUp event) {
                    logger.info("[{}] Level up to {}", player(player), event.level());
                }
            });
        }

        if (configuration.map()) {
            final Logger logger = loggers.apply("map");

            dispatcher.add(new AbstractTraceListener<MapChanged>(MapChanged.class) {
                @Override
                public void on(MapChanged event) {
                    logger.info("[{}] Map changed to {} (cell {})", player(player), event.map().id(), player.position().cell());
                }
            });
        }

        if (configuration.exchange()) {
            exchange(loggers.apply("exchange"), player);
        }

        if (configuration.marketplace()) {
            marketplace(loggers.apply("marketplace"), player);
        }
    }

    private void exchange(Logger logger, GamePlayer player) {
        final ListenerAggregate dispatcher = player.dispatcher();

        dispatcher.add(new AbstractTraceListener<ExchangeAccepted>(ExchangeAccepted.class) {
            @Override
            public void on(ExchangeAccepted event) {
                logger.info(
                    "[{}] Exchange with {} : gave {} kamas and items=[{}]; received {} kamas and items=[{}]",
                    player(player),
                    event.partner(),
                    event.givenKamas(),
                    items(event.givenItems()),
                    event.receivedKamas(),
                    items(event.receivedItems())
                );
            }
        });

        dispatcher.add(new AbstractTraceListener<StoreItemsBought>(StoreItemsBought.class) {
            @Override
            public void on(StoreItemsBought event) {
                logger.info("[{}] Bought to {} : items=[{}]; price={}", player(player), event.seller(), items(event.items()), event.price());
            }
        });

        dispatcher.add(new AbstractTraceListener<StoreItemsSold>(StoreItemsSold.class) {
            @Override
            public void on(StoreItemsSold event) {
                logger.info("[{}] Sold to {} : items=[{}]; price={}", player(player), event.buyer(), items(event.items()), event.price());
            }
        });
    }

    private void marketplace(Logger logger, GamePlayer player) {
        final ListenerAggregate dispatcher = player.dispatcher();

        dispatcher.add(new AbstractTraceListener<MarketplaceItemAdded>(MarketplaceItemAdded.class) {
            @Override
            public void on(MarketplaceItemAdded event) {
                logger.info("[{}] Put on sale on {} : {}; tax={}", player(player), marketplace(event.marketplace()), listing(event.listing()), event.tax());
            }
        });

        dispatcher.add(new AbstractTraceListener<MarketplaceItemTakenBack>(MarketplaceItemTakenBack.class) {
            @Override
            public void on(MarketplaceItemTakenBack event) {
                logger.info("[{}] Taken back from {} : {}", player(player), marketplace(event.marketplace()), listing(event.listing()));
            }
        });

        dispatcher.add(new AbstractTraceListener<MarketplaceItemBought>(MarketplaceItemBought.class) {
            @Override
            public void on(MarketplaceItemBought event) {
                logger.info("[{}] Bought on {} : {}; seller account={}", player(player), marketplace(event.marketplace()), listing(event.listing()), event.listing().accountId());
            }
        });
    }

    /**
     * Trace the created fight, and register the listeners on it
     */
    private void fightCreated(Logger logger, Fight fight) {
        logger.info("[fight={}] Fight created : type={}; map={}; teams={}", fight.id(), fight.type().getClass().getSimpleName(), fight.map().id(), teams(fight.teams()));

        fight.dispatcher().add(new AbstractTraceListener<FightStarted>(FightStarted.class) {
            @Override
            public void on(FightStarted event) {
                logger.info("[fight={}] Fight started : teams={}", fight.id(), teams(fight.teams()));
            }
        });

        fight.dispatcher().add(new AbstractTraceListener<FightCancelled>(FightCancelled.class) {
            @Override
            public void on(FightCancelled event) {
                logger.info("[fight={}] Fight cancelled", fight.id());
            }
        });

        fight.dispatcher().add(new AbstractTraceListener<FightStopped>(FightStopped.class) {
            @Override
            public void on(FightStopped event) {
                logger.info(
                    "[fight={}] Fight finished after {}s : winners={}",
                    fight.id(),
                    fight.duration() / 1000,
                    teams(fight.teams().stream().filter(FightTeam::alive).collect(Collectors.toList()))
                );
            }
        });
    }

    private static String items(Map<Item, ? extends Number> items) {
        return items.entrySet().stream()
            .map(entry -> entry.getKey().template().name() + " (" + entry.getKey().template().id() + ") x" + entry.getValue())
            .collect(Collectors.joining(", "))
        ;
    }

    private static String marketplace(GameMarketplace marketplace) {
        return "marketplace " + marketplace.entity().npcTemplateId();
    }

    private static String listing(MarketplaceListing listing) {
        return listing.item().template().name() + " (" + listing.templateId() + ") x" + listing.quantity() + "; price=" + listing.price();
    }

    private static String player(GamePlayer player) {
        return "player=" + player.name() + " (" + player.id() + "); account=" + player.account().id();
    }

    private static String character(AccountCharacter character) {
        return character.character().name() + " (" + character.id() + "); level=" + character.level() + "; account=" + character.account().id();
    }

    private static String teams(List<FightTeam> teams) {
        return teams.stream()
            .map(team -> team.number() + ":" + team.fighters().stream().map(GameTrace::fighter).collect(Collectors.joining(", ", "[", "]")))
            .collect(Collectors.joining(" vs "))
        ;
    }

    private static String fighter(Fighter fighter) {
        return fighter.sprite().name() + " (" + fighter.id() + ", lvl " + fighter.level() + ")";
    }

    /**
     * Base class of the trace listeners
     *
     * Note: each listener must be declared with its own (anonymous) class,
     * because the listener aggregate keeps only one listener instance per class
     */
    private abstract static class AbstractTraceListener<E> implements Listener<E> {
        private final Class<E> event;

        private AbstractTraceListener(Class<E> event) {
            this.event = event;
        }

        @Override
        public final Class<E> event() {
            return event;
        }
    }
}
