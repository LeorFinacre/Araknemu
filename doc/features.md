# Features

Everything the server implements on top of the original Araknemu, by theme.
The conditions, actions and database columns used by these features are listed in the [data reference](data-reference.md).

- [Social](#social)
- [Guilds](#guilds)
- [Economy](#economy)
- [Houses and mount parks](#houses-and-mount-parks)
- [Mounts](#mounts)
- [Pets](#pets)
- [Player](#player)
- [Alignments](#alignments)
- [Jobs](#jobs)
- [Quests](#quests)
- [Dopeuls](#dopeuls)
- [World](#world)
- [Monsters and fights](#monsters-and-fights)
- [Server](#server)

## Social

- **Friends and enemies**: contact lists stored per account. A notification is sent when a friend joins the game; it can be disabled in the account settings, shared by all the servers.
- **Marriage** with the priest of the Amakna chapel:
    - wedding hats and rings, the priest asks the groom and the bride;
    - divorce for 50000 kamas;
    - the spouse is shown in the friends list.
- **Join the spouse** from the friends list: teleportation on the outdoor maps of the same area, at less than 10 maps, and a compass to follow the spouse.
- **Party**: invite, accept or refuse, leave, kick (leader only), transfer the lead, up to 8 members (configurable).
    - Follow a member, "follow me all", locate the members with the compass.
    - Live updates of the members in the party panel: life, level, characteristics and equipment.
- **Chat channels**: party, guild and alignment channels, in exploration and in fight. The alignment channel is limited to the players of the same alignment, and forbidden to the neutral players and to the players with dishonor points.
- **Player information** ("whois"): account pseudo and current area of a player.
- **Emotes**: learn and play emotes. Sitting regenerates the life faster.
    - Emote pedestals are learned by clicking them: applause, wave, anger, fear, weapon, cross arms. The "hi" pedestal comes with the Forgerons dungeon maps.
    - Some emotes are taught by the NPCs at the dungeon exits: rest (Igloute, sandy dungeon), point (Maître Pandore, Pandikaze lair).

## Guilds

- Creation on the pedestal of the guild temple, with a guildalogemme.
- Members (with their alignment and last connection), ranks and rights, guild panel.
- Part of the PvM fights experience is shared with the guild.
- **Tax collectors**:
    - placement, with a rest delay on the sub area after a removal;
    - experience, kamas and items collected in the PvM fights, harvested by the members;
    - wandering on the map.
- **Tax collector attacks**: defenders registration, preparation countdown, loot shared between the attackers.
- Guild houses and mount parks: see [Houses and mount parks](#houses-and-mount-parks).

## Economy

- **Merchant mode**: player store, offline merchant sprite with a bag showing the sold items, sales summary at the next login. A tax applies, and the number of merchants per map is limited.
- **Marketplaces** ("hôtels de vente") of Astrub, Bonta, Brâkmar and Pandala:
    - sell by lots of 1, 10 or 100 with a tax, by category, with a maximum item level and a maximum number of items per account;
    - buy the cheapest lot of a line, search an item, average price;
    - the price of a sold item is credited on the seller bank; unsold items go back to the bank after the sell duration, with a notification at the next login;
    - Astrub: items of level 20 max, 5 items per account, tax 5%, 72 hours. The other cities: 20 items, tax 2%, 2 weeks.
    - tax of 1% only in Bonta and Brâkmar for the players of the city alignment.
- **Marketplace bot** (not on the official servers, disabled by default): keeps an offer of resources and equipments for servers with a small population.
    - Prices come from a reference table: market prices of the scroll resources, then estimated from the drops, harvests and crafts. A random variation applies, and big lots are cheaper.
    - The bot is never cheaper than the players, its kamas are destroyed, and its unsold items are removed when they expire.
    - Configurable: interval, maximum item level, equipments, offer size, prices, excluded item types and items.
- **Ground items**: drop items from the inventory, pick them up by walking on the cell. They are removed after a delay.
- **Ethereal weapons**: the resistance (effect 812) of the equipped weapon decreases by one at the end of each fight, or when leaving it with a penalty. The weapon is destroyed at 0.
- **Shields**: shield slot. A two-handed weapon and a shield cannot be equipped together: the other item is unequipped, like on the official servers.
- Usable items without effect are no longer consumed for nothing.
- **Gifts** (the five "Cadeaux de Nowel"): opening a gift gives one item drawn among its contents (`ITEM_GIFT` table, chance by weight), with the message of the obtained item. A gift can contain a gift of the lower size. The gifts show the effect "Qu'y a-t-il là dedans ?".

## Houses and mount parks

- **Houses**:
    - buy and sell (the seller receives the kamas in its bank, even offline), configurable number of houses per account;
    - lock code, visits, kick a visitor, hearth potion;
    - all the indoor maps of the houses.
- **Guild houses**: sharing, rights, emblem on the door, list of the guild houses with their skills, rest. The guild hearth potion opens the guild houses panel and teleports to one of them.
- **House chests**: storage with its own lock code. The content goes to the seller bank when the house is sold.
- **Trash cans**: public storages of Astrub shared by all the players, one at a time, like a bank ("Fouiller" skill).
- **Mount parks**:
    - owned by guilds: buy and sell, with a minimal guild age;
    - listed on the guild panel, guild park potion to teleport;
    - all the missing parks of the client are in the data.

## Mounts

- **Mounts**: certificates, shed of the mount parks (equip, unequip, certificate, free), riding from level 60 with the mount characteristics, rename, castrate.
- **Mount inventory**, limited by the mount pods.
- **Mount experience**: a percent of the fight experience goes to the ridden mount. It is reduced by the level difference, and increased by the spell "Apprivoisement de monture" if its buff is active at the end of the fight.
- **Park access**: the mounts of the shed go into the park (capacity, guild right). They are displayed on the park map, and listed on the guild panel. Managing the mounts of the other members needs a right.
- **Breeding items**: placed into the guild parks (capacity, guild right, resistance), unbreakable in the public parks. The mounts walk into the park, are attracted or pushed by the emotes, and the items change their gauges.
- **Breeding**:
    - details of the park mounts, mating when two fecundable mounts meet into the park;
    - gestation by generation (configurable gestation rate), births when the shed is opened;
    - inherited model (captured wild parents cross as their domestic model), ancestors and capacities;
    - babies growing with their maturity, tired mounts refusing the breeding items.
- **Capture** of the wild dragoturkeys: capture net and taming state of the spell "Apprivoisement de monture". The captured mount is equipped directly (configurable capture rate).

## Pets

- Pet slot displayed on the character. The pet loses life points when its master loses a fight, and becomes a ghost when it dies.
- **Meals**:
    - food dropped on the equipped pet, with minimal and maximal meal intervals;
    - obese and lean corpulence;
    - a gain every 3 meals on the characteristic of the third meal, with a weighted capital (wisdom 3, % damage 2, % resistance 4, damage and heal 8);
    - forgotten meals (life points lost) are checked when joining the game, and the Poudre d'Eniripsa restores a life point.
- **Soul eaters** gain their characteristics by killing monsters.
- The pet cannot follow its master on a mount: it is unequipped when the player rides, with the message of the client, and equipping a pet makes the player get off the mount.

## Player

- **Energy**:
    - lost on defeat, tomb then ghost at 0 energy;
    - cemeteries and phoenix statues; the Incarnam ghosts are sent to the Incarnam cemetery and phoenix;
    - recovered offline (faster in the taverns, temples and in the own house) and with items.
- **Auras** at level 100 and 200.
- **Party only fight** option for the team leader.
- **Boost food, blessings and curses** give their characteristics for a number of fights.
- **Class statues of Astrub**: go back to the start position of the class in Incarnam, up to the level 15 (configurable with `player.incarnam.maxLevel`).
- **Reset of the characteristics**:
    - free and unlimited with the Fée Risette in the Incarnam tavern, up to the level 30 (the scrolls are lost);
    - against doploons in the class temples, see [Dopeuls](#dopeuls).
- **Spell forget** with the client window: the chosen spell goes back to the level 1 and all its spell points are given back. Free with the Fée Risette up to the level 30, or against doploons in the temples.
- **Forget potions**:
    - spells and weapon masteries: one level forgotten, its spell points given back;
    - jobs: all the experience is lost;
    - tax collectors: one level of a spell or of a characteristic of the guild, its boost points given back. The member must be allowed to manage the boosts.

## Alignments

- **Alignments**: neutral, Bontarian, Brâkmarian and mercenary.
    - Honor and dishonor points, grades 1 to 10.
    - Wings enabled from the conquest window. Honor is lost when disabling them, except for the mercenaries.
    - Mercenaries with the wings look like the "Disciple Mercenaire".
    - "Neophyte" specialization on the alignment panel, alignment icon on the friends and guild lists.
- **Join or leave**:
    - join Bonta or Brâkmar with the militia masters: 10 "Épée de Boisaille" to Amayiro, 10 "Dagues de Boisaille" to Oto Mustam;
    - become neutral again with Morrie Gane at the Amakna castle: cost by grade, refused with dishonor or less than 14 days after the last change;
    - Morrie Gane also changes the alignment for free to join the minority alignment of the conquest (the lowest world balance).
- **PvP aggression**:
    - honor won or lost depending on the grades;
    - a dishonor point when aggressing a neutral player or a player without PvP mode, "dishonorable fight" message;
    - a winner with dishonor redeems one point instead, "act of bravery" message;
    - teams restricted to compatible alignments, losers sent back to their save position.
- **Dishonor sanctions** (texts of the client alignment panel), each one from a number of dishonor points:
    - 1: the bank, the alignment channel and the prisms are refused;
    - 2: the zaapis;
    - 3: the zaaps;
    - 4: the merchant mode;
    - 5: the marketplaces and the mount sheds;
    - 6 to 9: flavour texts of the client, without effect.
- **Zaapis**: 10 kamas instead of 20 for the players of the city alignment. They are forbidden to the enemy alignment and from 2 dishonor points.
- **Orders and feats**:
    - alignment level (0 to 100), join an order of the alignment;
    - specialization given by the order and the level;
    - feats ("dons") giving their characteristics: resistances, vitality, initiative;
    - extra energy lost by the PvP losers with the "Affaiblissement" and "Perte d'énergie" feats.
- **Alignment quests**: each finished alignment quest gives one alignment level, only to the aligned players (100 quests to reach the level 100).
    - The 20 first quests of Bonta (Amayiro) and Brâkmar (Oto Mustam) are playable, in order, then Bonta 21 to 24 and Brâkmar 21 to 23 (Bonta 26, 27, 29 and 33 are ready).
    - Their mechanics: monsters dropping quest items only during the quest, roaming monsters to hunt, crates to carry (free pods), dated permissions to wait for, a gate to reach, tombs only open to the ghosts, objects searched with an equipped shovel, taxes to collect in the taverns (some by fighting the tavern keeper), a meeting at a given hour, a guard sleeping at night, potatoes to pick up and peel.

## Jobs

- Learn jobs from the job masters, job tools, job experience and pods bonus.
- **Harvest**:
    - quantity, duration and experience by job level, random respawn delay per resource, full inventory check, fishing range of the rod;
    - rare resources of the farmers and fishermen (like the "Blé d'Or" or the "Goujon Kiye"), obtained in addition to the harvest (1% by default, `job.harvest.rareChance`) or dropped by the resource protectors.
- **Resource protectors**: a protector may attack the harvester at the end of a harvest (configurable chance, grade by job level). It drops a bag giving 50 resources.
- **Craft**:
    - workshops and recipes, slots and success chance by job level;
    - a failed craft or an invalid recipe loses the ingredients;
    - experience for the recipes adapted to the job level;
    - repeat the last recipe, stop it, put back the last ingredients.
- **Crafts without job**: the recipes of a skill of no job (like "Concasser des ressources" of the Concasseur Munster) are usable by everyone, always succeed and give no experience.
- **Public mode**: a crafter next to a workshop of its job, with its tool, can be asked by the other players (or invite them) for a secure craft.
    - Both players put ingredients. The customer gives a payment, and a second payment given only if the craft succeeds.
    - The item goes to the customer, the experience and the payments to the crafter. An invalid recipe consumes nothing.
- **Craftsmen book**: online crafters in public mode by job (level, position, in workshop, appearance), updated live.
- **Job options**: crafter options (not free, free if failed, resources needed) and minimum slots, saved and shown in the craftsmen book.
- **Smithmagic** by the forgemagus, carvmagus, shoemagus, jewelmagus and costumagus, on the magic workshops:
    - runes: critical success, neutral success (other characteristics lost) or failure, with chances depending on the line and the item state. Overmax and exotic lines are limited to a weight of 100;
    - well: the excess of lost weight is stored on the item (hidden effect) and absorbs the next losses;
    - element potions on the weapons (neutral damage changed to fire, water, air or earth), signature rune at level 100;
    - job experience by item level and rune weight.
- **Hunting**: the monsters drop meats to the hunters fighting with a hunting weapon ("Arme de chasse"), from the level of the meat in the hunter job. Each hunter tries the meats of each defeated monster, in addition to the other drops. The hunter experience is earned by preparing the meats.
- **Incarnations**: the weapons of the bandits (Arc du bandit archer, Epée du bandit fine-lame, Bâton du bandit baroudeur, Baguette du bandit ensorceleur) transform the character who equips them : appearance and the 20 spells of the bandit. The experience won in fight goes to the weapon (level 1 to 50, effect "Incarnation de niveau"), whose spells are raised on the levels 10, 20, 30, 40 and 50. Equipping the weapon dismounts the character, who cannot ride while transformed.
- **Obvijevans** (living items): dropped on an equipped item of their type (cape, hat, amulet or ring), they are associated to it and change its appearance. They can be dissociated, change their skin (from 1 to their level, up to 20), and eat an item of their type every 12 hours : the experience is the half of the level of the eaten item. A meal given less than 12 hours after the previous one makes them fat (they refuse to eat until 12 hours have passed), and they become lean after 3 days without meal.
- **Job scrolls** ("Parchemin de Bûcheron"...): 100 experience points in the job of the scroll, without the experience rate. Refused with the client message when the job is not practiced.
- **Breaking items** with "Briser un objet" of the Concasseur Munster, usable by everyone: the equipment put on the table (up to 8 slots, repeatable) is destroyed and gives a "Fragment Magique". Using the fragment gives its runes. Rules of the wiki "Les taux de brisage":
    - light characteristics (Fo, Vi, Sa, Ini...): power = value x 2/3 x random(0.9 to 1.1), converted to the biggest runes first (Ra Fo sure from +34, Pa Fo from +9, Ra Vi from +104), the decimal part is the chance of one more base rune;
    - heavy characteristics without lower tier (Ga Pa, Ga Pme, Po, Cri, Invo, Do, So...): at most one rune per line, chance depending on the item level, limited to 66.66%;
    - the negative lines give nothing.

## Quests

- Quests book with the steps and objectives. Rewards: experience, kamas, items, emotes, jobs, spells.
- Quests started and objectives validated from the NPC dialogs. The NPC questions depend on the player and on the quests state.
- A green "!" is shown over the NPCs which offer a quest to the player.
- **Objectives validated automatically**:
    - talk to a NPC, bring or show items;
    - discover a map or an area;
    - win a fight against monsters, or fight a NPC whatever the outcome;
    - find a quest item in a chest or on a cell;
    - stop on a cell of the map (like the breach of the gate of Brâkmar);
    - search an object of the map with an equipped tool;
    - use a quest item on an object of the map (like a cake dropped in a house).
- Race objectives, ordered objectives, "talk again" objective available once the others are done.
- Repeatable quests with a delay, fights started by a NPC, rewards depending on the player level.
- **Quest items dropped by the monsters**: the drop has conditions (like a quest in progress). The item is only given to the winners checking them, never to the tax collectors.
- **Quests wired to their NPCs**:
    - Incarnam quests (dialogs rebuilt from the 1.29 texts);
    - Astrub quests: general quests, class quests (except the Pandawa one) followed by the "Dévotion" quest, Anta Brok trades;
    - "L'éternelle moisson" (Dofus Ocre): started by Otomaï with the "Capture d'âmes" spell from level 40. His assistant takes the souls of the required monsters from the full soul stones (the other souls stay in the stones). Perfect soul stones (100% capture) are given at each step, and the giant Kralamoure soul is captured with the gargantuan stone at the end of a won fight;
    - alignment quests, see [Alignments](#alignments).

## Dopeuls

- Daily fight against the dopeul of each class temple, with a grade depending on the player level (levels 20 to 200).
- Reward from the temple master, given as soon as the master is talked to: doploon of the class, kamas and experience depending on the player level.
- Dopeul certificates dated with the day of the fight (effect "Reçu le").
- "Fight each dopeul" quest: the 12 dopeuls in any order, then the reward from any master.
- **Doploons exchanges** with the temple masters: characteristic scrolls (each temple or this temple), special spell of the class, key ring (listing the keys of the 38 dungeons), guildalogem.
- **Temple master services** against doploons:
    - reset of the characteristics to 0 for 1 doploon of the class, once per character (the scrolls are lost);
    - spell forget for 7 doploons of the class or 1 of each temple, paid only when a spell is forgotten.
- Temple merchants: sales and exchanges.

## World

- **Interactive objects**: wells, cave passages, skill registry used by the other features.
- **Clickable map objects**: the action is performed only when the object is clicked (guild pedestal, emote pedestals, searched objects).
- **Cave passages on plates**: a cave opens only when several plates are stepped on by players at the same time (first use: the Incarnam dungeon entrance).
- **Map triggers with conditions**, like a teleport only open to the ghosts (the tombs of the alignment quests).
- **Condition on the hour** of the server time, like a NPC only found in the evening.
- **Quest objects of the maps**: piles picked up with the skill "Ramasser" (like the potatoes of the militia kitchen), quest crafts without job (like peeling the potatoes).
- **Zaaps and zaapis**: discovered on use, travel cost by distance, save position.
- **Data fixes**:
    - no more random groups in the dungeon rooms of a fixed group;
    - brigandin transporter with its 1.29 dialogs;
    - Dark Vlad labyrinth: entrance with a Karne rider nail, teleport after the victory;
    - Ogivol's double, reward of the Wa Wabbit (staff, cape or crown, dialog of the 1.29 lang);
    - spell "Pile ou Face" with a single heal line;
    - scroll seller of Astrub (5,-20) removed.

## Monsters and fights

- **Aggressive monsters**: a group attacks the players entering its aggression area. The player stops on the cell before a targeted group. The aggression distance can change with the grade of the monster (like the militiamen of Bonta and the warriors of Brâkmar: 4 cells at level 20, up to 8 cells at level 100). The monsters never spawn nor walk into the mount parks.
- **Monster group stars**: bonus over time on the experience and the drops. The stars are kept when the monsters win, and then increase twice faster (`activity.monsters.wonFightBonusRate`).
- **Archmonsters**: random replacement of a monster when a group is generated, also in the fixed groups. Only one is alive per species on the server.
- **Wanted monsters** (like Fouduglen): only one alive on the server.
- **Roaming monster groups**: a group spawns on a single map at a time, randomly selected among its positions at each respawn. Used for rare monsters wandering in a sub area or along a road, like the Bandits de Cania on the road to Bonta.
- **Training dummies**: the Poutch Ingball of the Kanojedo pass their turn.
- **Monster AI**:
    - a monster with an unknown AI type plays with the aggressive AI, instead of never ending its turn (e.g. the Sadida doll "La Bloqueuse");
    - the monsters target the last known position of an invisible fighter (where it became invisible, updated when it casts a spell): they move to this cell, and attack the fighter if it is still on it.
- **Soul stones**: the spell "Capture d'âmes" (taught at the end of the Bulbes dungeon) and an equipped soul stone capture the defeated group. The capture chance grows with the stone power and the spell level.
    - The full stone is released in the arenas of Bonta and Brâkmar.
    - The spiritual gems ("Gemme Spirituelle de Bouftou Royal"...) release their fixed group (a boss and its monsters) in the same arenas.
    - Only its owner can attack the group during 10 minutes, and the group cannot be captured again.
- **Fight challenges**: one challenge drawn at the start of each PvM fight, two against a dungeon group (45 challenges, configurable).
    - Conditions on the teams (several allies, both genders), on the known spells (Cawotte level 5 for "Jardinier", a heal spell for "Incurable"), or on the monsters levels ("Cruel", "Ordonné").
    - Incompatible challenges are never drawn together. Barbare, Intouchable, Borné and Contamination are never drawn against a dungeon boss or a dopeul. "Partage" and "Chacun son monstre" are only drawn with several players.
    - +30% bonus when the characters are outnumbered by a strong enough group.
    - Target shown on request, success or failure displayed during the fight and at its end. Each succeeded challenge increases the experience and the drops of the fight.
- **Fight reconnection**: a player disconnected during an active fight stays in it, and the other fighters are told how many turns it has to come back (`fight.reconnection.maxMissedTurns`, 20 by default, 0 to leave immediately).
    - Its turns are passed, with the number of remaining turns. It leaves the fight (and loses) after missing them all.
    - Logging in again with the character brings it back into the fight, with its life, buffs, cell, turn order, challenges and visible traps, and the other fighters are told it is back.
    - A player disconnected during the placement still leaves the fight.
- Fight details: move duration following the client walk and run speeds, ridden mount displayed, error message on a refused kick, glyphs on the same cell, static invocations counted in the summons limit.

## Server

- **Several game servers with one authentication server**: game servers running in other processes, or on other machines, connect to the bus of the authentication server. See [Several game servers](multi-server.md).
- **Traces** for debugging, written into `logs/trace.log` and enabled by category in `config.ini`:
    - connections (sessions with IP, account and player, players entering the game);
    - characters (creation, deletion, level up);
    - fights (creation, start, end with duration and winners, cancellation);
    - exchanges (with players and NPCs, NPC stores, merchants);
    - marketplaces (items put on sale with the tax, taken back, bought);
    - server (start, stop, saves, scheduled shutdown);
    - map changes and packets (disabled by default, verbose).
- **Rates** of the experience, drops, job experience, quest experience, mount capture and gestation.
- **Client admin menu** (`resources/client/menuadmin.xml`, to copy next to the client `loader.swf`): SHIFT + right click on a player with an admin account runs the admin commands without typing them. All its commands are checked by a test.
- **Items effects data** in the `ITEM_EFFECT` table: type of each effect and modified characteristic, with the description of the client lang. The 166 effects only known by the client are ignored.
- **Characteristics**: immutable and shared characteristics for the world data (monster grades, race stats), parsing cache, no boxing in the fights.
- **Custom checkstyle checks**: each packet links the client source which sends or handles it, the repositories are only used by the services, and each packet sent to the client has its test class.
- The boot fails when a server port is already used.
