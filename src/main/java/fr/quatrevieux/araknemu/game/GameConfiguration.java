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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game;

import fr.quatrevieux.araknemu.core.config.ConfigurationModule;
import fr.quatrevieux.araknemu.core.config.Pool;
import fr.quatrevieux.araknemu.core.config.PoolUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.common.value.qual.IntRange;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Configuration class for game server
 */
public final class GameConfiguration {
    public static final ConfigurationModule<GameConfiguration> MODULE = new ConfigurationModule<GameConfiguration>() {
        @Override
        public GameConfiguration create(Pool pool) {
            return new GameConfiguration(pool);
        }

        @Override
        public String name() {
            return "game";
        }
    };

    /**
     * Dungeon bosses (Gelées Royales, Dragon Cochon, Bouftou Royal, Tofu Royal, Shin Larve, Tanukouï San, Craqueleur Légendaire,
     * Koulosse, Scarabosse Doré, Batofu, Mob l'Eponge, Rat Blanc and Rat Noir, Corailleur Magistral, Kimbo, Gourlo le Terrible,
     * Abraknyde Ancestral, Bandits de Cania, Blop Multicolore Royal, Bworker, Chêne Mou, Crocabulia, Dark Vlad, Grozilla and Grasmera,
     * Kralamoure Géant, Maître Corbac, Maître Pandore, Meulou, Minotot, Moon, Ougah, Peki Peki, Skeunk, Tynril, Wa Wabbit, Roissingue)
     * and dopeuls
     */
    private static final String DEFAULT_CHALLENGES_BOSSES = "58,85,86,430,113,147,382,457,568,669,670,797,800,928,939,940,943,1027,1045,1051,"
        + "107,173,180,226,232,257,289,374,375,377,423,478,514,605,612,780,827,854,865,866,1057,1072,1085,1086,1087,1159,1188,"
        + "160,161,162,163,164,165,166,167,168,169,422,455,505,955,957,958,959,960,961,962,963,964,969,2608,2609,2691";

    private final PoolUtils pool;

    public GameConfiguration(Pool pool) {
        this.pool = new PoolUtils(pool);
    }

    /**
     * Get the server ID. By default 1
     */
    public int id() {
        return pool.integer("id", 1);
    }

    /**
     * Get the server port
     */
    public int port() {
        return pool.integer("server.port", 5555);
    }

    /**
     * Get the server IP address
     */
    public String ip() {
        return pool.string("server.ip", "127.0.0.1");
    }

    /**
     * Get the configured time zone.
     * Default: system default time zone
     */
    public ZoneId timezone() {
        return pool.zoneId("server.timezone", ZoneId.systemDefault());
    }

    /**
     * The maximum inactivity time, as duration
     * By default, 15min ("PT15M" or "15m")
     */
    public Duration inactivityTime() {
        return pool.duration("inactivityTime", Duration.ofMinutes(15));
    }

    /**
     * Maximum number of received packets per seconds per clients
     * When the limit is reached, the client session is closed
     */
    public int packetRateLimit() {
        return pool.integer("packetRateLimit", 100);
    }

    /**
     * Get the shutdown reminder delays, in minutes
     * The values are integer separated by a comma ","
     * Default value : "1,10,30,60,120"
     */
    public long[] shutdownReminderMinutes() {
        return Arrays.stream(StringUtils.split(pool.string("shutdownReminderMinutes", "1,10,30,60,120"), ","))
            .map(String::trim)
            .mapToLong(Long::parseLong)
            .sorted()
            .toArray()
        ;
    }

    /**
     * Get the refresh interval for the ban ip table
     * Default: 10 minutes (10m)
     */
    public Duration banIpRefresh() {
        return pool.duration("banip.refresh", Duration.ofMinutes(10));
    }

    /**
     * The interval between two automatic save of connected players
     * Note: Players are regularly saved apart of autosave, so it's not required to set a small value
     * Default: 4 hours (4h)
     */
    public Duration autosaveInterval() {
        return pool.duration("autosave.interval", Duration.ofHours(4));
    }

    /**
     * Enable automatic saving of connected players
     * Default: true
     */
    public boolean autosaveEnabled() {
        return pool.bool("autosave.enabled", true);
    }

    /**
     * Does preload is enabled for the given service
     * By default this value is true
     *
     * In case of submodule (i.e. preload.service.submodule), the preload will be checked on each part.
     * So if "preload.service" is false, "preload.service.submodule" will be considered as false
     *
     * @param service The service name
     *
     * @return true if preload is enabled
     *
     * @see PreloadableService#name() For the name of the server
     */
    public boolean preload(String service) {
        final String key = "preload." + service;

        for (int pos = key.indexOf('.'); pos != -1; pos = key.indexOf('.', pos + 1)) {
            if (!pool.bool(key.substring(0, pos), true)) {
                return false;
            }
        }

        return pool.bool(key, true);
    }

    /**
     * Get the configuration for the guild system
     */
    public GuildConfiguration guild() {
        return new GuildConfiguration();
    }

    /**
     * Get the configuration for the conquest system
     */
    public ConquestConfiguration conquest() {
        return new ConquestConfiguration();
    }

    /**
     * Get the configuration for the party system
     */
    public PartyConfiguration party() {
        return new PartyConfiguration();
    }

    /**
     * Get player configuration
     */
    public PlayerConfiguration player() {
        return new PlayerConfiguration();
    }

    /**
     * Get the chat configuration
     */
    public ChatConfiguration chat() {
        return new ChatConfiguration();
    }

    /**
     * Get the configuration for the game activity
     */
    public ActivityConfiguration activity() {
        return new ActivityConfiguration();
    }

    /**
     * Get the configuration for the Dofus economy
     */
    public EconomyConfiguration economy() {
        return new EconomyConfiguration();
    }

    /**
     * Get the marketplace bot configuration
     */
    public MarketplaceBotConfiguration marketplaceBot() {
        return new MarketplaceBotConfiguration();
    }

    /**
     * Is the game server started by this process ? Default: true
     */
    public boolean enabled() {
        return pool.bool("enabled", true);
    }

    /**
     * Get the configuration of the connection to the authentication server
     */
    public RealmConnectorConfiguration realm() {
        return new RealmConnectorConfiguration();
    }

    /**
     * Get the configuration for the fight system
     */
    public FightConfiguration fight() {
        return new FightConfiguration();
    }

    /**
     * Get the configuration for the energy of the players
     */
    public EnergyConfiguration energy() {
        return new EnergyConfiguration();
    }

    /**
     * Get the configuration for the mounts
     */
    public MountConfiguration mount() {
        return new MountConfiguration();
    }

    /**
     * Get the configuration for the jobs
     */
    public JobConfiguration job() {
        return new JobConfiguration();
    }

    /**
     * Get the configuration for the quests
     */
    public QuestConfiguration quest() {
        return new QuestConfiguration();
    }

    /**
     * Get the configuration of the traces : logs of the actions of the players and of the server
     */
    public TraceConfiguration trace() {
        return new TraceConfiguration();
    }

    public final class TraceConfiguration {
        /**
         * Trace the sessions (opened and closed, with the IP address, account and player), and the players entering the game
         * By default true
         */
        public boolean connection() {
            return pool.bool("trace.connection", true);
        }

        /**
         * Trace the characters : creation, deletion and level up
         * By default true
         */
        public boolean character() {
            return pool.bool("trace.character", true);
        }

        /**
         * Trace the fights : creation, start, end and cancellation
         * By default true
         */
        public boolean fight() {
            return pool.bool("trace.fight", true);
        }

        /**
         * Trace the exchanges : accepted exchanges with a player or a NPC, items bought and sold in the NPC stores and merchants
         * By default true
         */
        public boolean exchange() {
            return pool.bool("trace.exchange", true);
        }

        /**
         * Trace the marketplaces : items put on sale, taken back and bought
         * By default true
         */
        public boolean marketplace() {
            return pool.bool("trace.marketplace", true);
        }

        /**
         * Trace the server : start, stop, save and scheduled shutdown
         * By default true
         */
        public boolean server() {
            return pool.bool("trace.server", true);
        }

        /**
         * Trace the map changes of the players
         * By default false (verbose)
         */
        public boolean map() {
            return pool.bool("trace.map", false);
        }

        /**
         * Trace all the packets received and sent by the sessions
         * By default false (very verbose)
         */
        public boolean packets() {
            return pool.bool("trace.packets", false);
        }
    }

    public final class JobConfiguration {
        /**
         * Get the job experience multiplier, applied on the harvest and craft experience
         * The value should be a positive decimal number.
         * Default value : 1.0
         */
        public double xpRate() {
            final double rate = pool.decimal("job.rate.xp", 1.0);

            return rate > 0 ? rate : 1.0;
        }

        /**
         * Get the chance, in percent, to obtain a rare resource in addition to the normal harvest
         * (like a "Blé d'Or" when harvesting wheat, or a "Goujon Kiye" when fishing a gudgeon)
         * Set to 0 to disable the rare resources on harvest
         * Default value : 1.0
         */
        public double rareHarvestChance() {
            return Math.max(pool.decimal("job.harvest.rareChance", 1.0), 0);
        }
    }

    public final class QuestConfiguration {
        /**
         * Get the experience multiplier of the quest rewards
         * The value should be a positive decimal number.
         * Default value : 1.0
         */
        public double xpRate() {
            final double rate = pool.decimal("quest.rate.xp", 1.0);

            return rate > 0 ? rate : 1.0;
        }
    }

    public final class MountConfiguration {
        /**
         * Get the gestation speed multiplier of the mounts
         * The value should be a positive decimal number.
         * The gestation duration is divided by this value : use 60 to change the hours to minutes.
         * Default value : 1.0
         */
        public double gestationRate() {
            final double rate = pool.decimal("mount.rate.gestation", 1.0);

            return rate > 0 ? rate : 1.0;
        }
    }

    public final class PlayerConfiguration {
        /**
         * The player name regex
         */
        public String nameRegex() {
            return pool.string("player.name.regex", "[A-Z][a-z]+(-[A-Z]?[a-z]+)?");
        }

        /**
         * Minimal length of player name
         */
        public @Positive int nameMinLength() {
            return pool.positiveInteger("player.name.minLength", 2);
        }

        /**
         * Maximal length of player name
         */
        public @Positive int nameMaxLength() {
            return pool.positiveInteger("player.name.maxLength", 20);
        }

        /**
         * Maximal length for generated name
         */
        public @Positive int maxNameGeneratedLength() {
            return pool.positiveInteger("player.name.generated.maxLength", 8);
        }

        /**
         * Minimal length for generated name
         */
        public @Positive int minNameGeneratedLength() {
            return pool.positiveInteger("player.name.generated.minLength", 4);
        }

        /**
         * Maximum number for characters per account per server
         */
        public int maxPerAccount() {
            return pool.integer("player.max", 5);
        }

        /**
         * Maximum level of the players which can go back to Incarnam with the class statues of Astrub
         * By default 15 (the players of level lower than 16)
         */
        public @Positive int incarnamMaxLevel() {
            return pool.positiveInteger("player.incarnam.maxLevel", 15);
        }

        /**
         * Minimum level which needs secret answer for delete the character
         * By default, value is set to 20
         *
         * To change this value, you should also change in lang.swf, the value `C.SECRET_ANSWER_SINCE_LEVEL`
         */
        public @Positive int deleteAnswerLevel() {
            return pool.positiveInteger("player.deleteAnswerLevel", 20);
        }

        /**
         * Get the level up spell points
         * By default, value is set to 1
         */
        public @NonNegative int spellBoostPointsOnLevelUp() {
            return pool.nonNegativeInteger("player.level.spellPoints", 1);
        }

        /**
         * Get the level up characteristic points
         * By default, value is set to 5
         */
        public @NonNegative int characteristicPointsOnLevelUp() {
            return pool.nonNegativeInteger("player.level.characteristicPoints", 5);
        }

        /**
         * The life regeneration rate.
         * This is the number of milliseconds required to regenerate 1 life point. Set to 0 to disable.
         * By default 1000 (1 LP / sec)
         */
        public @NonNegative int baseLifeRegeneration() {
            return pool.nonNegativeInteger("player.lifeRegeneration.base", 1000);
        }

        /**
         * Restore life points when player reach a new level
         * By default true
         */
        public boolean restoreLifeOnLevelUp() {
            return pool.bool("player.restoreLifeOnLevelUp", true);
        }

        /**
         * Maximum number of contacts on each list (friends and enemies) of an account
         * By default 50
         */
        public @NonNegative int maxContacts() {
            return pool.nonNegativeInteger("player.contacts.max", 50);
        }

        /**
         * If true, all the zaaps are known by all the players, without having to discover them
         * By default false
         */
        public boolean allZaapsKnown() {
            return pool.bool("player.allZaapsKnown", false);
        }
    }

    public final class ChatConfiguration {
        /**
         * Get the waiting time in seconds for global channel flood
         *
         * Set to -1 for deactivate
         */
        public int floodTime() {
            return pool.integer("chat.flood.time", 30);
        }

        /**
         * Get list of default channels to add on character creation
         */
        public String defaultChannels() {
            return pool.string("chat.channels.default", "*#%!pi$:?");
        }

        /**
         * Channels to add on admin characters
         */
        public String adminChannels() {
            return pool.string("chat.channels.admin", "@");
        }

        /**
         * Interval of time for checking spam of messages or smileys
         * During this interval, the player can send a limited number of messages or smileys
         * Once it reached, the player should wait the end of the interval for send a new message
         * By default 30s
         */
        public Duration spamCheckInterval() {
            return pool.duration("chat.spam.interval", Duration.ofSeconds(30));
        }

        /**
         * Maximum number of messages or smileys per spam check interval
         * This value must be a positive integer (> 1)
         * By default 5
         */
        public @Positive int spamCheckMaxCount() {
            return pool.positiveInteger("chat.spam.max", 5);
        }
    }

    public final class ActivityConfiguration {
        /**
         * Number of threads to use for the activity service
         */
        public @Positive int threadsCount() {
            return pool.positiveInteger("activity.threadsCount", 1);
        }

        /**
         * Number of seconds for move monster groups
         * By default 120s = 2min
         */
        public int monsterMoveInterval() {
            return pool.integer("activity.monsters.moveInterval", 120);
        }

        /**
         * Percent of chance that a monster group on a map move
         * The value must be an integer value between ]0, 100]
         * By default 25%
         */
        public @IntRange(from = 0, to = 100) int monsterMovePercent() {
            return pool.percent("activity.monsters.movePercent", 25);
        }

        /**
         * The maximum move distance for monsters
         * By default 5
         */
        public @Positive int monsterMoveDistance() {
            return pool.positiveInteger("activity.monsters.moveDistance", 5);
        }

        /**
         * The delay divisor for respawn a monster group
         * With a factor of 2, the respawn will be 2 times faster
         * By default 1
         */
        public @Positive int monsterRespawnSpeedFactor() {
            return pool.positiveInteger("activity.monsters.respawnSpeedFactor", 1);
        }

        /**
         * The bonus (stars), in percent, earned per hour by a monster group which is not attacked
         * The bonus is applied on the experience and the item drops of the fight
         * By default 2% per hour
         */
        public @NonNegative int monsterBonusPerHour() {
            return pool.nonNegativeInteger("activity.monsters.bonusPerHour", 2);
        }

        /**
         * The maximum bonus (stars) of a monster group, in percent
         * The client displays one star for 20%, and red stars after 100%
         * By default 200% (i.e. experience and drops multiplied by 3)
         */
        public @NonNegative int monsterMaxBonus() {
            return pool.nonNegativeInteger("activity.monsters.maxBonus", 200);
        }

        /**
         * Multiplier of the bonus increase (stars) of a monster group which has won a fight against players
         * The group keeps its bonus, which then increases faster
         * By default 2 (i.e. 4% per hour with the default bonus per hour). Use 1 to disable
         */
        public @Positive int monsterWonFightBonusRate() {
            return pool.positiveInteger("activity.monsters.wonFightBonusRate", 2);
        }

        /**
         * The chance, in percent, that an available archmonster replaces a monster when a group which can contain it is generated
         * Only one archmonster of each species can be alive on the server
         * By default 10%
         */
        public @IntRange(from = 0, to = 100) int archmonsterChance() {
            return pool.percent("activity.monsters.archmonsterChance", 10);
        }

        /**
         * The chance, in percent, that a resource protector attacks the harvester at the end of a harvest
         * The harvest gives nothing, and the protector drops a bag of resources when defeated
         * Set to 0 to disable the resource protectors
         * By default 5%
         */
        public @IntRange(from = 0, to = 100) int resourceProtectorChance() {
            return pool.percent("activity.resourceProtectorChance", 5);
        }

        /**
         * The minimum delay before an archmonster can respawn after its capture
         * By default 6 hours
         */
        public Duration archmonsterMinRespawnDelay() {
            return pool.duration("activity.monsters.archmonsterMinRespawnDelay", Duration.ofHours(6));
        }

        /**
         * The maximum delay before an archmonster can respawn after its capture
         * By default 18 hours
         */
        public Duration archmonsterMaxRespawnDelay() {
            return pool.duration("activity.monsters.archmonsterMaxRespawnDelay", Duration.ofHours(18));
        }
    }

    public final class MarketplaceBotConfiguration {
        /**
         * Enable the marketplace bot, which puts items on sale on the marketplaces
         * By default false
         */
        public boolean enabled() {
            return pool.bool("marketplace.bot.enabled", false);
        }

        /**
         * Interval between two refills of the marketplaces
         * By default 30 minutes
         */
        public Duration interval() {
            return pool.duration("marketplace.bot.interval", Duration.ofMinutes(30));
        }

        /**
         * Maximum level of the items put on sale
         * The maximum level of the marketplace is also applied
         * By default 200
         */
        public @Positive int maxLevel() {
            return pool.positiveInteger("marketplace.bot.maxLevel", 200);
        }

        /**
         * Put equipments on sale (with random characteristics)
         * By default true
         */
        public boolean equipments() {
            return pool.bool("marketplace.bot.equipments", true);
        }

        /**
         * Number of different items put on sale by the bot, for each item type of a marketplace
         * By default 5
         */
        public @NonNegative int linesPerType() {
            return pool.nonNegativeInteger("marketplace.bot.linesPerType", 5);
        }

        /**
         * Number of lots put on sale for each item
         * For resources, it's the number of different lot sizes (1, 10 or 100), for equipments the number of items
         * By default 2
         */
        public @Positive int lotsPerLine() {
            return pool.positiveInteger("marketplace.bot.lotsPerLine", 2);
        }

        /**
         * Multiplier of the reference prices
         * By default 1.0
         */
        public double priceRate() {
            return pool.decimal("marketplace.bot.priceRate", 1d);
        }

        /**
         * Random variation of the prices, around the reference price
         * By default 0.15 (+/- 15%)
         */
        public double priceVariation() {
            return pool.decimal("marketplace.bot.priceVariation", .15d);
        }

        /**
         * Unit price discount for each bigger lot size
         * By default 0.05 (lots of 10 are 5% cheaper, lots of 100 are 10% cheaper)
         */
        public double bulkDiscount() {
            return pool.decimal("marketplace.bot.bulkDiscount", .05d);
        }

        /**
         * Drop rate, in percent, from which a dropped item is considered as common : its price is not increased
         * The price of the rarer items is multiplied by (rarityReferenceRate / best drop rate) ^ rarityExponent
         * The harvested items are always common, and the crafted items have the rarity of their rarest ingredient
         * By default 1.0 (1%)
         */
        public double rarityReferenceRate() {
            return pool.decimal("marketplace.bot.rarityReferenceRate", 1d);
        }

        /**
         * Exponent applied on the drop rate ratio to compute the rarity of an item
         * With the default values, an item dropped at 0.1% is 5.6 times more expensive, and at 0.001% 178 times more expensive
         * Use 0 to disable the rarity
         * By default 0.75
         */
        public double rarityExponent() {
            return pool.decimal("marketplace.bot.rarityExponent", .75d);
        }

        /**
         * Maximum price multiplier of the rare items
         * By default 1000
         */
        public double maxRarity() {
            return pool.decimal("marketplace.bot.maxRarity", 1000d);
        }

        /**
         * Item types never put on sale, separated by a comma
         * By default empty
         */
        public Set<Integer> excludedTypes() {
            return integers("marketplace.bot.excludedTypes");
        }

        /**
         * Item templates never put on sale, separated by a comma
         * By default empty
         */
        public Set<Integer> excludedItems() {
            return integers("marketplace.bot.excludedItems");
        }

        private Set<Integer> integers(String key) {
            return Arrays.stream(StringUtils.split(pool.string(key, ""), ","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toSet())
            ;
        }
    }

    public final class EconomyConfiguration {
        /**
         * Get the selling item to an NPC price multiplier
         * By default 0.1
         *
         * Should corresponds to "C.SELL_PRICE_MULTIPLICATOR" in lang_xx_xxx.swf
         */
        public double npcSellPriceMultiplier() {
            return pool.decimal("economy.npc.sellPriceMultiplier", .1d);
        }

        /**
         * The bank cost per item entries
         * The value must be a positive double
         * Default to 1
         * Set to 0 to disable the bank cost
         */
        public double bankCostPerEntry() {
            return pool.decimal("economy.bank.costPerEntry", 1);
        }

        /**
         * Duration before an item dropped on the ground of a map is removed
         * Default: 10 minutes (10m)
         */
        public Duration droppedItemLifetime() {
            return pool.duration("economy.droppedItem.lifetime", Duration.ofMinutes(10));
        }

        /**
         * Rate of the total price of the store items payed to start the merchant mode
         * Default: 0.001 (0.1%)
         */
        public double merchantTaxRate() {
            return pool.decimal("economy.merchant.taxRate", 0.001d);
        }

        /**
         * Maximum number of merchants on a single map
         * Default: 5
         */
        public @Positive int maxMerchantsPerMap() {
            return pool.positiveInteger("economy.merchant.maxPerMap", 5);
        }

        /**
         * Maximum number of different items stored into a house chest
         * Items which can be stacked on a stored item are always accepted
         * Default: 80
         */
        public @Positive int houseChestMaxItems() {
            return pool.positiveInteger("economy.houseChest.maxItems", 80);
        }

        /**
         * Maximum number of houses owned by an account
         * Default: 1
         */
        public @Positive int maxHousesPerAccount() {
            return pool.positiveInteger("economy.house.maxPerAccount", 1);
        }
    }

    /**
     * Connection to the authentication server (realm)
     */
    public final class RealmConnectorConfiguration {
        /**
         * Is the authentication server running in another process ? The game server then connects to its bus.
         * Else the authentication server must be enabled in this process. Default: false
         */
        public boolean remote() {
            return pool.bool("realm.remote", false);
        }

        /**
         * Host of the bus of the authentication server. Default: 127.0.0.1
         */
        public String host() {
            return pool.string("realm.host", "127.0.0.1");
        }

        /**
         * Port of the bus of the authentication server. Default: 4445
         */
        public int port() {
            return pool.integer("realm.port", 4445);
        }

        /**
         * The key shared with the authentication server (same value as its bus.key)
         */
        public String key() {
            return pool.string("realm.key", "");
        }

        /**
         * Delay before a new connection attempt, when the connection is lost or refused. Default: 5 seconds
         */
        public Duration reconnectDelay() {
            return pool.duration("realm.reconnectDelay", Duration.ofSeconds(5));
        }
    }

    public final class GuildConfiguration {
        /**
         * The guild name regex
         * Default value : [A-Z][a-z]+([ -][A-Za-z][a-z]+)*
         */
        public String nameRegex() {
            return pool.string("guild.name.regex", "[A-Z][a-z]+([ -][A-Za-z][a-z]+)*");
        }

        /**
         * Minimal length of guild name
         * Default value : 3
         */
        public @Positive int nameMinLength() {
            return pool.positiveInteger("guild.name.minLength", 3);
        }

        /**
         * Maximal length of guild name
         * Default value : 30
         */
        public @Positive int nameMaxLength() {
            return pool.positiveInteger("guild.name.maxLength", 30);
        }

        /**
         * Minimal number of members for a valid guild
         * A valid guild can access to boosts, tax collectors, mount parks and houses
         * The default value is 10
         */
        public @Positive int validMembers() {
            return pool.positiveInteger("guild.validMembers", 10);
        }

        /**
         * Rest delay, per guild level, before the guild can hire again a tax collector
         * on the sub area where one of its tax collectors has been removed or lost
         * Use 0 to disable
         * Default: 10 minutes per level
         */
        public Duration taxCollectorRestDelay() {
            return pool.duration("guild.taxCollector.restDelay", Duration.ofMinutes(10));
        }

        /**
         * Divider applied on the experience and kamas collected by a tax collector at the end of a PvM fight
         * The collected experience is computed like a winner player of the guild level, with the guild wisdom
         * Default: 10
         */
        public @Positive int taxCollectorRewardDivider() {
            return pool.positiveInteger("guild.taxCollector.rewardDivider", 10);
        }

        /**
         * Duration of the preparation of a tax collector attack
         * During this delay, the guild members can register as defenders, and the attackers can join the fight
         * Default: 45 seconds
         */
        public Duration taxCollectorAttackPreparation() {
            return pool.duration("guild.taxCollector.attackPreparation", Duration.ofSeconds(45));
        }

        /**
         * Placement time of the defenders of a tax collector, after their arrival in the fight
         * Default: 10 seconds
         */
        public Duration taxCollectorDefendersPlacement() {
            return pool.duration("guild.taxCollector.defendersPlacement", Duration.ofSeconds(10));
        }

        /**
         * Maximum number of defenders of a tax collector
         * Default: 7
         */
        public @Positive int taxCollectorMaxDefenders() {
            return pool.positiveInteger("guild.taxCollector.maxDefenders", 7);
        }

        /**
         * Maximum number of defenders of a tax collector placed on an indoor map (i.e. dungeon)
         * Default: 2
         */
        public @Positive int taxCollectorMaxIndoorDefenders() {
            return pool.positiveInteger("guild.taxCollector.maxIndoorDefenders", 2);
        }

        /**
         * Minimal age of a guild to buy a mount park
         * Use 0 to disable
         * Default: 2 months (60 days)
         */
        public Duration mountParkMinAge() {
            return pool.duration("guild.mountPark.minAge", Duration.ofDays(60));
        }

        /**
         * Minimal age of a guild to share a house
         * Use 0 to disable
         * Default: 2 months (60 days)
         */
        public Duration houseMinAge() {
            return pool.duration("guild.house.minAge", Duration.ofDays(60));
        }
    }

    public final class ConquestConfiguration {
        /**
         * Duration of the preparation of a prism attack
         * During this delay, the players of the prism alignment can register as defenders, and the attackers can join the fight
         * Default: 1 minute
         */
        public Duration prismAttackPreparation() {
            return pool.duration("conquest.prism.attackPreparation", Duration.ofMinutes(1));
        }

        /**
         * Placement time of the defenders of a prism, after their arrival in the fight
         * Default: 10 seconds
         */
        public Duration prismDefendersPlacement() {
            return pool.duration("conquest.prism.defendersPlacement", Duration.ofSeconds(10));
        }

        /**
         * Maximum number of defenders fighting for a prism. The other registered defenders are reservists.
         * Default: 7
         */
        public @Positive int prismMaxDefenders() {
            return pool.positiveInteger("conquest.prism.maxDefenders", 7);
        }

        /**
         * Delay after the placement of a prism, during which it cannot be attacked
         * Default: 1 hour
         */
        public Duration prismProtection() {
            return pool.duration("conquest.prism.protection", Duration.ofHours(1));
        }
    }

    public final class PartyConfiguration {
        /**
         * Maximum number of members of a party
         * Default value : 8
         */
        public @Positive int maxMembers() {
            return pool.positiveInteger("party.maxMembers", 8);
        }
    }

    public final class FightConfiguration {
        /**
         * The threads count for run fight actions and AI
         * This value should be greater than 2. A good value may be around 1 thread per 100 fights
         * By default, 4
         */
        public int threadsCount() {
            return pool.integer("fight.threadsCount", 4);
        }

        /**
         * The fight turn duration
         * The value should be a duration string like 30s, 1m10s
         * Default value : 30s
         */
        public Duration turnDuration() {
            return pool.duration("fight.turnDuration", Duration.ofSeconds(30));
        }

        /**
         * The placement duration for a PVM fight
         * The value should be a duration string like 30s, 1m10s
         * Default value : 45s
         */
        public Duration pvmPlacementDuration() {
            return pool.duration("fight.pvm.placementDuration", Duration.ofSeconds(45));
        }

        /**
         * Get the XP multiplier
         * The value should be a positive decimal number.
         * Default value : 1.0
         */
        public double xpRate() {
            return pool.decimal("fight.rate.xp", 1.0);
        }

        /**
         * Get the drop rate multiplier
         * The value should be a positive decimal number.
         * This value will modify the object drop chance, but not the maximum dropped items per monster
         * nor minimal discernment requirement.
         * Default value : 1.0
         */
        public double dropRate() {
            return pool.decimal("fight.rate.drop", 1.0);
        }

        /**
         * Get the mount capture rate multiplier
         * The value should be a positive decimal number.
         * This value multiplies the capture chance of the capture nets, limited to 100%.
         * Default value : 1.0
         */
        public double captureRate() {
            return pool.decimal("fight.rate.capture", 1.0);
        }

        /**
         * Get the initial erosion rate for fighters
         * This value is a percentage, representing the percent of damage that will be transformed to permanent life loss
         * It must be between 0 and 100, where 0 means no erosion and 100 means all damage are permanent
         * Default value : 10
         */
        public @NonNegative int initialErosion() {
            return pool.nonNegativeInteger("fight.initialErosion", 10);
        }

        /**
         * Number of turns a disconnected player can miss before leaving its fight
         * The disconnected player stays into the fight, its turns are passed, and it can come back by reconnecting.
         * Set to 0 to make the disconnected players leave their fight immediately.
         * Default value : 20
         */
        public @NonNegative int reconnectionTurns() {
            return pool.nonNegativeInteger("fight.reconnection.maxMissedTurns", 20);
        }

        /**
         * Does scripts are enabled for AI ?
         * Default value : true
         */
        public boolean scriptsEnabled() {
            return pool.bool("fight.ai.scripts.enable", true);
        }

        /**
         * Get the path where AI scripts are stored
         * Default value : "scripts/ai"
         */
        public Path scriptsPath() {
            return Paths.get(pool.string("fight.ai.scripts.path", "scripts/ai"));
        }

        /**
         * Enable hot reloading of AI scripts
         * When enabled, modifications of scripts will be taken into account without restarting the server
         * when a new fight is started.
         * It's advised to use this feature only in development environment, as it may have a performance impact.
         * Note that it's not necessary to enable this feature to allow loading of new scripts,
         * because when a new AI is requested, all scripts are reloaded.
         *
         * Default value : false
         */
        public boolean scriptsHotReload() {
            return pool.bool("fight.ai.scripts.hot-reload", false);
        }

        /**
         * Number of challenges drawn at the start of a PvM fight
         * By default 1
         */
        public @NonNegative int challengesCount() {
            return pool.nonNegativeInteger("fight.challenges.count", 1);
        }

        /**
         * Number of challenges drawn at the start of a fight against a dungeon group (i.e. group with a fixed team)
         * By default 2
         */
        public @NonNegative int dungeonChallengesCount() {
            return pool.nonNegativeInteger("fight.challenges.dungeonCount", 2);
        }

        /**
         * Monsters ids of the dungeon bosses and of the dopeuls
         * Some challenges, like "Borné", "Barbare", "Intouchable" and "Contamination", are not drawn against them
         * By default the bosses of the main dungeons and all the dopeuls
         */
        public Set<Integer> challengesBosses() {
            return Arrays.stream(StringUtils.split(pool.string("fight.challenges.bosses", DEFAULT_CHALLENGES_BOSSES), ","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toSet())
            ;
        }
    }

    public final class EnergyConfiguration {
        /**
         * Multiplier of the energy lost when a fight is lost
         * Set to 0 to disable the energy loss
         * By default 1
         */
        public double lossRate() {
            return Math.max(pool.decimal("player.energy.lossRate", 1), 0);
        }

        /**
         * Under this value, the player is warned that his energy is low
         * By default 1500
         */
        public @NonNegative int lowThreshold() {
            return pool.nonNegativeInteger("player.energy.lowThreshold", 1500);
        }

        /**
         * Energy points recovered for each hour spent offline
         * Set to 0 to disable the offline recovery
         * By default 60 (i.e. 1 point per minute)
         */
        public @NonNegative int offlineRecovery() {
            return pool.nonNegativeInteger("player.energy.offlineRecovery", 60);
        }

        /**
         * Multiplier of the offline recovery when the player is disconnected in a rest place:
         * a tavern (see restMaps), a class temple (see restSubAreas), or his house
         * By default 10
         */
        public @Positive int restRecoveryMultiplier() {
            return pool.positiveInteger("player.energy.restRecoveryMultiplier", 10);
        }

        /**
         * Maps considered as rest places (the taverns)
         * The values are map ids separated by a comma ","
         */
        public Set<Integer> restMaps() {
            return integers("player.energy.restMaps", "1907,5867,6021,6044,6064,10354");
        }

        /**
         * Sub areas considered as rest places (the class temples)
         * The values are sub area ids separated by a comma ","
         */
        public Set<Integer> restSubAreas() {
            return integers("player.energy.restSubAreas", "13,14,15,16,17,18,19,20,21,26,41");
        }

        /**
         * Maps of the phoenix statues, which resurrect the ghosts
         * The values are map ids separated by a comma ","
         */
        public Set<Integer> phoenixMaps() {
            return integers("player.energy.phoenixMaps", "268,270,844,1118,3360,5717,7796,7910,8054,8316,8320,8534,9227,9558,10347,10430,10590,10672");
        }

        /**
         * Maps of the cemeteries, where the ghosts are teleported when they free their soul
         * The nearest cemetery (using the world map coordinates) is used
         * The values are map ids separated by a comma ","
         */
        public Set<Integer> cemeteries() {
            return integers("player.energy.cemeteries", "844,1118,4761,5717,7910,8054,8204,8534,9227,9558,10340,10430,10590,10672");
        }

        /**
         * Energy points of a ghost resurrected by a phoenix statue
         * By default 1000
         */
        public @Positive int resurrectionEnergy() {
            return pool.positiveInteger("player.energy.resurrection", 1000);
        }

        private Set<Integer> integers(String key, String defaultValue) {
            return Arrays.stream(StringUtils.split(pool.string(key, defaultValue), ","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toSet())
            ;
        }
    }
}
