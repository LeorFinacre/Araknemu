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
 * Copyright (c) 2017-2026 Leor Finacre
 */

package fr.quatrevieux.araknemu.network;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Check that the generation of each packet sent to the client is tested (issue #153)
 *
 * Each class of a network "out" package must have its own test class, which checks the generated string.
 */
class PacketGenerationTestedTest {
    private static final Path SOURCES = Paths.get("src/main/java/fr/quatrevieux/araknemu/network");
    private static final Path TESTS = Paths.get("src/test/java/fr/quatrevieux/araknemu/network");

    /**
     * Packets without a test class before the rule. TODO: write their tests, then remove them from this list
     */
    private static final Set<String> NOT_TESTED_YET = new HashSet<>(Arrays.asList(
        "game/out/alignment/ChangeSpecialization",
        "game/out/alignment/ConquestBalance",
        "game/out/alignment/ConquestBonus",
        "game/out/chat/AbstractChatMessage",
        "game/out/contact/ContactFormat",
        "game/out/exchange/CrafterListEntry",
        "game/out/exchange/marketplace/MarketplaceAveragePrice",
        "game/out/exchange/marketplace/MarketplaceLineMovement",
        "game/out/exchange/marketplace/MarketplaceLines",
        "game/out/exchange/marketplace/MarketplaceSearchResult",
        "game/out/exchange/marketplace/MarketplaceSellList",
        "game/out/exchange/marketplace/MarketplaceSellMovement",
        "game/out/exchange/marketplace/MarketplaceTemplateMovement",
        "game/out/exchange/marketplace/MarketplaceTemplates",
        "game/out/exchange/movement/CoopExchangeObject",
        "game/out/exchange/movement/PaymentExchangeKamas",
        "game/out/exchange/movement/PaymentExchangeObject",
        "game/out/fight/challenge/FightChallengeInfo",
        "game/out/guild/GuildBoosts",
        "game/out/guild/GuildGeneralInformation",
        "game/out/guild/GuildHouses",
        "game/out/guild/GuildMembers",
        "game/out/guild/GuildStats",
        "game/out/guild/GuildTaxCollectorRemoved",
        "game/out/guild/GuildTaxCollectors",
        "game/out/guild/GuildTaxCollectorsNotAvailable",
        "game/out/guild/OpenGuildPanel",
        "game/out/guild/TaxCollectorAttackMessage",
        "game/out/guild/TaxCollectorAttackers",
        "game/out/guild/TaxCollectorDefenders",
        "game/out/guild/TaxCollectorMessage",
        "game/out/guild/TaxCollectorRestingMessage",
        "game/out/house/HouseGuildInfos",
        "game/out/house/HouseList",
        "game/out/house/HouseLockState",
        "game/out/house/HouseProperties",
        "game/out/house/HousePurchaseResult",
        "game/out/house/HouseSaleClosed",
        "game/out/house/HouseSalePriceChanged",
        "game/out/house/KeyCodeClosed",
        "game/out/house/KeyCodeResult",
        "game/out/house/OpenHouseSale",
        "game/out/house/OpenKeyCode",
        "game/out/info/ItemInformation",
        "game/out/info/MarketplaceMessage",
        "game/out/job/CraftIcon",
        "game/out/job/CrafterReference",
        "game/out/job/JobError",
        "game/out/job/JobLevelUp",
        "game/out/job/JobOptions",
        "game/out/job/JobRemoved",
        "game/out/job/JobSkills",
        "game/out/job/JobToolEquipped",
        "game/out/job/JobXp",
        "game/out/mount/MountData",
        "game/out/mount/MountDetails",
        "game/out/mount/MountEquipError",
        "game/out/mount/MountEquipped",
        "game/out/mount/MountName",
        "game/out/mount/MountPods",
        "game/out/mount/MountUnequipped",
        "game/out/mount/MountXpPercent",
        "game/out/mount/ParkMountAdded",
        "game/out/mount/ParkMountRemoved",
        "game/out/mount/RidingState",
        "game/out/mount/ShedMountAdded",
        "game/out/mount/ShedMountRemoved",
        "game/out/mountpark/MountParkItems",
        "game/out/mountpark/MountParkProperties",
        "game/out/mountpark/MountParkSaleClosed",
        "game/out/mountpark/OpenMountParkSale",
        "game/out/object/UpdateItem",
        "game/out/waypoint/ZaapClosed",
        "game/out/waypoint/ZaapList",
        "game/out/waypoint/ZaapUseError",
        "game/out/waypoint/ZaapiClosed",
        "game/out/waypoint/ZaapiList",
        "game/out/waypoint/ZaapiUseError"
    ));

    @Test
    void eachPacketShouldHaveATestClass() throws IOException {
        final List<String> missing;

        try (Stream<Path> files = Files.walk(SOURCES)) {
            missing = files
                .filter(file -> file.toString().endsWith(".java"))
                .map(file -> SOURCES.relativize(file).toString().replace('\\', '/').replaceAll("\\.java$", ""))
                .filter(name -> name.matches("(.+/)?out/.+"))
                .filter(name -> !Files.exists(TESTS.resolve(name + "Test.java")))
                .filter(name -> !NOT_TESTED_YET.contains(name))
                .sorted()
                .collect(Collectors.toList())
            ;
        }

        assertEquals(List.of(), missing, "Packets without test class: write a test which checks the generated packet");
    }

    @Test
    void notTestedYetListShouldBeUpToDate() {
        final List<String> tested = NOT_TESTED_YET.stream()
            .filter(name -> Files.exists(TESTS.resolve(name + "Test.java")) || !Files.exists(SOURCES.resolve(name + ".java")))
            .sorted()
            .collect(Collectors.toList())
        ;

        assertEquals(List.of(), tested, "Remove these packets from NOT_TESTED_YET: they are tested, or do not exist anymore");
    }
}
