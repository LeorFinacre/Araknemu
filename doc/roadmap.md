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
- [x] Marketplace tax of 1% in the city of the player alignment (not conquerable subarea of the seller alignment, also shown in the sell window)
- [x] Public mode (secure craft for other players)
- [x] Craftsmen book
- [x] Harvest bonuses : territory bonus of the aligned players on the harvested quantity (see the conquest)
- [x] Specializations and smithmagic (runes, well, element potions, signature)
- [x] Resource protectors (fight and bag of 50 resources)
- [x] Rare harvest resources (farmers and fishermen)
- [x] Job scrolls (job experience items)
- [x] Hunting : meats dropped to the hunters with a hunting weapon
- [x] Incarnations : the bandit weapons
- [x] Obvijevans (living items)
- [x] Spiritual gems released into the arenas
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
- [x] Friend condition (Incarnam quest 189 : condition "Fr" on the number of friends, the objective 782 is validated by the dialog when the player has a friend)
- [x] Experience and kamas given by a dialog answer
- [x] Compass flag of the objectives (handled by the client with the coordinates of its quest objectives)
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

- [x] Aggression of aligned monsters : only the players of the enemy alignment (see the aligned monsters of the conquest)
- [x] Soul stones (capture and arenas)
- [x] Fight challenges
- [x] Remaining fight challenges: spells to cast when available (Jardinier, Fossoyeur, Casino Royal, Araknophile), Mains propres, Elémentaire, Imprévisible, Tueur à gages, Contamination, one challenge outside the dungeons, bosses exclusions, outnumbered bonus
- [x] Wanted monsters unique on the server
- [x] Monster AI : unknown AI types, last known position of the invisible fighters
- [x] Roaming monster groups (one map at a time among their positions)
- [x] Fight reconnection : the disconnected fighter stays, its turns are passed, back in the fight at the next login, leaves after 20 missed turns
- [ ] General review of the monster AI (specific AI of the bosses and of the invocations)

## Player

- [x] Alignment : honor, grades, wings, Neophyte specialization
- [x] Join or leave an alignment with the NPCs
- [x] PvP aggression
- [x] Zaapis price and access depending on the alignment
- [x] Alignment uses of the PvP: aligned monsters, dishonor sanctions (alignment channel, zaapis, prism placement and travel, Morrie Gane)
- [x] Complete dishonor sanctions of the client : bank (1 point), zaaps (3), merchant mode (4), marketplaces and mount sheds (5), messages of the dishonorable fight and of the redeemed dishonor
- [x] Free change to the minority alignment with Morrie Gane (condition "Am", client responses 4637-4641)
- [x] Orders, specializations and feats (alignment level)
- [x] Conquest foundation : prisms of the game server, subarea alignment given by its prism, admin command `prism`
- [x] Conquerable subareas (data : only the outdoor subareas, without the dungeons, the cities and Incarnam) : 90 subareas ; to check in game : 93, 119, 143, 152, 161 to 166, 171, 209, 452, 476 (Moon, Wabbits, Pandala Neutre, Minotoror, Otomai sea)
- [x] Prism placement with the conquest prism item (wings since 5 minutes, map with fight places, neighbour allied since 5 minutes, villages limit, favourable balance), prism displayed on its map
- [x] Prism attack and defense : fight type 2 against the prism and its 7 defenders (reservists can take the place of lower grades), protection of 1h, balance and neighbour checks, alerts to the alignment, defense tab of the conquest panel, honor (+250 attack, +100 defense, -1% on defeat)
- [x] Zaap forbidden to an attacked enemy zone
- [x] Alignment prisons : defeat in front of an enemy prism or aggression lost in an enemy city or conquest village, jailer dialogs (bail of 1000 kamas doubled per grade, sentence of 10 minutes per grade, grades 9-10 kept), exits and teleport items forbidden to the prisoners
- [x] Prisoners freed by an ally (grades 9-10 can only leave this way) : lever of the prison (skill 179 "Actionner", map trigger action 8) used by a free player of the prisoners alignment, opens the bars for 60s (one way : only the prisoners can cross them) and frees the allies present ; a prisoner which frees its soul goes to the phoenix room of its prison (8316, 8320)
- [x] Prism level and grade : grade = alignment grade of the placer, level = grade / 2 rounded up (fight grade of the prism monster)
- [x] Teleport between the prisms, prismatic recall potion
- [x] Conquest villages : the 7 villages, their owner (default one on the first start), the subareas take the alignment of the owner, 17 capturable subareas by owned village, admin command `prism` into a village
- [x] Conquest villages attack : gate opened by a victory against its guards, prism room opened for half of the gate duration, heart fight (prism attack rules without the territory conditions), owner changed one minute after the closing of the room, enemies expelled, reserved subareas and zaap closed to the enemies while the gate is closed, admin command `prism attack`
- [x] Conquest villages advantages : Brigandins transporters reserved to the owner of the village (action `VILLAGE_TP`, message of the client "transporteur lié au prisme"), dialog condition `Pv` (village usable by the alignment of the player), Pandala dojos and harvests reserved by the access to the villages, Dopeul Dark Vlad spawning randomly in the groups of Dopeuls of the territory, Firefoux dungeon (Feudala) : a group with a Zilla in each of the six rooms, Firefact of the room dropped to each winner (condition `Mp` on the map of the player), Dikaprio takes the six Firefacts and the key before the Peki Peki, pyrotechnic workbench (skill 151 "Invoquer une Fée", craft without job, 61 firework recipes, reserved to the owner of the village when it is in a village), village potions (teleport to the heart of an owned village), sold by Brik Enbroc in the Brigandins village, stores of the villages reserved to the owner, guards of the Brigandins gate (robots and Bricoleur of the first platform)
- [ ] Conquest villages : reliable gate durations, room of Touchparak in the Firefoux dungeon (lever), Chaki Triss (second potion seller, not placed), multicolour and event fireworks recipes, monster group of the heart of the Zoths (164) to remove
- [x] Conquest balance (players of each alignment present into the territories) and territory bonus displayed (world balance and grade multiplier)
- [x] Territory bonus applied on the experience and the drops of the PvM fights, and on the harvested quantity (aligned players with the PvP enabled, into a territory of their alignment)
- [x] Aligned monsters (client alignment of the monsters) : an aligned group only attacks the players of the enemy alignment, and is generated with monsters of a single alignment, the guards of the owner of the territory (Pandala guards aggressive at 3 cells) ; prism grade = alignment grade of the placer, prism level (fights and sprite) = grade / 2 rounded up ; guards replaced when their territory changes of owner ; "World" tab of the conquest panel refreshed while open (CWJ/CWV) ; enemies fighting into a captured village are expelled at the end of their fight
- [x] Subareas neighbours (client data), used to place a prism next to a territory of its alignment
- [x] Mercenary alignment (Seriane-Kerm clan) : wings, grades, no honor lost when disabling the wings, "Disciple Mercenaire" appearance with the wings
- [ ] Mercenary ranks given by the clan leaders with a command
- [x] Pets: life points, ghosts, meals and soul eaters
- [x] Pets: the pet cannot follow its master on a mount (client message ERROR_88, pet hidden from the sprite while riding)

## World

- [x] Conquest information : "World" tab of the conquest panel, subarea alignment changes
- [x] Conquest information : prisms under attack (defense tab), villages (owner, gate and prism room), refreshed while the "World" tab is open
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
