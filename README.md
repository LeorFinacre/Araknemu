# Araknemu [![Java CI](https://github.com/Arakne/Araknemu/actions/workflows/ci.yaml/badge.svg)](https://github.com/Arakne/Araknemu/actions/workflows/ci.yaml) [![Scrutinizer Code Quality](https://scrutinizer-ci.com/g/Arakne/Araknemu/badges/quality-score.png?b=master)](https://scrutinizer-ci.com/g/Arakne/Araknemu/?branch=master) [![codecov](https://codecov.io/gh/Arakne/Araknemu/branch/master/graph/badge.svg?token=PFK2YM1T6W)](https://codecov.io/gh/Arakne/Araknemu)

A simple and modular open source Dofus 1.29 server emulator, implementing only base features.

## What's new in this fork

Features added on top of the base server.
Each feature is configurable when it makes sense (see `config.ini.dist`), and covered by automated tests.

Current version : **0.5.2** (git tags `vX.Y.Z`).

### Changes in 0.5.2

- Docker : default `docker-compose.yaml` back to one process and MariaDB, custom setups in `docker-compose.local.yaml` (ignored by git, selected by `COMPOSE_FILE` in `.env`)
- Memo of the multi-server setup : [doc/multi-server.md](doc/multi-server.md)

### Changes in 0.5.1

- Bus listened IP configurable with `REALM_BUS_IP`, to accept the game servers of other containers
- Docker : Alpine images (bash and netcat installed by apk), image shared with a second game server in `docker-compose.yaml`

### Changes in 0.5.0

- Several game servers : the authentication server and the game servers run in separate processes, connected by an authenticated bus (see "Several game servers" below), with one log folder per process
- Alignment orders, specializations and feats
- Boost food, blessings and curses give their characteristics for a number of fights, items effects data stored into the database
- Fights : move duration following the client walk and run speeds, ridden mount displayed, error message on a refused kick
- Reset of the characteristics and spell forget against doploons at the temples, `spawn --id` admin command, QUEST_OBJ dialog action validating several objectives
- Fixes : recall potion, glyphs on the same cell, static invocations in the summons limit, characters on a missing map, client UID longer than 32 characters, last rune after a failed smithmagic
- The boot fails when a server port is already used

### Changes in 0.4.0

- Job and quest experience rates, configurable traces (connections, characters, fights, exchanges, marketplaces, server, maps, packets), marketplace bot prices depending on the item rarity
- Client admin menu (SHIFT + right click), stars of the monster groups, resistance of the ethereal weapons, shield slot
- Remaining fight challenges, one challenge outside the dungeons, exclusions against the bosses and outnumbered bonus
- Spell forget window, forget potions (spells, jobs, tax collectors), free reset of the characteristics with the Fée Risette
- Rare harvest resources of the farmers and fishermen, smithmagic (runes, well, element potions, signature)
- Quest "L'éternelle moisson" (Dofus Ocre)
- Monster AI : unknown AI types, last known position of the invisible fighters

### Social

- **Friends and enemies**: contact lists stored per account, with a notification when a friend joins the game (can be disabled, saved into the account settings shared by all the servers)
- **Marriage** with the priest of the Amakna chapel: wedding hats and rings, the priest asks the groom and the bride, divorce for 50000 kamas, spouse in the friends list
- **Join the spouse** from the friends list: teleportation on outdoor maps of the same area at less than 10 maps, and compass to follow the spouse
- **Guild creation** on the pedestal of the guild temple with a guildalogemme, and clickable map objects (the action is performed only when the object is clicked)
- **Party**: invite, accept or refuse, leave, kick (leader only), leader transfer, up to 8 members (configurable)
    - Follow a member, "follow me all", locate the members with the compass
    - Live updates of the members in the party panel: life, level, characteristics and equipment
- **Chat channels**: party, guild and alignment channels, in exploration and in fight
    - Alignment channel: players of the same alignment only, forbidden to the neutral players and with dishonor points
- **Player information** ("whois"): account pseudo and current area of a player
- **Emotes**: learn and play emotes, faster life regeneration while sitting
    - Emote pedestals learned by clicking them (applause, wave, anger, fear, weapon, cross arms; hi once the Forgerons dungeon is imported)
    - Emotes taught by the dungeon exit NPCs: rest (Igloute, sandy dungeon), point (Maître Pandore, Pandikaze lair)

### Guilds

- Guild creation, members (with their last connection), ranks and rights, guild panel, admin commands (`guildcreate`, `guildxp`)
- Part of the PvM fights experience shared with the guild
- **Tax collectors**: placement, rest delay on the sub area after removal, collected experience, kamas and items on PvM fights, wandering on the map, harvest by the members
- **Tax collector attacks**: registration of the defenders, preparation countdown, loot shared between the attackers

### Economy and items

- **Merchant mode**: player store, offline merchant sprite with a bag showing the sold items, sales summary at the next login, tax and maximum merchants per map
- **Marketplaces** ("hôtels de vente") of Astrub, Bonta, Brâkmar and Pandala: sell by lots of 1, 10 or 100 with a tax, categories, maximum level and items per account, buy the cheapest lot of a line, search and average price
    - The price of a sold item is credited on the seller bank, unsold items go back to the bank after the sell duration, with a notification at the next login
    - Astrub: items of level 20 max, 5 items per account, tax 5%, 72 hours; the other cities: 20 items, tax 2%, 2 weeks
- **Marketplace bot** (not on the official servers, disabled by default): keeps an offer of resources and equipments on the marketplaces for servers with a small population, priced according to how hard the items are to obtain
    - Reference prices table (market prices of the scroll resources, then estimated from the drops, harvests and crafts), random variation, cheaper big lots
    - Never cheaper than the players, its kamas are destroyed, unsold items removed when they expire
    - Configurable: interval, maximum item level, equipments, offer size, prices, excluded item types and items
- **Ground items**: drop items from the inventory, pick them up by walking on the cell, removed after a delay
- **Ethereal weapons**: the resistance (effect 812) of the equipped weapon decreases by one at the end of each fight (or when leaving it with a penalty), the weapon is destroyed at 0
- **Shields**: shield slot, a two-handed weapon and a shield cannot be equipped together (the other item is unequipped, like on the official servers)
- **Houses**: buy and sell (the seller receives the kamas in its bank, even offline), lock code, visits, kick a visitor, hearth potion, all the indoor maps of the houses, guild houses (sharing, rights, emblem on the door, guild houses list with their skills, teleport with the guild hearth potion opening the guild houses panel, rest), configurable number of houses per account
- **House chests**: storage with its own lock code, content sent to the seller bank when the house is sold
- **Trash cans**: public storages of Astrub shared by all the players (one at a time), like a bank ("Fouiller" skill)
- **Mount parks**: owned by guilds, buy and sell, listed on the guild panel, teleport with the guild park potion, minimal guild age to buy one
- Admin command `kamas` to add or remove kamas of a player

### Pets

- **Pets**: pet slot displayed on the character, life points lost when the master loses a fight, ghost when the pet dies
- **Meals**: food dropped on the equipped pet, minimal and maximal meal intervals, obese and lean corpulence, a gain every 3 meals on the characteristic of the third meal, weighted capital (wisdom 3, % damage 2, % resistance 4, damage and heal 8)
    - Forgotten meals (life points lost) checked when joining the game, Poudre d'Eniripsa to restore a life point
    - Soul eaters gain their characteristics by killing monsters

### Mounts

- **Mounts**: certificates, shed of the mount parks (equip, unequip, certificate, free), riding from level 60 with the mount characteristics, rename, castrate, admin command `givemount`
- **Mount parks access**: put the mounts of the shed into the park (capacity, guild right), displayed on the park map, listed on the guild panel (all the mounts with the right to manage the mounts of the other members)
- **Breeding items**: placed into the guild parks (capacity, guild right, resistance), unbreakable items in the public parks, mounts walking into the parks, attracted or pushed by the emotes, gauges changed by the items
- **Mount breeding**: details of the park mounts, fecundable mounts mating when they meet into the park, gestation by generation (configurable gestation rate), births when the shed is opened with inherited model (captured wild parents cross as their domestic model), ancestors and capacities, babies growing with their maturity, tired mounts refusing the breeding items
- **Mount inventory**: limited by the mount pods
- **Mount experience**: percent of the fight experience given to the ridden mount, reduced by the level difference, increased by the buff of the spell "Apprivoisement de monture" if it is active at the end of the fight
- **Capture** of the wild dragoturkeys: capture net and taming state of the spell "Apprivoisement de monture", the captured mount is equipped directly (configurable capture rate)

### World

- **Interactive objects**: wells, cave passages, skill registry used by the other features
- **Cave passages on plates**: a cave can open only when several plates are stepped on by players at the same time (first use: the Incarnam dungeon entrance)
- **Class statues of Astrub**: go back to the start position of the class in Incarnam, up to the level 15 (configurable with `player.incarnam.maxLevel`)
- **Fée Risette** in the Incarnam tavern: free and unlimited reset of the characteristics up to the level 30 (dialog action `RESET_STATS` with the maximal level as argument ; the scrolls are lost), and spell forget up to the level 30 (dialog action `SPELL_FORGET`)
- **Spell forget window** of the client (`SF`): the chosen spell goes back to the level 1 and all its spell points are given back, opened by the dialog action `SPELL_FORGET` (with an optional maximal level) or the admin command `spellforget`
- **Forget potions**: spells and weapon masteries (one level forgotten, its spell points given back), jobs (all the experience is lost), tax collectors (one level of a spell or of a characteristic of the guild, its boost points given back ; the member must be allowed to manage the boosts)
- **Zaaps and zaapis**: discovered on use, travel cost by distance, save position
- **Aggressive monsters**: a monster group attacks the players entering its aggression area (admin command `aggression` to toggle it)
- The player stops on the cell before a targeted monster group
- **Monster group stars**: bonus over time on experience and drops, kept when the monsters win and then increasing twice faster (configurable with `activity.monsters.wonFightBonusRate`), admin command `stars`
- **Archmonsters**: random replacement of a monster when a group is generated, only one alive per species on the server, also in the fixed groups (same rules for the wanted monsters, like Fouduglen)
- **Training dummies**: the Poutch Ingball of the Kanojedo pass their turn
- **Monster AI**: a monster with an unknown AI type plays with the aggressive AI instead of never ending its turn (e.g. the Sadida doll "La Bloqueuse"), and the monsters target the last known position of an invisible fighter (the cell where it became invisible, updated when it reveals its cell by casting a spell) : they move to this cell, and attack the fighter if it is still on it
- **Wanted monsters** (like Fouduglen): only one alive on the server
- **Soul stones**: capture of the defeated group with the spell "Capture d'âmes" (taught at the end of the Bulbes dungeon) and an equipped soul stone (power, capture chance increased by the spell level), the full stone is released into the arenas of Bonta and Brâkmar (only its owner can attack the group during 10 minutes, the group cannot be captured again)
- **Fight challenges**: one challenge drawn at the start of each PvM fight, two against a dungeon group, configurable (45 challenges, conditions on the teams like several allies or both genders, on the known spells like Cawotte level 5 for "Jardinier" or a heal spell for "Incurable", or on the monsters levels for "Cruel" and "Ordonné", incompatible challenges never drawn together, Barbare, Intouchable, Borné and Contamination never drawn against a dungeon boss or a dopeul, bonus +30% when the characters are outnumbered by a strong enough group), target shown on request, success or failure displayed during the fight and at its end, each succeeded challenge increases the experience and the drops of the fight ("Hardi" and "Collant" no longer fail when no fighter to stand next to is left alive, "Partage" and "Chacun son monstre" only drawn with several players)
- Usable items without effect are no longer consumed for nothing
- Data fixes: no more random groups in the dungeon rooms of a fixed group, brigandin transporter with its 1.29 dialogs, Dark Vlad labyrinth (entrance with a Karne rider nail, teleport after the victory), Ogivol's double, scroll seller of Astrub (5,-20) removed, reward of the Wa Wabbit (staff, cape or crown, dialog of the 1.29 lang), spell "Pile ou Face" with a single heal line

### Player

- **Energy**: loss on defeat, tomb and ghost at 0 energy, cemeteries and phoenix statues, recovery offline (faster in taverns, temples and own house) and with items, Incarnam ghosts sent to the Incarnam cemetery and phoenix, admin command `energy`
- **Auras** at level 100 and 200
- **Party only fight** option for the team leader
- **Alignments**: neutral, Bontarian, Brakmarian and Mercenary, honor and dishonor points, grades 1 to 10, wings enabled from the conquest window (honor lost when disabling them, except for the mercenaries), mercenaries with the wings disguised as the "Disciple Mercenaire", "Neophyte" specialization on the alignment panel, alignment icon on the friends and guild lists, admin commands `alignment` and `honor`
    - Join Bonta or Brâkmar with the militia masters (10 "Epée de Boisaille" to Amayiro, 10 "Dagues de Boisaille" to Oto Mustam), become neutral again with Morrie Gane at the Amakna castle (cost by grade, refused with dishonor or less than 14 days after the last change)
    - PvP aggression: honour won or lost depending on the grades, dishonor point when aggressing a neutral player or a player without PvP mode, teams restricted to compatible alignments, losers sent back to their save position
    - Zaapis: 10 kamas instead of 20 for the players of the city alignment, forbidden to the enemy alignment and from 2 dishonor points
    - Alignment orders: alignment level (0 to 100), join an order of the alignment, specialization given by the order and the level, feats ("dons") giving their characteristics (resistances, vitality, initiative), extra energy lost by the PvP losers with the "Affaiblissement" and "Perte d'énergie" feats, conditions `Pg` (feat) and `Pa` (alignment level), admin command `order`
    - Alignment quests: a finished quest gives the alignment levels of the `QUEST.ALIGNMENT_LEVEL` column (1 for each alignment quest, 100 quests to reach the level 100), only to the aligned players. SQL script required: `2026-12-19_1530_alignment_quests.sql`
- **Quest items dropped by the monsters**: conditions on the monster drops (`MONSTER_REWARD_ITEM.CONDITIONS`, like `QO=58` for a quest in progress), the item is only given to the winners checking them, and never to the tax collectors. SQL script required: `2026-12-19_2000_monster_drop_conditions.sql`
- **Boost food, blessings and curses**: their characteristics are given for a number of fights

### Jobs (in progress)

- Learn jobs from the job masters, job tools, job experience and pods bonus, admin command `job`
- **Harvest**: quantity, duration and experience by job level, random respawn delay per resource, full inventory check, fishing range of the rod, rare resources of the farmers and fishermen (like the "Blé d'Or" or the "Goujon Kiye") obtained in addition to the harvest (configurable chance with `job.harvest.rareChance`, 1% by default) or dropped by the resource protectors
- **Resource protectors**: a protector may attack the harvester at the end of a harvest (configurable chance, grade by job level), and drops a bag giving 50 resources
- **Craft**: workshops and recipes, slots and success chance by job level, failed craft and invalid recipe lose the ingredients, experience for the recipes adapted to the job level
- **Repeated craft**: repeat the last recipe, stop it, put back the last ingredients
- **Crafts without job**: the recipes of a skill of no job (like "Concasser des ressources" of the Concasseur Munster) are usable by everyone, always succeed and give no experience
- **Roaming monster groups**: a group with `MONSTER_GROUP.ROAMING = 1` spawns on a single map at a time, randomly selected among its positions on each respawn (rare monsters wandering in a sub area or along a road). Maps without fight places are ignored. A map and cell can hold several groups. SQL script required: `2026-12-20_0030_roaming_monster_groups.sql`
- **Free pods condition**: `PW` compares the free pods of the player (maximum pods minus the inventory weight), like `PW>499` before giving a 500 pods quest item
- **Received date condition**: `PT` compares the hours since an item has been received (its effect "Reçu le", 805, set when the item is created), like `PT>2052,24` for a permission received more than 24 hours ago
- **Map trigger conditions**: `MAP_TRIGGER.CONDITIONS` is now checked before the action of a cell (like a teleport only usable by a ghost). New player conditions: `Pf` (`Pf=1` for a ghost) and `Pe` (an item of the template is equipped, like `Pe=150`)
- **Search with a tool**: map trigger action `6` (arguments `stepId,itemId,toolItemId`), performed when the player clicks an object of the map. Gives the quest item during the step if the tool is equipped, or displays the client error "missing item" without the tool
- **Quest objective on a cell**: map trigger action 5 (`MAP_TRIGGER.ARGUMENTS` = objective id) validates a quest objective when the player stops on the cell, like the breach of the gate of Brakmar
- **Public mode**: the crafter next to a workshop of his job, with his tool, can be asked by the other players (or invite them) for a secure craft
    - Both players put ingredients, the customer gives a payment, and a second payment only given if the craft succeeds
    - The item goes to the customer, the experience and the payments to the crafter. An invalid recipe consumes nothing
- **Craftsmen book**: list of the online crafters in public mode by job (level, position, in workshop, appearance), updated live
- **Job options**: crafter options (not free, free if failed, resources needed) and minimum slots, saved and shown in the craftsmen book
- **Smithmagic**: the forgemagus, carvmagus, shoemagus, jewelmagus and costumagus modify the items on the magic workshops
    - Runes: critical success, neutral success (other characteristics lost) or failure, chances depending on the line and item state, overmax and exotic lines limited to a weight of 100
    - Well: the excess of the lost weight is stored on the item (hidden effect), and absorbs the next losses
    - Element potions on the weapons (neutral damage changed to fire, water, air or earth), signature rune at level 100, job experience by item level and rune weight

### Quests

- Quests book with the steps and objectives, rewards (experience, kamas, items, emotes, jobs, spells), admin command `quest`
- Quests started and objectives validated from the NPC dialogs, NPC questions depending on the player and the quests state
- Objectives validated automatically: talk to a NPC, bring or show items, discover a map or an area, win a fight against monsters, fight a NPC whatever the outcome, find a quest item into a chest
- Race objectives, ordered objectives, "talk again" objective available once the others are done
- Green "!" over the NPCs which offer a quest to the player
- Incarnam quests wired to their NPCs (dialogs rebuilt from the 1.29 texts)
- Astrub quests: general quests, class quests (except the Pandawa one) followed by the "Dévotion" quest, Anta Brok trades
- Dialog actions to take kamas (`REM_KAMAS`) and change the energy (`ENERGY`), "You lost" message when a NPC takes items
- Repeatable quests with a delay, fights started by a NPC, rewards depending on the player level
- "L'éternelle moisson" (Dofus Ocre): started by Otomaï with the "Capture d'âmes" spell from level 40, souls taken by his assistant from the full soul stones (only the required monsters, the other souls stay into the stones), perfect soul stones (100% capture) given at each step, giant Kralamoure soul captured with the gargantuan stone at the end of a won fight, condition `SP` on the known spells

### Dopeuls

- Daily fight against the dopeul of each class temple, with a grade depending on the player level (levels 20 to 200)
- Reward from the temple master: doploon of the class, kamas and experience depending on the player level, given as soon as the master is talked to (dialog action `AUTO`)
- Dopeul certificates dated with the day of the fight (effect "Reçu le")
- Key ring listing the keys of the 38 dungeons
- Doploons exchange with the temple masters: characteristic scrolls (each temple or this temple), special spell of the class, key ring, guildalogem
- Temple master services against doploons: reset of the characteristics to 0 against 1 doploon of the class (once per character, the scrolls are lost), spell forget against 7 doploons of the class or 1 of each temple (paid only when a spell is forgotten)
- Temple merchants: sales and exchanges

### Server

- **Traces** for debugging, written into `logs/trace.log` and enabled by category in `config.ini`: connections (sessions with IP, account and player, players entering the game), characters (creation, deletion, level up), fights (creation, start, end with duration and winners, cancellation), exchanges (accepted exchanges with players and NPCs, NPC stores and merchants purchases and sales), marketplaces (items put on sale with the tax, taken back, bought), server (start, stop, saves, scheduled shutdown), map changes and packets (disabled by default, verbose)
- **Rates** of the job experience and of the quest experience
- **Client admin menu** (`resources/client/menuadmin.xml`, to copy next to the client `loader.swf`): SHIFT + right click on a player with an admin account, to run the admin commands without typing them (player information, teleport, life and energy, experience, kamas, characteristics, alignment and honor, jobs, mounts, sanctions, stars and spawn of the map, boss groups, server). All its commands are checked by a test
- **Items effects data** in the `ITEM_EFFECT` table (issue #150): type of each effect and modified characteristic, with the description of the client lang. The 166 effects known by the client only are ignored. SQL script required: `2026-12-18_1602_item_effects.sql`
- **Characteristics** (issue #218): immutable and shared characteristics for the world data (monster grades, race stats), parsing cache, no boxing in the fights
- **Custom checkstyle checks** (issue #153): each packet links the client source which sends or handles it, the repositories are only used by the services, and each packet sent to the client has its test class (the existing debt is listed, to be cleared)
- **Several game servers with one authentication server** (issue #120): the game servers running in other processes, or on other machines, connect to the bus of the authentication server. Any number of servers (live, tests...), each one with its own id, port and optionally its own world database. See [Several game servers](#several-game-servers)

## Roadmap

What remains to do, by theme.

### Jobs

- [x] Foundation, job masters and tools
- [x] Harvest
- [x] Simple craft
- [x] Repeated craft
- [x] Marketplaces (Astrub, Bonta, Brâkmar, Pandala)
- [x] Marketplace bot (configurable offer of resources and equipments)
- [x] Marketplace bot prices depending on the item rarity (drop rates, harvests and crafts)
- [ ] Marketplace tax of 1% in the city of the player alignment (requires the alignments)
- [x] Public mode (secure craft for other players)
- [x] Craftsmen book
- [ ] Harvest bonuses
- [x] Specializations and smithmagic (runes, well, element potions, signature)
- [x] Resource protectors (fight and bag of 50 resources)
- [x] Rare harvest resources (farmers and fishermen)
- [ ] Job scrolls (job experience items)
- [ ] Missing job master NPCs, tool shops and inaccessible workshops (data)

### Quests

- [x] Quest engine, quests book and admin command
- [x] NPC dialogs, automatic objectives and quest markers
- [x] Incarnam quests
- [x] Astrub quests : general quests, and class quests except the Pandawa one (with the "Dévotion" quest)
- [x] Objective validated by a fight, won or lost, and quest item found into a chest
- [ ] Pandawa class quest (requires Pandala)
- [x] "L'éternelle moisson" quest (bring soul objectives)
- [x] Fight started by a NPC (dialog action `FIGHT`, Incarnam quests 191 and 193)
- [ ] Friend condition (Incarnam quest 189)
- [x] Experience and kamas given by a dialog answer
- [ ] Compass flag of the objectives
- [ ] Quests of the other areas (NPC dialogs data)

### Dopeuls

- [x] Fight against a monster started by a NPC, with a grade depending on the player level
- [x] Repeatable quests with a delay (dopeul hunts : once every 23 hours)
- [x] Rewards depending on the player level (dialog actions `ADD_XP` and `ADD_KAMAS`)
- [x] Energy changed by a NPC (dialog action `ENERGY`, Incarnam quests 190 and 194)
- [x] Doploons exchange with the temple masters (dialog action `DOPLON_TRADE` : characteristic scrolls, special spell of the class, key ring, guildalogem)
- [x] Quest items (doploons, keys...) can be created
- [x] Reset the characteristics to 0 against 1 doploon of the class (once per character, the scrolls are lost) (dialog action `DOPLON_TRADE` `reset`)
- [x] Forget a spell against 7 doploons of the class or 1 of each temple (client spell forget window `SF`), paid only when a spell is forgotten (dialog action `DOPLON_TRADE` `forget`)
- [x] Key ring lists the keys of the 38 dungeons
- [ ] Key ring : enter each dungeon once a week without key (the key ring is bought once, against 1 doploon)
- [x] Data : dopeul monsters, the 12 temple masters and their dialogs, temple merchants (forget potions, exchanges)
- [x] "Fight each dopeul" quest (quest 470) : the 12 dopeuls in any order, then the reward from any master
- [ ] "Come back tomorrow" message of the masters

### Social

- [x] Spouse in the friend list (marriage)
- [x] Join a friend (the spouse, with the compass ; Incarnam instances are not applicable)
- [x] Party chat channel
- [x] Guild chat channel
- [x] Alignment chat channel
- [x] Party members live updates (life, level...)

### Guilds

- [x] Guild creation with the guildalogemme
- [x] Alignment in the members list
- [x] Last connection in the members list
- [x] Guild houses

### Houses and mount parks

- [x] Kick a visitor from the house
- [x] Hearth potion
- [x] Trash cans (public storages)
- [ ] Missing houses (indoor maps)
- [x] Mounts: shed, riding, inventory, experience and capture
- [x] Missing mount parks (data)
- [x] Mount park access
- [x] Guild hearth and guild park potions (guild panel, teleport)
- [x] Breeding items
- [x] Mount breeding (reproduction, taming)

### Monsters

- [ ] Aggression of aligned monsters
- [x] Soul stones (capture and arenas)
- [x] Fight challenges
- [x] Remaining fight challenges: spells to cast when available (Jardinier, Fossoyeur, Casino Royal, Araknophile), Mains propres, Elémentaire, Imprévisible, Tueur à gages, Contamination, one challenge outside the dungeons, bosses exclusions, outnumbered bonus
- [x] Wanted monsters unique on the server
- [x] Monster AI : unknown AI types, last known position of the invisible fighters
- [ ] General review of the monster AI (specific AI of the bosses and of the invocations)

### Player

- [x] Alignment : honor, grades, wings, Neophyte specialization
- [x] Join or leave an alignment with the NPCs
- [x] PvP aggression
- [x] Zaapis price and access depending on the alignment
- [ ] Alignment uses of the PvP: aligned monsters, dishonor sanctions
- [ ] Free change to the minority alignment with Morrie Gane (requires the conquest balance)
- [ ] Orders and specializations (alignment level), conquest and prisms
- [x] Mercenary alignment (Seriane-Kerm clan) : wings, grades, no honor lost when disabling the wings, "Disciple Mercenaire" appearance with the wings
- [ ] Mercenary ranks given by the clan leaders with a command
- [x] Pets: life points, ghosts, meals and soul eaters
- [ ] Pets: the pet cannot follow its master on a mount

### World

- [ ] Conquest information on the world map
- [ ] Remaining passages (e.g. Sufokia) and Forgerons dungeon maps (hi emote pedestal)
- [x] Return to Incarnam with the class statues of Astrub
- [x] Free reset of the characteristics with the Fée Risette (dialog action `RESET_STATS`)
- [x] Forget a spell with the Fée Risette (client spell forget window `SF`, dialog action `SPELL_FORGET`)
- [x] Forget potions of the spells, weapon masteries, jobs and tax collectors
- [ ] NPC dialogs data repair (only the job and Incarnam dialogs are repaired)

### Server

- [x] Job and quest experience rates
- [x] Traces by category : connections, characters, fights, exchanges, marketplaces, server, maps and packets
- [x] Client admin menu (SHIFT + right click)
- [x] Items effects data stored into the database (issue #150)
- [x] Immutable characteristics and parsing cache (issue #218)
- [x] Custom checkstyle checks (issue #153)
- [x] Bus between the authentication and the game servers, to run several game servers (test and live) with one authentication server (issue #120)
- [ ] Traces of the marketplace expirations (unsold items moved to the bank) and of the bank, house and mount park transactions

## Getting started

These instructions will get you a copy of the project up and running on your local machine for development and testing purposes.

First, you need to get the code from the repository.
- Clone the repository (if you haven't already)
    ```
    git clone https://github.com/Arakne/Araknemu.git
    ```
- Go to the project directory, and make updates if needed
    ```
    cd Araknemu
    git pull
    ```

### Docker

You can use the provided Dockerfile to build and run the server in a container.
This image is a multi-stage build, with the first stage building the server, and the second stage running it.

Build the image:
```
docker build --target production -t araknemu .
```

Then you should create your database. The database structure can be created using:
```
mysql -u <user> -p <database_name> < resources/db/000-init_mysql.sql
```

Now you can run the server (environment variables are listed below):
```
docker run -p 5555:5555 -p 4444:4444 -e GAME_HOST=172.17.0.1 -e DB_HOST=172.17.0.1 -e DB_PASSWORD=araknemu -v './logs:/srv/logs' araknemu
```

Environment variables:

| Variable                    | Description                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | Default value                           |
|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------|
| `AUTH_PORT`                 | The port used by the login server. This port should be exposed using `-p` option.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           | `4444`                                  |
| `CLIENT_VERSION`            | The required client version.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | `1.29.1`                                |
| `PASSWORD_HASH`             | List of available password hash algorithms, separated by a coma. The first of the list will be used for re-hash the password, so make sure to define the best algorithm at first position. Available values : `argon2`, `plain`.                                                                                                                                                                                                                                                                                                                                            | `argon2, plain`                         |
| `DB_TYPE`                   | Database driver to use. Available types : `mysql`, `sqlite`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | `mysql`                                 |
| `DB_HOST`                   | Database host name (only mysql). You can set a custom port by suffixing it by `:[port]`. If you want to use your locale database, you can set it to `172.17.0.1`.                                                                                                                                                                                                                                                                                                                                                                                                           | `127.0.0.1`                             |
| `DB_USER`                   | Database username (only mysql).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | `araknemu`                              |
| `DB_PASSWORD`               | Database password (only mysql).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | empty                                   |
| `DB_NAME`                   | Database name in case of mysql, of the file path in case of sqlite. Don't forget to declare a volume if you use sqlite driver (e.g. `-v araknemu.db:/srv/araknemu.db`).                                                                                                                                                                                                                                                                                                                                                                                                     | mysql: `araknemu` sqlite: `araknemu.db` |
| `DB_POOL_SIZE`              | Number of opened connections. Increase this value if the message "Pool is empty" occurs too often on logs.                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | `8`                                     |
| `GAME_PORT`                 | The port used by the game server. This port should be exposed using `-p` option.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            | `5555`                                  |
| `GAME_HOST`                 | The public host name of the game server. This host must be accessible from internet if you want to open your server to users.                                                                                                                                                                                                                                                                                                                                                                                                                                               | `127.0.0.1`                             |
| `TIMEZONE`                  | Timezone used for in game clock and database times. See: https://docs.oracle.com/middleware/12211/wcs/tag-ref/MISC/TimeZones.html                                                                                                                                                                                                                                                                                                                                                                                                                                           | `Europe/Paris`                          |
| `GAME_SERVER_ID`            | The server id to launch. The server must be present in langs, and should be available for the target community. Data are not shared between 2 servers, so if you change the server ID, data will not be present.                                                                                                                                                                                                                                                                                                                                                            | `1` (Jiva)                              |
| `ACTIVITY_THREADS`          | Number of threads to launch for run "activities" (e.g. moving monsters, respawn...). Increase this value only if the respawn is to slow.                                                                                                                                                                                                                                                                                                                                                                                                                                    | `1`                                     |
| `RESPAWN_SPEED_FACTOR`      | Divide the respawn time of monster groups defined in database. For example, if the monster group is defined to respawn after 1 minute, with a factor of 2, it will respawn after 30 seconds.                                                                                                                                                                                                                                                                                                                                                                                | `1`                                     |
| `FIGHT_THREADS`             | Number of threads used to execute fight actions and AI. The minimal value should be 2. A good value may be around 1 thread per 100 active fights.                                                                                                                                                                                                                                                                                                                                                                                                                           | `4`                                     |
| `RATE_XP`                   | The experience gain multiplier. The value should be a positive decimal number.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | `1.0`                                   |
| `RATE_DROP`                 | The object drop multiplier. The value should be a positive decimal number. This value will modify the object drop chance, but not the maximum dropped items per monster nor minimal discernment requirement.                                                                                                                                                                                                                                                                                                                                                                | `1.0`                                   |
| `RATE_CAPTURE`              | The mount capture multiplier. The value should be a positive decimal number. This value multiplies the capture chance of the capture nets, limited to 100%.                                                                                                                                                                                                                                                                                                                                                                                                                 | `1.0`                                   |
| `RATE_GESTATION`            | The mount gestation speed multiplier. The value should be a positive decimal number. The gestation duration is divided by this value : use 60 to change the hours to minutes.                                                                                                                                                                                                                                                                                                                                                                                               | `1.0`                                   |
| `RATE_JOB_XP`               | The job experience multiplier, applied on the harvest and craft experience. The value should be a positive decimal number.                                                                                                                                                                                                                                                                                                                                                                                                                                                  | `1.0`                                   |
| `RATE_QUEST_XP`             | The experience multiplier of the quest rewards. The value should be a positive decimal number.                                                                                                                                                                                                                                                                                                                                                                                                                                                                              | `1.0`                                   |
| `TRACE_CONNECTION`          | Enable the connection traces (sessions opened and closed, players entering the game) into `logs/trace.log`. Values `1`, `true`, `yes`, `on` will enable it.                                                                                                                                                                                                                                                                                                                                                                                                                 | `true`                                  |
| `TRACE_CHARACTER`           | Enable the character traces (creation, deletion and level up) into `logs/trace.log`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | `true`                                  |
| `TRACE_FIGHT`               | Enable the fight traces (creation, start, end and cancellation) into `logs/trace.log`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      | `true`                                  |
| `TRACE_EXCHANGE`            | Enable the exchange traces (accepted exchanges with players and NPCs, NPC stores and merchants purchases and sales) into `logs/trace.log`.                                                                                                                                                                                                                                                                                                                                                                                                                                  | `true`                                  |
| `TRACE_MARKETPLACE`         | Enable the marketplace traces (items put on sale, taken back and bought) into `logs/trace.log`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                             | `true`                                  |
| `TRACE_SERVER`              | Enable the server traces (start, stop, save, scheduled shutdown) into `logs/trace.log`.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | `true`                                  |
| `TRACE_MAP`                 | Enable the traces of the map changes of the players into `logs/trace.log` (verbose).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | `false`                                 |
| `TRACE_PACKETS`             | Enable the traces of all the received and sent packets into `logs/trace.log` (very verbose).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                | `false`                                 |
| `AI_SCRIPT_PATH`            | The path where AI scripts are stored. This path must be relative to the docker image. If you want to define custom scripts, don't forget to declare a volume (e.g. `-v ./scripts:/srv/scripts`). If the path doesn't exists yet, it will be ignored.                                                                                                                                                                                                                                                                                                                        | `scripts/ai`                            |
| `PRELOAD`                   | Enable data preloading or not. Values `1`, `true`, `yes`, `on` will enable preloading. Any other values will disable it. Disable preloading allows faster startup, and lower memory usage, but adds some performance penalty. It's advisable to enable it on production with long uptime, and disable it if the server is restarted regularly.                                                                                                                                                                                                                              | `true`                                  |
| `ADMIN_COMMAND_SCRIPT_PATH` | Base path for admin command scripts. The following sub-directories should be used to declare commands on the respective scope : `account`, `player`, `debug`, `server`. Don't forget to declare a volume (e.g. `-v ./scripts:/srv/scripts`). If the path doesn't exists yet, it will be ignored.                                                                                                                                                                                                                                                                            | `scripts/commands`                      |
| `JAVA_MEMORY`               | Define the heap memory used by java (same amount is used for start and max memory). If you set to empty value, the memory will be allocated dynamically. This value is a number followed by a letter to define the unit (i.e. `M` for megabyte, `G` for gigabyte). High value will reduce the GC usage and improve performance, but GC pause time can be higher. Note: this is the heap size, not the actual allocated memory by java. The actual memory will be around 1.5 to 2 times the value of the heap size (for example, `512m` will takes around 800 MB of memory). | `512m`                                  |
| `JAVA_GC`                   | Use a custom garbage collector algorithm. Available values (not exhaustive) `G1GC`, `ZGC`. `G1GC` seems to works well, even with low heap size (most of the pause time is less than 10ms), but non-predictable pause time may cause random lags. `ZGC` will minimize pause time (most are less than 1ms), but use more memory, and quickly trigger out of memory with low heap size.                                                                                                                                                                                        | `G1GC`                                  |
| `JAVA_GC_LOG`               | If set to `1`, will enable GC logs into `/srv/logs/gc-*.log`. Don't forget to declare a volume on logs (e.g. `-v ./logs:/srv/logs`).                                                                                                                                                                                                                                                                                                                                                                                                                                        | none (disabled)                         |
| `JAVA_OPTS`                 | Custom java options.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | none                                    |

Advanced configuration:

If provided environment variables are not enough, you can create a custom `config.ini` file, and mount it into the container.
The file should be placed in the `/srv/config.ini` path.

- Copy the default configuration file
    ```
    cp config.ini.dist config.ini
    ```
- Edit the configuration file
- Run the container with the volume option
    ```
    docker run -v './config.ini:/srv/config.ini' [...] araknemu
    ```

### Docker-compose

You can use the provided `docker-compose.yml` file to run the server in a container.

- Create a `.env` file with desired configuration (See [Docker section](#docker) for environment variables)
    ```
    # Use the mariadb server from the db service
    DB_HOST=db
  
    # You can define any other environment variables here
    GAME_HOST=myserver.example.com
    JAVA_MEMORY=1G
    ```
- Configure the `docker-compose.yml` file if needed (e.g. change the ports, add volumes, etc.)
- Build the server
  ```
  docker-compose build
  ```
- Setup the database by copying the SQL file containing the dataset into `resources/db/`. The database structure is already created by the file `000-init_mysql.sql`.
- Run the server (can take some time to start the first time because of the database setup)
  ```
  docker-compose up
  ```

### Local

#### Prerequisites

- Java JDK >= 8 (with Java 24 or later, add `--sun-misc-unsafe-memory-access=allow` to the `java` command to hide the Netty warning about `sun.misc.Unsafe`)
- Maven
- Git
- MySQL (or MariaDB)

#### Installing

**Note:** Those instruction enable the setup of a development environment, not a production one

- Build the JAR
    ```
    mvn package -DskipTests=true
    ```
- Create Mysql database structure (the data are not provided)
    ```
    mysql -u <user> -p <database_name> < resources/db/000-init_mysql.sql
    ```
- Copy the `config.ini.dist` file
    ```
    cp conf.ini.dist conf.ini
    ``` 
- Configure the `config.ini` file 

#### Running

Run Mysql server.
Launch the built jar.
To run the server, your working directory should contain the `config.ini` file.

```
java -jar target/araknemu-0.5.2-jar-with-dependencies.jar
```

Another configuration file can be given as argument : `java -jar araknemu.jar config-test.ini`

#### Several game servers

One authentication server can list any number of game servers (a live server and several test servers for example).
Each game server runs in its own process, with its own configuration file, and connects to the bus of the authentication server.

- The process of the authentication server (here with the live game server) enables the bus :
    ```ini
    [realm]
    bus.enabled = true
    bus.port = 4445
    bus.key = a long random secret
    ; bus.ip = 0.0.0.0 to accept the game servers of other machines
    ```
- Each other game server (`config-test1.ini`, `config-test2.ini`...) disables the authentication server, and uses its own id and port :
    ```ini
    [realm]
    enabled = false

    [game]
    id = 2
    server.port = 5556
    realm.remote = true
    realm.host = 127.0.0.1
    realm.port = 4445
    realm.key = a long random secret
    ```
- Run each process, with its own log folder : `java -Daraknemu.logs=logs/test1 -jar araknemu.jar config-test1.ini` (default folder: `logs`). The processes can be started and restarted in any order : the game servers connect again automatically
- With Docker, each game server is a service of `docker-compose.yaml` using the same image, configured with environment variables :
    - authentication server : `REALM_BUS_ENABLED=true`, `REALM_BUS_IP=0.0.0.0` (the other containers have their own address), `REALM_BUS_KEY`
    - other game servers : `REALM_ENABLED=false`, `REALM_REMOTE=true`, `REALM_BUS_HOST=<service of the authentication server>`, `REALM_BUS_KEY`, `GAME_SERVER_ID`, `GAME_PORT`, and a `./logs/<server>:/srv/logs` volume
    - `GAME_HOST` is the address of the host sent to the clients, and the bus port is not published
    - keep `docker-compose.yaml` unchanged : put the custom setup into `docker-compose.local.yaml` (ignored by git) with `COMPOSE_FILE=docker-compose.local.yaml` in `.env`. How it works, the options and the common errors : [doc/multi-server.md](doc/multi-server.md)

Notes :
- The server id must be one of the servers of the client langs, and is used by only one game server : a second game server with the same id is refused while the first one is connected
- The accounts must be shared : the `game` database connection of all the game servers uses the same database as the authentication server. The players, banks, guilds... are separated by server id
- The world data (maps, items, monsters, NPCs...) are shared by default. A game server can read them from another database with a `world` connection in its `[database]` section, to test new data without changing the live server
- The key never travels on the network : the game server signs a random challenge with it (HMAC-SHA256)

## About the project

### Project state

The project is in pre-alpha development state, and thus, the architecture is not stable, and will change until v1.0 is released. 
It can only be used for testing or development purposes.

### Questions & answers

#### Where is the database ?

This project only provides the server source code. You should create your own database in order to launch the server. 
You can find the database structure in the file `resources/db/000-init_mysql.sql`.

To create your own database, you must either convert an existing database, or extract data from dofus lang files and maps.

> [!NOTE]
> In the future, a command may be created to partially generate the database.

#### Why this project ? There is a lot of other dofus emulators...

Most other servers are designed to be feature-rich, and provide an opinionated version of the Dofus experience.
Instead of that, this project is designed to be modular, and provide a reliable base for developers 
to build their own experience.

The reliability of the server is based on automated tests (CI), continuous stability tests, 
and mostly following semantic versioning.

The key goals of this project are (at least):
- Modularity and extensibility for developers to build their own experience
- At least 1 month of uptime without any instabilities
- No detectable memory leaks
- Handle at least 1000 players connected at the same time with less than 1GB of memory and without noticeable lags

## Contributing

Please read [CONTRIBUTING.md](./CONTRIBUTING.md) for details on our code of conduct, and the process for submitting pull requests to us.

## Licence

This project is licensed under the LGPLv3 licence. See [COPYING](./COPYING) and [COPYING.LESSER](./COPYING.LESSER) files for details.
