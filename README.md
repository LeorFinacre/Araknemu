# Araknemu, extended edition

A Dofus 1.29 server emulator, forked from [Arakne/Araknemu](https://github.com/Arakne/Araknemu).

The original project is a modular and tested base, implementing only the core features.
This fork builds the rest of the game on top of it: jobs, quests, alignments, guilds, mounts, houses, marketplaces...
Every feature is covered by automated tests, and configurable when it makes sense (see `config.ini.dist`).

Current version: **0.8.2** (git tags `vX.Y.Z`). See the [changelog](CHANGELOG.md).

## Documentation

| Page                                          | Content                                                                       |
|-----------------------------------------------|-------------------------------------------------------------------------------|
| [Features](doc/features.md)                   | Everything the server implements, by theme                                    |
| [Data reference](doc/data-reference.md)       | Conditions, dialog actions, map trigger actions, database columns, admin commands |
| [Architecture](doc/architecture.md)           | How the code is organised: packages, layers, data, network, game logic, tests |
| [Installation](doc/installation.md)           | Docker, docker-compose, local setup and environment variables                 |
| [Several game servers](doc/multi-server.md)   | One authentication server with several game servers (live, tests...)          |
| [Roadmap](doc/roadmap.md)                     | What is done and what remains, by theme                                       |
| [Changelog](CHANGELOG.md)                     | Changes of each version                                                       |

## Features at a glance

- **Social**: friends and enemies, marriage, parties, chat channels (party, guild, alignment), emotes
- **Guilds**: ranks and rights, tax collectors and their attacks, guild houses and mount parks
- **Economy**: merchant mode, marketplaces of the four cities (with an optional bot for small servers), houses and chests, trash cans
- **Mounts and pets**: riding, breeding in the parks, capture of the wild dragoturkeys, pets meals and soul eaters, Obvijevans (living items)
- **Jobs**: harvest, craft, public mode and craftsmen book, smithmagic, breaking items into runes, hunting, job scrolls
- **Quests**: quest engine and book, Incarnam and Astrub quests, Dofus Ocre, alignment quests
- **Alignments**: Bonta, Brâkmar and mercenaries, grades and wings, PvP aggression, orders and feats, territory conquest with prisms, villages and prisons
- **Dopeuls**: daily fights in the class temples, doploons exchanges and services
- **World**: zaaps and zaapis, energy and ghosts, aggressive and roaming monsters, archmonsters, soul stones, spiritual gems and arenas, fight challenges, incarnations of the bandits
- **Server**: several game servers on one authentication server, traces, experience rates, client admin menu

The details are in the [features page](doc/features.md).

## Quick start

You need Java (JDK 17 or later), Maven and a MySQL or MariaDB database.

```
git clone https://github.com/LeorFinacre/Araknemu.git
cd Araknemu
mvn package -DskipTests=true
mysql -u <user> -p <database_name> < resources/db/000-init_mysql.sql
cp config.ini.dist config.ini
java -jar target/araknemu-0.8.2-jar-with-dependencies.jar
```

Edit `config.ini` before the first start. The game data (maps, items, monsters...) are not provided: only the database structure is.
Docker, docker-compose and all the options are described in the [installation page](doc/installation.md).

## Credits

Based on [Araknemu](https://github.com/Arakne/Araknemu) by Vincent Quatrevieux, whose goals are kept: modularity,
reliability through automated tests, long uptime without memory leaks, and many players with little memory.

## Contributing

Please read [CONTRIBUTING.md](./CONTRIBUTING.md) for the setup, the code rules and the process for submitting pull requests, and the [architecture page](doc/architecture.md) for an overview of the code.

## Licence

This project is licensed under the LGPLv3 licence. See [COPYING](./COPYING) and [COPYING.LESSER](./COPYING.LESSER) files for details.
