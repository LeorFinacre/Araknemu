# Roadmap

What is done and what remains, by theme.

## Jobs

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

## Quests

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
- [x] Alignment quests: alignment level given by the quests, the 20 first quests of Bonta and Brâkmar
- [ ] Alignment quests 21 and next
- [ ] Quests of the other areas (NPC dialogs data)

## Dopeuls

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

## Social

- [x] Spouse in the friend list (marriage)
- [x] Join a friend (the spouse, with the compass ; Incarnam instances are not applicable)
- [x] Party chat channel
- [x] Guild chat channel
- [x] Alignment chat channel
- [x] Party members live updates (life, level...)

## Guilds

- [x] Guild creation with the guildalogemme
- [x] Alignment in the members list
- [x] Last connection in the members list
- [x] Guild houses

## Houses and mount parks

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

## Monsters

- [ ] Aggression of aligned monsters
- [x] Soul stones (capture and arenas)
- [x] Fight challenges
- [x] Remaining fight challenges: spells to cast when available (Jardinier, Fossoyeur, Casino Royal, Araknophile), Mains propres, Elémentaire, Imprévisible, Tueur à gages, Contamination, one challenge outside the dungeons, bosses exclusions, outnumbered bonus
- [x] Wanted monsters unique on the server
- [x] Monster AI : unknown AI types, last known position of the invisible fighters
- [x] Roaming monster groups (one map at a time among their positions)
- [ ] General review of the monster AI (specific AI of the bosses and of the invocations)

## Player

- [x] Alignment : honor, grades, wings, Neophyte specialization
- [x] Join or leave an alignment with the NPCs
- [x] PvP aggression
- [x] Zaapis price and access depending on the alignment
- [ ] Alignment uses of the PvP: aligned monsters, dishonor sanctions
- [ ] Free change to the minority alignment with Morrie Gane (requires the conquest balance)
- [x] Orders, specializations and feats (alignment level)
- [ ] Conquest and prisms
- [x] Mercenary alignment (Seriane-Kerm clan) : wings, grades, no honor lost when disabling the wings, "Disciple Mercenaire" appearance with the wings
- [ ] Mercenary ranks given by the clan leaders with a command
- [x] Pets: life points, ghosts, meals and soul eaters
- [ ] Pets: the pet cannot follow its master on a mount

## World

- [ ] Conquest information on the world map
- [ ] Remaining passages (e.g. Sufokia) and Forgerons dungeon maps (hi emote pedestal)
- [x] Return to Incarnam with the class statues of Astrub
- [x] Free reset of the characteristics with the Fée Risette (dialog action `RESET_STATS`)
- [x] Forget a spell with the Fée Risette (client spell forget window `SF`, dialog action `SPELL_FORGET`)
- [x] Forget potions of the spells, weapon masteries, jobs and tax collectors
- [ ] NPC dialogs data repair (only the job and Incarnam dialogs are repaired)

## Server

- [x] Job and quest experience rates
- [x] Traces by category : connections, characters, fights, exchanges, marketplaces, server, maps and packets
- [x] Client admin menu (SHIFT + right click)
- [x] Items effects data stored into the database (issue #150)
- [x] Immutable characteristics and parsing cache (issue #218)
- [x] Custom checkstyle checks (issue #153)
- [x] Bus between the authentication and the game servers, to run several game servers (test and live) with one authentication server (issue #120)
- [ ] Traces of the marketplace expirations (unsold items moved to the bank) and of the bank, house and mount park transactions
