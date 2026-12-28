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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameConfigurationTest extends GameBaseCase {
    private GameConfiguration configuration;

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();

        configuration = app.configuration().module(GameConfiguration.MODULE);
    }

    @Test
    void values() {
        assertEquals(2, configuration.id());
        assertEquals(456, configuration.port());
        assertEquals("10.0.0.5", configuration.ip());
        assertEquals(Duration.ofMinutes(15), configuration.inactivityTime());
        assertEquals(100, configuration.packetRateLimit());
        assertArrayEquals(new long[] {1, 10, 30, 60, 120}, configuration.shutdownReminderMinutes());
        assertEquals(Duration.ofMinutes(10), configuration.banIpRefresh());
    }

    @Test
    void marketplaceBotDefaults() {
        GameConfiguration.MarketplaceBotConfiguration bot = configuration.marketplaceBot();

        assertFalse(bot.enabled());
        assertEquals(Duration.ofMinutes(30), bot.interval());
        assertEquals(200, bot.maxLevel());
        assertTrue(bot.equipments());
        assertEquals(5, bot.linesPerType());
        assertEquals(2, bot.lotsPerLine());
        assertEquals(1, bot.priceRate());
        assertEquals(.15, bot.priceVariation());
        assertEquals(.05, bot.bulkDiscount());
        assertEquals(1, bot.rarityReferenceRate());
        assertEquals(.75, bot.rarityExponent());
        assertEquals(1000, bot.maxRarity());
        assertTrue(bot.excludedTypes().isEmpty());
        assertTrue(bot.excludedItems().isEmpty());
    }

    @Test
    void traceDefaults() {
        GameConfiguration.TraceConfiguration trace = configuration.trace();

        assertTrue(trace.connection());
        assertTrue(trace.character());
        assertTrue(trace.fight());
        assertTrue(trace.exchange());
        assertTrue(trace.marketplace());
        assertTrue(trace.server());
        assertFalse(trace.map());
        assertFalse(trace.packets());
    }

    @Test
    void preload() {
        assertTrue(configuration.preload("bar"));
        assertTrue(configuration.preload("bar.baz"));
        assertFalse(configuration.preload("foo"));
        assertFalse(configuration.preload("foo.bar"));
        assertFalse(configuration.preload("foo.bar.baz"));
    }

    @Test
    void chat() {
        assertEquals(30, configuration.chat().floodTime());
        assertEquals("*#%!pi$:?", configuration.chat().defaultChannels());
        assertEquals("@", configuration.chat().adminChannels());
        assertEquals(Duration.ofSeconds(30), configuration.chat().spamCheckInterval());
        assertEquals(5, configuration.chat().spamCheckMaxCount());
    }

    @Test
    void player() {
        assertEquals(20, configuration.player().deleteAnswerLevel());
        assertEquals(4, configuration.player().minNameGeneratedLength());
        assertEquals(8, configuration.player().maxNameGeneratedLength());
        assertEquals(1, configuration.player().spellBoostPointsOnLevelUp());
        assertEquals(5, configuration.player().characteristicPointsOnLevelUp());
        assertEquals(1000, configuration.player().baseLifeRegeneration());
        assertTrue(configuration.player().restoreLifeOnLevelUp());
        assertEquals(50, configuration.player().maxContacts());
        assertFalse(configuration.player().allZaapsKnown());
    }

    @Test
    void guild() {
        assertEquals("[A-Z][a-z]+([ -][A-Za-z][a-z]+)*", configuration.guild().nameRegex());
        assertEquals(3, configuration.guild().nameMinLength());
        assertEquals(30, configuration.guild().nameMaxLength());
        assertEquals(10, configuration.guild().validMembers());
        assertEquals(Duration.ofMinutes(10), configuration.guild().taxCollectorRestDelay());
        assertEquals(10, configuration.guild().taxCollectorRewardDivider());
        assertEquals(Duration.ofDays(60), configuration.guild().mountParkMinAge());
    }

    @Test
    void conquest() {
        assertEquals(Duration.ofMinutes(1), configuration.conquest().prismAttackPreparation());
        assertEquals(Duration.ofSeconds(10), configuration.conquest().prismDefendersPlacement());
        assertEquals(7, configuration.conquest().prismMaxDefenders());
        assertEquals(Duration.ofHours(1), configuration.conquest().prismProtection());
    }

    @Test
    void party() {
        assertEquals(8, configuration.party().maxMembers());
    }

    @Test
    void activity() {
        assertEquals(1, configuration.activity().threadsCount());
        assertEquals(120, configuration.activity().monsterMoveInterval());
        assertEquals(25, configuration.activity().monsterMovePercent());
        assertEquals(1, configuration.activity().monsterRespawnSpeedFactor());
        setConfigValue("activity.monsters.respawnSpeedFactor", "3");
        assertEquals(5, configuration.activity().monsterMoveDistance());
        setConfigValue("activity.monsters.moveDistance", "3");
        assertEquals(3, configuration.activity().monsterMoveDistance());
        assertEquals(2, configuration.activity().monsterBonusPerHour());
        assertEquals(200, configuration.activity().monsterMaxBonus());
        setConfigValue("activity.monsters.bonusPerHour", "5");
        setConfigValue("activity.monsters.maxBonus", "100");
        assertEquals(5, configuration.activity().monsterBonusPerHour());
        assertEquals(100, configuration.activity().monsterMaxBonus());
        assertEquals(2, configuration.activity().monsterWonFightBonusRate());
        setConfigValue("activity.monsters.wonFightBonusRate", "3");
        assertEquals(3, configuration.activity().monsterWonFightBonusRate());
    }

    @Test
    void economy() {
        assertEquals(0.1, configuration.economy().npcSellPriceMultiplier());
        assertEquals(1, configuration.economy().bankCostPerEntry());
        assertEquals(Duration.ofMinutes(10), configuration.economy().droppedItemLifetime());
        assertEquals(0.001, configuration.economy().merchantTaxRate());
        assertEquals(5, configuration.economy().maxMerchantsPerMap());
        assertEquals(80, configuration.economy().houseChestMaxItems());
        assertEquals(1, configuration.energy().lossRate());
        assertEquals(1500, configuration.energy().lowThreshold());
        assertEquals(60, configuration.energy().offlineRecovery());
        assertEquals(10, configuration.energy().restRecoveryMultiplier());
        assertEquals(1000, configuration.energy().resurrectionEnergy());
        assertTrue(configuration.energy().restMaps().contains(10354));
        assertTrue(configuration.energy().restSubAreas().contains(13));
        assertEquals(18, configuration.energy().phoenixMaps().size());
        assertTrue(configuration.energy().phoenixMaps().containsAll(Arrays.asList(8316, 8320)));
    }

    @Test
    void job() {
        assertEquals(1.0, configuration.job().xpRate());
        setConfigValue("job.rate.xp", "2.5");
        assertEquals(2.5, configuration.job().xpRate());
        setConfigValue("job.rate.xp", "-1");
        assertEquals(1.0, configuration.job().xpRate());

        assertEquals(1.0, configuration.job().rareHarvestChance());
        setConfigValue("job.harvest.rareChance", "0.5");
        assertEquals(0.5, configuration.job().rareHarvestChance());
        setConfigValue("job.harvest.rareChance", "-1");
        assertEquals(0, configuration.job().rareHarvestChance());
    }

    @Test
    void quest() {
        assertEquals(1.0, configuration.quest().xpRate());
        setConfigValue("quest.rate.xp", "3");
        assertEquals(3.0, configuration.quest().xpRate());
        setConfigValue("quest.rate.xp", "0");
        assertEquals(1.0, configuration.quest().xpRate());
    }

    @Test
    void fight() {
        assertEquals(4, configuration.fight().threadsCount());
        setConfigValue("fight.threadsCount", "8");
        assertEquals(8, configuration.fight().threadsCount());

        assertEquals(Duration.ofSeconds(30), configuration.fight().turnDuration());
        setConfigValue("fight.turnDuration", "1m30s");
        assertEquals(Duration.ofSeconds(90), configuration.fight().turnDuration());

        assertEquals(Duration.ofSeconds(45), configuration.fight().pvmPlacementDuration());
        setConfigValue("fight.pvm.placementDuration", "1m30s");
        assertEquals(Duration.ofSeconds(90), configuration.fight().pvmPlacementDuration());

        assertEquals(1.0, configuration.fight().xpRate());
        assertEquals(1.0, configuration.fight().dropRate());
        assertEquals(1.0, configuration.fight().captureRate());
        assertEquals(10, configuration.fight().initialErosion());
        assertEquals(20, configuration.fight().reconnectionTurns());
        setConfigValue("fight.reconnection.maxMissedTurns", "5");
        assertEquals(5, configuration.fight().reconnectionTurns());
        assertTrue(configuration.fight().scriptsEnabled());
        assertFalse(configuration.fight().scriptsHotReload());
        assertEquals(Paths.get("scripts/ai"), configuration.fight().scriptsPath());

        assertEquals(1, configuration.fight().challengesCount());
        assertEquals(2, configuration.fight().dungeonChallengesCount());
        assertTrue(configuration.fight().challengesBosses().containsAll(Arrays.asList(147, 180, 160, 2691)));
        setConfigValue("fight.challenges.count", "2");
        setConfigValue("fight.challenges.dungeonCount", "3");
        setConfigValue("fight.challenges.bosses", "12, 34");
        assertEquals(2, configuration.fight().challengesCount());
        assertEquals(3, configuration.fight().dungeonChallengesCount());
        assertEquals(new HashSet<>(Arrays.asList(12, 34)), configuration.fight().challengesBosses());
    }

    @Test
    void autosave() {
        assertTrue(configuration.autosaveEnabled());
        assertEquals(Duration.ofHours(4), configuration.autosaveInterval());

        setConfigValue("autosave.enabled", "no");
        setConfigValue("autosave.interval", "30s");

        assertFalse(configuration.autosaveEnabled());
        assertEquals(Duration.ofSeconds(30), configuration.autosaveInterval());
    }

    @Test
    void timezone() {
        assertEquals("Europe/Paris", configuration.timezone().getId());

        setConfigValue("server.timezone", "America/Bogota");

        assertEquals("America/Bogota", configuration.timezone().getId());
    }

    @Test
    void enabled() {
        assertTrue(configuration.enabled());
    }

    @Test
    void realmDefaults() {
        assertFalse(configuration.realm().remote());
        assertEquals("127.0.0.1", configuration.realm().host());
        assertEquals(4445, configuration.realm().port());
        assertEquals("", configuration.realm().key());
        assertEquals(Duration.ofSeconds(5), configuration.realm().reconnectDelay());
    }
}
