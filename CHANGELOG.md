# Changelog

The changes of each version of the fork. The features are described in the [features page](doc/features.md).

## Unreleased

- Alignment quests: Bonta 21 to 24, 26, 27, 29 and 33, Brâkmar 21 to 23
- Map triggers: quest item used on a clickable object (action 7), quantity of the found quest item (action 4)
- Skill "Ramasser" of the objects which are not a resource of a job : performs the trigger of the cell (like the pile of potatoes)
- New condition: hour of the server time `Th`
- Skill "Briser un objet" of the Concasseur Munster: equipment broken into a "Fragment Magique" giving runes (`ITEM_EFFECT` 815 must be `SPECIAL`)
- Fix: the resources show the effects of their template, like the characteristic of the runes or the element of the smithmagic potions

## 0.6.0

- Alignment quests: a finished quest gives alignment levels (`QUEST.ALIGNMENT_LEVEL`), the 20 first quests of Bonta and Brâkmar are playable
- Conditions on the monster drops (`MONSTER_REWARD_ITEM.CONDITIONS`), for the quest items dropped only during a quest
- Roaming monster groups (`MONSTER_GROUP.ROAMING`): one map at a time, randomly selected among the group positions; several groups on the same map and cell
- Crafts without job, like "Concasser des ressources"
- Map triggers: conditions checked (`MAP_TRIGGER.CONDITIONS`), quest objective validated on a cell (action 5), object searched with an equipped tool (action 6)
- Dialog action `REM_OBJECT` can take several items, separated by `;`
- New conditions: free pods `PW`, hours since an item has been received `PT`, ghost `Pf`, equipped item `Pe`
- Admin debug command `npcgfx`, to find the appearance of a NPC
- Documentation reorganized: short README, features, data reference, installation and roadmap pages

## 0.5.2

- Docker : default `docker-compose.yaml` back to one process and MariaDB, custom setups in `docker-compose.local.yaml` (ignored by git, selected by `COMPOSE_FILE` in `.env`)
- Memo of the multi-server setup : [doc/multi-server.md](doc/multi-server.md)

## 0.5.1

- Bus listened IP configurable with `REALM_BUS_IP`, to accept the game servers of other containers
- Docker : Alpine images (bash and netcat installed by apk), image shared with a second game server in `docker-compose.yaml`

## 0.5.0

- Several game servers : the authentication server and the game servers run in separate processes, connected by an authenticated bus (see [Several game servers](doc/multi-server.md)), with one log folder per process
- Alignment orders, specializations and feats
- Boost food, blessings and curses give their characteristics for a number of fights, items effects data stored into the database
- Fights : move duration following the client walk and run speeds, ridden mount displayed, error message on a refused kick
- Reset of the characteristics and spell forget against doploons at the temples, `spawn --id` admin command, QUEST_OBJ dialog action validating several objectives
- Fixes : recall potion, glyphs on the same cell, static invocations in the summons limit, characters on a missing map, client UID longer than 32 characters, last rune after a failed smithmagic
- The boot fails when a server port is already used

## 0.4.0

- Job and quest experience rates, configurable traces (connections, characters, fights, exchanges, marketplaces, server, maps, packets), marketplace bot prices depending on the item rarity
- Client admin menu (SHIFT + right click), stars of the monster groups, resistance of the ethereal weapons, shield slot
- Remaining fight challenges, one challenge outside the dungeons, exclusions against the bosses and outnumbered bonus
- Spell forget window, forget potions (spells, jobs, tax collectors), free reset of the characteristics with the Fée Risette
- Rare harvest resources of the farmers and fishermen, smithmagic (runes, well, element potions, signature)
- Quest "L'éternelle moisson" (Dofus Ocre)
- Monster AI : unknown AI types, last known position of the invisible fighters
