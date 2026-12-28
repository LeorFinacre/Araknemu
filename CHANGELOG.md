# Changelog

The changes of each version of the fork. The features are described in the [features page](doc/features.md).

## Unreleased

- Obvijevans: association to an equipped item, dissociation, skin and meals (packets `Ox`, `Os`, `Of`); the effects 970 to 974 are read as third parameter, like the client

## 0.8.1

- Hunting: meats dropped to the hunters with a hunting weapon, from the level of the meat, in addition to the other drops (conditions `PJ=41,level` and `Ph=1` on `MONSTER_REWARD_ITEM`)
- Incarnations: the bandit weapons (10125, 10126, 10127, 10133) transform the character, take the fight experience and raise their spells with their level (effect 669 becomes `SPECIAL`)
- Job scrolls: 100 experience points in the job of the scroll (effect 614, the job as second parameter)
- Spiritual gems: released in the arenas like a full soul stone, with their fixed group of monsters (effects 623 of the item template)
- Fix: the consumed ingredients, like the broken items of the Concasseur, no longer come back into the inventory of the craft window

## 0.8.0

- Territory conquest: conquerable subareas, prisms (placement, attack and defense fights), conquest villages and their advantages, alignment prisons with bail, levers and phoenix rooms, prism teleport and recall potion, zaap restriction, territory bonus on the PvM experience, drops and harvests
- New conditions: friends `Fr`, minority alignment `Am`, prisoner `Pi`, village `Pv`, map `Mp`
- Marketplace tax of 1% in the city of the seller alignment; free change to the minority alignment with Morrie Gane
- The pet is unequipped when the player rides a mount
- Gifts: the five "Cadeaux de Nowel" give an item drawn from the new table `ITEM_GIFT`, and show the effect "Qu'y a-t-il là dedans ?" (`ITEM_EFFECT` 222 must be `SPECIAL`)
- Aggression distance by grade of the monster (`MONSTER_TEMPLATE.AGGRESSION_DISTANCE` becomes a text, like `4|5|6|7|8`)
- Fix: the monsters no longer spawn nor walk into the mount parks
- Fix: the death of an invisible fighter is shown on its actual cell
- Fix: the challenge "Imprévisible" was displayed again at each new target
- Fix: the broken items stayed displayed in the inventory of the craft window

## 0.7.0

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
