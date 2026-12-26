# Architecture of the emulator

This page explains how the emulator is organised: what each part does, which kind of data it handles, and how a
packet sent by the client becomes a change in the game. Read it before your first contribution, then keep it at hand
as a map of the code. The rules to follow when contributing are in [CONTRIBUTING.md](../CONTRIBUTING.md).

All the classes are under `src/main/java/fr/quatrevieux/araknemu`, and the tests mirror the same packages under
`src/test/java`.

## Contents

- [Overview](#overview)
- [Packages](#packages)
- [Boot, modules and services](#boot-modules-and-services)
- [Data layer](#data-layer)
- [Network and packets](#network-and-packets)
- [Game logic: services and domain objects](#game-logic-services-and-domain-objects)
- [Events and listeners](#events-and-listeners)
- [Exploration: interactions and game actions](#exploration-interactions-and-game-actions)
- [Fight system](#fight-system)
- [Admin commands and scripts](#admin-commands-and-scripts)
- [Tests](#tests)
- [Where to find what](#where-to-find-what)

## Overview

Dofus 1.29 uses two servers, and the emulator implements both:

- the **authentication server** (`realm`): the client logs in, then chooses a game server;
- the **game server** (`game`): the world, the characters, the fights...

Both can run in the same process (the default), or in separate processes linked by an internal bus, so that one
authentication server serves several game servers (see [Several game servers](multi-server.md)).

The code is organised in layers. Each layer only knows the layers below it:

```
 Client  <── TCP, text packets ──>  network  (packets and their parsers / formatters)
                                       │
                                    handlers (one per incoming packet: the "controllers")
                                       │
                                    services and domain objects  (all the rules of the game)
                                       │                   │
                                  repositories        event dispatchers ──> listeners ──> outgoing packets
                                       │
                                    database
```

## Packages

| Package    | Role                                                                                                   |
|------------|--------------------------------------------------------------------------------------------------------|
| `core`     | The framework of the emulator, without any game rule                                                  |
| `common`   | Objects shared by the authentication and the game servers (accounts, sessions)                         |
| `data`     | Database access: entities, repositories, transformers, constants and value objects                    |
| `network`  | The packets: incoming packets and their parsers, outgoing packets and their formatters                 |
| `realm`    | The logic of the authentication server                                                                 |
| `game`     | The logic of the game server: services, domain objects, handlers, listeners                            |
| `util`     | Small tools (splitters, escaping, random strings, bit sets...)                                         |

### `core`

| Package          | Role                                                                                              |
|------------------|---------------------------------------------------------------------------------------------------|
| `core.config`    | Configuration reading (`config.ini`, with environment variables `${VAR:-default}`)               |
| `core.dbal`      | Database connections (MySQL / MariaDB, SQLite for the tests), query executors, base repository interfaces |
| `core.di`        | The dependency injection container, and the modules which configure it                          |
| `core.event`     | The event dispatcher and the listeners                                                            |
| `core.network`   | Network server (Netty), sessions, packet parsing and dispatching, internal bus between the servers |
| `core.scripting` | Loading of the Groovy scripts (admin commands, AI), with hot reload                              |

### `data`

| Package          | Role                                                                                              |
|------------------|---------------------------------------------------------------------------------------------------|
| `data.constant`  | Constants and enums stored in the database (effects, characteristics, alignments...)            |
| `data.value`     | Immutable value objects (position, geolocation, dimensions...)                                    |
| `data.transformer` | Transformers shared by the living and world data                                               |
| `data.living`    | **Dynamic data**, changed by the game: accounts, players, items of the players, guilds, prisms...  |
| `data.world`     | **Static data** of the universe, read only: maps, items templates, monsters, spells, NPCs, quests... |

`data.living` and `data.world` share the same structure:

- `entity`: the objects representing a row of the database, organised in sub packages by theme;
- `repository`: the interfaces of the repositories, and their implementations in `repository.implementation`;
- `transformer`: the transformers of the complex columns;
- `constraint` (living only): validation of the data entered by a player, like a form (e.g. the name of a character).

### `network`

| Package          | Role                                                                                              |
|------------------|---------------------------------------------------------------------------------------------------|
| `network.in` / `network.out` | Packets shared by both servers (ping, queue position, server messages)                |
| `network.realm`  | Packets and session of the authentication server                                                 |
| `network.game`   | Packets and session of the game server, organised by theme (`in.object`, `out.fight`...)        |

### `game`

The game package is organised by domain. The main ones:

| Package             | Domain                                                                                         |
|---------------------|------------------------------------------------------------------------------------------------|
| `game.account`      | Game accounts, characters list and creation, banishment                                        |
| `game.player`       | The character: characteristics, inventory, spells, experience, alignment, energy, pets...     |
| `game.exploration`  | The character on a map: maps and cells, NPCs and dialogs, interactions, exchanges, zaaps, houses... |
| `game.fight`        | The fight engine: builders, types, states, turns, spells and effects, AI, rewards             |
| `game.item`         | Items: templates, effects, item types, inventory, item sets                                    |
| `game.monster`      | Monster templates, groups, spawns and environment                                              |
| `game.spell`        | Spell templates and levels                                                                     |
| `game.job`          | Jobs, harvest, craft, smithmagic                                                               |
| `game.quest`        | The quest engine                                                                               |
| `game.guild`, `game.party`, `game.chat`, `game.mount`, `game.mountpark`, `game.marketplace`, `game.conquest` | The other features |
| `game.condition`    | The conditions of the dialogs, items, triggers (e.g. `PL>50&PO=123`)                           |
| `game.admin`        | The admin console and its commands                                                             |
| `game.handler`      | The handlers of the incoming packets, organised by theme, and their loaders                    |
| `game.listener`     | The listeners not attached to a specific domain (saving, kicking, map and fight synchronisation) |
| `game.trace`        | Traces of the actions of the players (exchanges, drops...)                                     |

## Boot, modules and services

`Araknemu` (the main class) reads the configuration, builds the dependency injection container, then boots the
services: `RealmService` for the authentication server, `GameService` for the game server.

The container is configured by **modules** (`ContainerModule`):

- `RealmModule` and `GameModule` declare the services of each server;
- `SqlLivingRepositoriesModule` and `SqlWorldRepositoriesModule` declare the repositories, and choose their implementation.

Each module declares its items with the `ContainerConfigurator`:

```java
configurator.persist(
    PrisonService.class,
    container -> new PrisonService(
        container.get(PrisonerRepository.class),
        container.get(GameConfiguration.class)
    )
);
```

- `persist` creates a single instance, the first time it is requested: this is the normal way to declare a service;
- `factory` creates a new instance each time it is requested.

When booting, `GameService` preloads the services implementing `PreloadableService` (e.g. the maps, the items, the
spells are loaded at startup), and registers the listeners of the services implementing `EventsSubscriber` on the
global dispatcher. Both lists are given to the `GameService` constructor in `GameModule`: add your service there if
it needs a preload or listeners. The order of the preload list matters when a service needs the data of another.

When two services need each other, the circular dependency is broken by a lazy access:
`() -> container.get(OtherService.class)`.

The configuration is read by typed objects (`GameConfiguration`, `RealmConfiguration`...): each option has a default
value, and is documented in `config.ini.dist`.

## Data layer

The data management is deliberately low level: it is not an ORM. The relations between the objects are built by the
game services, not by the data layer.

### Entities

An entity is a plain container of the data of one row: fields, getters, and setters for the fields that can change.

- It does not handle any relation: it stores the foreign keys (ids), never the related entities.
- The constant fields (primary key, values which never change) are `final`. With an auto increment primary key, a
  `withId()` method returns a copy of the entity with the generated id: the id itself is never modifiable.
- A constructor initialises all the fields. Other constructors may add default values, to simplify the creation of
  the entity, or keep the compatibility with the tests.
- Entities have no logic, so they are not tested.

Create an entity as complete as possible from the start, with all the fields that will be needed: changing an
entity later (database, repository, tests, data scripts) is costly.

### Repositories

A repository manages one entity, and is the only one to manage it. It contains the queries reading and writing this
entity.

- Each repository has an **interface** containing all its methods, extending `Repository` (read only data) or
  `MutableRepository` (data changed by the game). Only the interface is visible outside: the implementation is in
  `repository.implementation`, with the default (package) visibility.
- A repository implements only the methods that are actually used. Do not add a method "just in case".
- Two implementations exist:
  - `sql`: the real implementation, with SQL queries;
  - `local`: a cache in memory over the SQL implementation, only for some static data (item templates, NPCs, areas...).
- The implementation is chosen by the repositories module.

An SQL repository:

- declares an inner `Loader` building the entity from a `ResultSet` (with transformers if needed), and filling the
  generated keys after an insert;
- implements `initialize()` (create table) and `destroy()` (drop table), used by the tests on SQLite;
- uses **prepared queries for all the parameters. Concatenating values into a query is forbidden.**
- does not cache anything: a cache is another repository, delegating to the SQL one.

A cache repository must be fully transparent: same data, same behaviour, everything delegated to the real
repository. Use a cache sparingly: it can cause bugs, synchronisation problems and memory leaks, so never use one on
dynamic data. MySQL is fast enough when it is used wisely.

### Transformers

A transformer converts a complex column to a Java object and back. It avoids creating many tables for structured
values. For example, `ItemEffectsTransformer` parses and serialises the effects of an item, and
`CharacteristicsTransformer` the characteristics of a monster or a player.

### Database schema

- The MySQL schema of a new installation is `resources/db/000-init_mysql.sql`: update it when a table or a column
  is added.
- The tests do not use MySQL: each repository creates its table on SQLite with `initialize()`.
- The game data (maps, items, monsters...) are not provided with the emulator, only the structure.

### Adding an entity

1. Create the entity, with all the needed fields.
2. Create the repository interface, with the methods that will be used.
3. Create the SQL implementation.
4. Register the implementation in the repositories module.
5. Test the repository: every method must be tested.
6. Test the module: the repository must be correctly instantiated.
7. If relevant, create a cache repository, test it and register it in the module.
8. Add the table to `resources/db/000-init_mysql.sql`.

## Network and packets

### The Dofus 1.29 protocol

Dofus 1.29 uses a text protocol over TCP. Incoming packets end with `\n\0`, outgoing packets end with `\0`. Packets
have no maximum length.

A packet starts with a **header**, the equivalent of a command: 2 to 5 letters, case sensitive (`WC` and `Wc` are
different packets). As the header has neither a fixed length nor a separator, the parser looks for the longest known
header with a dictionary tree (`AggregatePacketParser`): one level per letter.

In general (not always!), the first letter of the header is the domain, the second one is the action, and the third
one, if any, specifies the action. For example `GKK` and `GKE`: `G` for a game action, `K` for the acknowledgement of
an action, then `K` for a success or `E` for a cancellation.

| Letter | Domain                     | Letter | Domain              |
|--------|----------------------------|--------|---------------------|
| `H`    | Connection to the server   | `O`    | Objects (items)     |
| `A`    | Account and current character | `F`, `i` | Friends, enemies |
| `B`    | Basic actions              | `J`    | Jobs                |
| `G`    | Game actions               | `E`    | Exchanges           |
| `c`    | Chat                       | `h`, `s` | Houses, chests    |
| `D`    | NPC dialogs                | `e`    | Emotes              |
| `I`    | World information          | `g`    | Guilds              |
| `S`    | Spells                     | `W`    | Zaaps               |
| `f`    | Fights                     | `Q`    | Quests              |
| `P`    | Parties                    | `R`    | Mounts              |

Incoming and outgoing packets do not always match.

The data follow the header, without a single format, but with usual patterns:

- the first character is often `K` for a success and `E` for an error, sometimes followed by an error code
  (`AAEa`: the name of the new character is already used);
- the sections are separated by `|`, then the sub sections by `;`, `,` and `~` (e.g. `GDM|123|456|key` for the
  data of the map 123). Some packets use `;` instead of `|`, and some have a `|` right after the header;
- in the lists changing the objects of the game, each section starts with a modifier: `+` to add, `-` to remove,
  `~` to update;
- small numbers are written in decimal, bigger ones often in hexadecimal or in the base 64 of the client.

The packets may be encrypted by the client (XOR and its own base 64): this is not supported.

### Outgoing packets

Each outgoing packet is a class of a `network.*.out` package. It is immutable, and its `toString()` method formats
the packet from Java objects. Static factory methods can simplify its creation (e.g. `Error.cantDoOnCurrentState()`).

### Incoming packets

Each incoming packet is a class of a `network.*.in` package. It implements `Packet`, is immutable, and declares an
inner `Parser` class implementing `SinglePacketParser`: the parser converts the data of the packet to Java values,
and throws an exception if the packet is malformed. The parser is registered in the `ParserLoader` of its server
(`GameParserLoader` or the realm one).

### Packet handlers

The handlers (`game.handler`, `realm.handler`) are the entry points of the application, like the controllers of a
web application. A handler is bound to one packet class, receives the packet and the session, validates the data,
calls the services, and answers to the client.

- A handler is stateless: it only receives services in its constructor. It is a bridge between the client and the services.
- Handlers are grouped by domain (which may differ from the domain of the packet), and registered in the loaders of
  `game.handler.loader`.
- The state of the session is checked by the base class of the handler:
  - `AbstractLoggedPacketHandler`: an account is logged in;
  - `AbstractPlayingPacketHandler`: a character is selected;
  - `AbstractExploringPacketHandler`: the character is on a map (not in a fight);
  - `AbstractFightingPacketHandler`: the character is fighting;
  - `EnsureInactiveFight`, `EnsureFightingOrSpectator`, `ExploringOrFightingSwitcher`: other checks.

  Admin handlers are registered by the `AdminLoader`.
- Errors are handled with exceptions:
  - `ErrorPacket`: sends an error packet and stops the handling;
  - `CloseImmediately`: closes the session without packet;
  - `CloseWithPacket`: sends a packet, then closes the session.

### Sending packets

The rules are strict:

- **Never send a packet as a string**: a packet is always an object of a `out` package.
- The answer to an incoming packet is sent by its handler.
- The packets synchronising the client with a change of the server are sent by the listeners.
- Only a few kinds of classes send packets: handlers, listeners, interactions and game actions, fight effect handlers.

### Handling a new packet

1. Create the incoming packet and its parser, and register the parser in the `ParserLoader`.
2. Test the parser, including the errors, and complete the test of the `ParserLoader`.
3. Create the outgoing packet and test it, even if it only returns a constant.
4. Create the handler, test it (functional test), and register it in its loader. Test the loader.
5. Run all the tests, check the coverage, and test in game.

## Game logic: services and domain objects

The services and the domain objects are the heart of the emulator: they contain all the rules of the game. They are
between the network (handlers and packets) and the database (entities and repositories). The handlers call them, and
they call the repositories and dispatch events.

### Services

A service is to the domain objects what a repository is to the entities: it creates, loads and manages them. A
service is unique in the application, and is not stateless (it may keep the loaded objects, like the maps).

- It receives the repositories of its domain, and if needed the dispatcher and the configuration. It should not
  depend on the services of other domains: the domains communicate with events.
- Initialisation at startup: implement `PreloadableService` (e.g. `ExplorationMapService` preloads the maps).
- Listeners: implement `EventsSubscriber` to register listeners on the global dispatcher.
- Registration: declare it in `GameModule` (or `RealmModule`) with `persist`, then add it to the preload or
  subscriber lists of `GameService` if needed.

### Domain objects

The domain objects are created by a service. They wrap the entities with their relations, and contain the methods
which make the object live: most of the rules are implemented in the domain objects. The services rather handle the
interactions between the objects, and the actions on collections. For example, equipping an item is done by the
inventory of the player, while creating or loading the item is done by `ItemService`.

The domain objects may keep a reference to their service, and are not stateless.

### The character and its states

A character goes through several objects, depending on what the player does:

| Object               | Created when                | Role                                                       |
|----------------------|-----------------------------|------------------------------------------------------------|
| `GameAccount`        | The account logs in         | Account, rights, characters list                           |
| `GamePlayer`         | A character is selected     | The character itself: characteristics, inventory, spells... |
| `ExplorationPlayer`  | The character is on a map   | Position, interactions and game actions on the map         |
| `PlayerFighter`      | The character joins a fight | The character as a fighter: life, turn points, buffs       |

The `GameSession` gives the current state: `account()`, `player()`, `exploration()`, `fighter()` or `spectator()`.

## Events and listeners

The domains communicate through events, dispatched to listeners. There are several dispatchers:

- the **global dispatcher** (`ListenerAggregate`), for the events of the server (a player logged in, the server is
  shutting down...): the services register their listeners with `EventsSubscriber`;
- a dispatcher on each **player** (`GamePlayer`, `ExplorationPlayer`), each **map** (`ExplorationMap`) and each
  **fight** (`Fight`, and each fighter): their listeners are added when the object is created, mainly by the service
  creating it (e.g. `PlayerService` adds `SendLifeChanged`, `SendStats`... on each player).

A listener reacts to one event class. Most listeners synchronise the client: when the life of a character changes,
the domain object dispatches an event, and a listener sends the packet. This way the domain objects never depend on
the network.

The events are in the `event` package of their domain (e.g. `game.player.event`), the listeners in its `listener`
package or in `game.listener`.

## Exploration: interactions and game actions

### Interactions

An interaction is what the character does with the other objects of the world: an exchange, a dialog with an NPC, a
craft, a challenge request... A character has only one interaction at a time: it must be stopped before starting
another one, and the other players cannot interact with a busy character (e.g. no challenge request during an
exchange). Depending on its type, an interaction can be started and stopped, and a request can be accepted or declined.

The interactions are in `game.exploration.interaction`. They can be started by a game action, or directly by a handler.

### Game actions

Game actions (`GA` packets) are the actions of the character: moving, using an interactive object, attacking a
monster group, challenging a player... They exist in exploration and in fight, but are separated in the emulator.

In exploration, the actions are created by `ExplorationActionRegistry`, and queued by `ActionQueue`:

- a **non blocking** action is applied immediately;
- a **blocking** action (e.g. a move) delays the next actions until it ends. If it is cancelled, the queued actions
  are cancelled too.

### Data driven behaviours

A large part of the game is described by data, and implemented by small classes with a factory:

| Mechanism                | Package                                         | Data                                   |
|--------------------------|-------------------------------------------------|----------------------------------------|
| Conditions               | `game.condition`, and the domains declaring theirs | Dialogs, items, triggers, drops      |
| NPC dialog actions       | `game.exploration.npc.dialog.action`           | `NPC_RESPONSE_ACTION`                  |
| Map cell triggers        | `game.exploration.map.cell.trigger.action`     | `MAP_TRIGGER`                          |
| Interactive objects      | `game.exploration.interactive`                 | Interactive objects and skills         |
| Item use effects         | `game.item.effect.use`                         | Effects of the item templates          |

The available conditions, actions and triggers are listed in the [data reference](data-reference.md): keep it up to
date when adding one.

## Fight system

The fight is a large part of the game. Once a character is in a fight, no other interaction is possible.

### Creating a fight

A fight needs at least two teams, a map and a **type**. The type (`game.fight.type`: PvM, PvP, challenge, tax
collector, prism) defines the configuration of the fight (can it be cancelled? placement time? rewards?) and the
actions at its end. Each type has a builder (`game.fight.builder`).

Once created, **modules** (`game.fight.module`) are registered on the fight to complete it: effects, AI, states,
invocations, launched spells... Then the fight is added to the map, and goes through its states.

### Fight states

| State        | Role                                                                                          |
|--------------|-----------------------------------------------------------------------------------------------|
| `NullState`      | During the creation: does nothing                                                         |
| `InitialiseState`| Initialises the fight, then goes to the next state                                        |
| `PlacementState` | The fighters choose their cell, and other players can join the fight                      |
| `ActiveState`    | The fight is running: turns, moves, spells                                                |
| `FinishState`    | The fight is over: the rewards are given, and the fighters go back to the exploration      |

### Turns and fight actions

When a turn starts, the action and movement points of the fighter are reset, and the effects of the start of the
turn are applied (poisons...). The fighter can then do three kinds of actions: move, cast a spell, or use a close
combat weapon. The turn ends once the current action is finished.

Each action goes through three steps:

1. **Validation**: is the action possible in this context?
2. **Start**: the action is started and consumes its points. The start determines the success, critical hit or
   failure, and the animation begins.
3. **End**: the effects are applied: the fighter moves (and triggers the traps), or the effects of the spell are applied.

### Spell effects and buffs

Applying a spell follows this pattern:

1. The area of effect is resolved: the list of the targeted cells.
2. With these cells and the targets of the spell, the list of the targeted fighters is built.
3. With both, and the cast parameters (spell, effect, target cell, caster), an effect scope is created.
4. An effect handler is resolved from the effect id.
5. If the effect has a duration, a buff is applied; else the handler applies the effect directly.

The effect handler (`game.fight.castable.effect.handler`) applies the effect to each target. For a buff, it also
defines what to do on each hook of the buff (start of turn, damage received...). For example, a poison applies its
damage at the start of the turn, and ends the turn if the target dies.

To create a new spell effect:

1. Create the effect handler.
2. Register it in a fight module: `CommonEffectsModule` for a simple effect without dependency, or a new module if it
   needs events or dependencies.
3. Test the handler, the module if created, and the effect in game conditions with
   `game.fight.castable.effect.FunctionalTest`.

### AI and rewards

- The monsters are played by the AI (`game.fight.ai`): actions, simulation of the spells, memory. Custom AI can be
  written in Groovy scripts (`scripts/ai`).
- At the end of the fight, the rewards (`game.fight.ending.reward`) are computed: experience, kamas, drops (shared
  between the winners), honour.

## Admin commands and scripts

- The admin console (`game.admin`) is opened from the client. The commands are classes registered in `AdminModule`,
  organised by context (account, player, server, debug...).
- Commands and fighter AI can also be written in Groovy, in the `scripts` folder, without rebuilding the emulator
  (`core.scripting`, with hot reload).
- The admin command list is in the [data reference](data-reference.md).

## Tests

Tests are a key part of the quality of the emulator. They are another view on the code, and show how it is used:
**all added or changed code must be tested**. A small framework simplifies writing them:

| Class                 | Use                                                                                          |
|-----------------------|----------------------------------------------------------------------------------------------|
| `DatabaseTestCase`    | Test of a repository, on a SQLite database                                                   |
| `GameBaseCase`        | Test of the game: builds the whole game with its container, a temporary database and a fake network |
| `FightBaseCase`       | Extends `GameBaseCase` with helpers to create fights                                         |
| `FunctionalTest` classes | Full scenarios (e.g. `game.fight.castable.effect.FunctionalTest` for the spell effects)   |
| `AiBaseCase`, `CommandTestCase` | Tests of the AI and of the admin commands                                          |

With `GameBaseCase`:

- override `setUp()` (calling `super.setUp()`) to push the data and create the tested object; the database and the
  application are destroyed after each test;
- create characters with `gamePlayer()`, `explorationPlayer()`, `makeOtherPlayer()`...;
- check the sent packets with `requestStack` (`assertLast()`, `assertAll()`, `assertEmpty()`...).

The data of the tests are created with `GameDataSet` (built on `TestingDataSet`):

- `declare`: binds an entity to its repository (required before using the entity);
- `use`: initialises the repository and creates the table;
- `push`: adds an entity to the database, optionally with an identifier to get it back later;
- `get`: gets back an entity pushed with an identifier;
- `refresh`: reloads an entity from the database;
- many `push...()` helpers create usual data (maps, spells, items, monsters...), reusable between the tests.

## Where to find what

| I want to...                                   | Look at                                                              |
|------------------------------------------------|----------------------------------------------------------------------|
| Add a configuration option                     | `GameConfiguration`, and document it in `config.ini.dist`           |
| Add a table or a column                        | The entity and its repository in `data`, `resources/db/000-init_mysql.sql` |
| Handle a new packet                            | `network.game.in` / `out`, `GameParserLoader`, `game.handler` and its loader |
| Add a service                                  | Its domain package in `game`, `GameModule`                           |
| Add a condition                                | `game.condition` (or the `...Conditions` class of the domain), registered in `GameModule` |
| Add an NPC dialog action                       | `game.exploration.npc.dialog.action`, registered in `GameModule`    |
| Add a map trigger action                       | `game.exploration.map.cell.trigger.action`                           |
| Add a spell effect                             | `game.fight.castable.effect.handler`, a fight module                 |
| Add an admin command                           | `game.admin`, `AdminModule` (or a Groovy script in `scripts/commands`) |
| Send a client message (`Im` packet)            | `network.game.out.info.Error` and `Information`                      |
