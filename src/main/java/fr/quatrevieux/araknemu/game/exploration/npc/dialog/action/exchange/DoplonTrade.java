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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.exchange;

import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.GameConfiguration;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.dialog.NpcDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.spell.SpellForgetInteraction;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.DialogService;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.NpcQuestion;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.item.ItemService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.info.ItemInformation;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.value.qual.MinLen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Exchange of doploons (won against the dopeuls of the class temples) against items, like the characteristic scrolls
 * or the special spell of the class, or against the services of the temple masters
 *
 * Arguments :
 * - "temple:10305" on the "exchange doploons" response of the temple master : keep the doploon of the temple for the dialog
 * - "buy:item:quantity:payment:amount:question" to buy an item with "amount" doploons
 * - "reset:payment:amount:question" to reset the characteristics to 0, once per character (the scrolls are lost)
 * - "forget:payment:amount:question" to open the spell forget window : the doploons are paid when the spell is forgotten
 *
 * The payment is one of :
 * - "each" : "amount" doploons of each temple
 * - "temple" : "amount" doploons of the temple of the dialog
 * - "any" : "amount" doploons of a single temple, any one
 * - "class" : "amount" doploons of the class of the player
 *
 * The item is an item template id, or the items by breed separated by commas (0 if not available for the breed)
 * The question (optional) is displayed if the player has not enough doploons, else the dialog is closed after the exchange
 * Add ":unique" to hide the "buy" response when the player already has the item (ex: the key ring, never lost)
 * The "reset" response is hidden when the characteristics have already been reset against a doploon
 *
 * Example : "buy:796:1:temple:24:7519" for a big strength scroll against 24 doploons of the temple
 */
public final class DoplonTrade implements Action {
    /**
     * Doploons of the 12 class temples
     */
    public static final List<Integer> DOPLOONS = Collections.unmodifiableList(Arrays.asList(
        10302, 10303, 10304, 10305, 10306, 10307, 10308, 10309, 10310, 10311, 10312, 10313
    ));

    /**
     * Doploon of each class, indexed by the breed id - 1
     */
    public static final List<Integer> CLASS_DOPLOONS = Collections.unmodifiableList(Arrays.asList(
        10306, // Feca
        10308, // Osamodas
        10305, // Enutrof
        10312, // Sram
        10313, // Xelor
        10303, // Ecaflip
        10304, // Eniripsa
        10307, // Iop
        10302, // Cra
        10311, // Sadida
        10310, // Sacrieur
        10309  // Pandawa
    ));

    private static final String TEMPLE = "doploon.temple";

    private final ItemService itemService;
    private final DialogService dialogService;
    private final Service service;
    private final int temple;
    private final List<Integer> items;
    private final @Positive int quantity;
    private final Payment payment;
    private final @Positive int amount;
    private final int failureQuestion;
    private final boolean unique;
    private final @NonNegative int pointsPerLevel;

    /**
     * Keep the doploon of the temple for the next responses
     */
    public DoplonTrade(ItemService itemService, DialogService dialogService, int temple) {
        this(itemService, dialogService, Service.ITEM, temple, Collections.emptyList(), 1, Payment.TEMPLE, 1, 0, false, 0);
    }

    /**
     * Buy an item
     *
     * @param items The item, or the items by breed (0 if not available)
     * @param payment The doploons to pay
     * @param failureQuestion The question displayed when the player has not enough doploons, or 0 to close the dialog
     * @param unique The item can be bought only if the player does not have it
     */
    public DoplonTrade(ItemService itemService, DialogService dialogService, List<Integer> items, @Positive int quantity, Payment payment, @Positive int amount, int failureQuestion, boolean unique) {
        this(itemService, dialogService, Service.ITEM, 0, items, quantity, payment, amount, failureQuestion, unique, 0);
    }

    /**
     * Pay a service of the temple master : reset of the characteristics, or spell forget
     *
     * @param service The service to pay
     * @param payment The doploons to pay
     * @param failureQuestion The question displayed when the player has not enough doploons, or 0 to close the dialog
     * @param pointsPerLevel Number of characteristic boost points given per level, for the reset of the characteristics
     */
    public DoplonTrade(ItemService itemService, DialogService dialogService, Service service, Payment payment, @Positive int amount, int failureQuestion, @NonNegative int pointsPerLevel) {
        this(itemService, dialogService, service, 0, Collections.emptyList(), 1, payment, amount, failureQuestion, false, pointsPerLevel);
    }

    private DoplonTrade(ItemService itemService, DialogService dialogService, Service service, int temple, List<Integer> items, @Positive int quantity, Payment payment, @Positive int amount, int failureQuestion, boolean unique, @NonNegative int pointsPerLevel) {
        this.itemService = itemService;
        this.dialogService = dialogService;
        this.service = service;
        this.temple = temple;
        this.items = items;
        this.quantity = quantity;
        this.payment = payment;
        this.amount = amount;
        this.failureQuestion = failureQuestion;
        this.unique = unique;
        this.pointsPerLevel = pointsPerLevel;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        // The item may not be available for the breed of the player
        if (temple != 0) {
            return true;
        }

        switch (service) {
            case RESET:
                return !player.player().properties().characteristics().doploonResetUsed();

            case FORGET:
                return true;

            default:
                final int item = item(player);

                return item != 0 && (!unique || quantity(player, item) == 0);
        }
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final NpcDialog dialog = player.interactions().get(NpcDialog.class);

        if (temple != 0) {
            dialog.setValue(TEMPLE, temple);
            return;
        }

        final int item = service == Service.ITEM ? item(player) : 0;
        final List<Integer> doploons = doploons(player, dialog.value(TEMPLE));

        if ((service == Service.ITEM && item == 0) || doploons.isEmpty()) {
            dialog.stop();
            return;
        }

        if (!canPay(player, doploons)) {
            notEnoughDoploons(dialog);
            return;
        }

        serve(player, dialog, item, doploons);
    }

    /**
     * Pay the doploons, and give the item or the service
     */
    private void serve(ExplorationPlayer player, NpcDialog dialog, int item, List<Integer> doploons) {
        switch (service) {
            case RESET:
                pay(player, doploons);
                player.player().properties().characteristics().resetWithDoploon(
                    Math.max(player.player().properties().experience().level() - 1, 0) * pointsPerLevel
                );
                dialog.stop();
                return;

            case FORGET:
                // The forget window replaces the NPC dialog, and the doploons are paid only if a spell is forgotten
                dialog.stop();
                player.interactions().start(new SpellForgetInteraction(player, () -> {
                    if (!canPay(player, doploons)) {
                        return false;
                    }

                    pay(player, doploons);
                    return true;
                }));
                return;

            default:
                pay(player, doploons);
                player.inventory().add(itemService.create(item), quantity);
                player.send(ItemInformation.obtained(quantity, item));
                dialog.stop();
        }
    }

    /**
     * Display the failure question, or close the dialog
     */
    private void notEnoughDoploons(NpcDialog dialog) {
        final NpcQuestion question = dialogService.byIds(new int[] {failureQuestion}).stream().findFirst().orElse(null);

        if (question != null) {
            dialog.next(question);
        } else {
            dialog.stop();
        }
    }

    /**
     * Get the item to buy for the player
     *
     * @return The item template id, or 0 if not available
     */
    private int item(ExplorationPlayer player) {
        if (items.size() == 1) {
            return items.get(0);
        }

        final int breed = player.player().race().race().ordinal();

        return breed >= 1 && breed <= items.size() ? items.get(breed - 1) : 0;
    }

    /**
     * Get the doploons to pay ("amount" of each one)
     *
     * @return The doploons, empty if the temple is not known
     */
    private List<Integer> doploons(ExplorationPlayer player, @Nullable Integer templeDoploon) {
        switch (payment) {
            case EACH:
                return DOPLOONS;

            case ANY:
                // Prefer the doploons of the temple, else the first ones owned in enough quantity
                final int first = templeDoploon != null && quantity(player, templeDoploon) >= amount
                    ? templeDoploon
                    : DOPLOONS.stream().filter(doploon -> quantity(player, doploon) >= amount).findFirst().orElse(DOPLOONS.get(0))
                ;

                return Collections.singletonList(first);

            case CLASS:
                final int breed = player.player().race().race().ordinal();

                return breed >= 1 && breed <= CLASS_DOPLOONS.size()
                    ? Collections.singletonList(CLASS_DOPLOONS.get(breed - 1))
                    : Collections.emptyList()
                ;

            default:
                return templeDoploon == null ? Collections.emptyList() : Collections.singletonList(templeDoploon);
        }
    }

    private boolean canPay(ExplorationPlayer player, List<Integer> doploons) {
        return doploons.stream().allMatch(doploon -> quantity(player, doploon) >= amount);
    }

    private void pay(ExplorationPlayer player, List<Integer> doploons) {
        for (int doploon : doploons) {
            remove(player, doploon, amount);
            player.send(ItemInformation.lost(amount, doploon));
        }
    }

    private static int quantity(ExplorationPlayer player, int itemId) {
        return player.inventory().stream()
            .filter(entry -> entry.item().template().id() == itemId)
            .mapToInt(InventoryEntry::quantity)
            .sum()
        ;
    }

    private static void remove(ExplorationPlayer player, int itemId, int quantity) {
        int remaining = quantity;

        for (InventoryEntry entry : player.inventory().stream().filter(entry -> entry.item().template().id() == itemId).toArray(InventoryEntry[]::new)) {
            final int toRemove = Math.min(entry.quantity(), remaining);

            if (toRemove <= 0) {
                continue;
            }

            entry.remove(toRemove);
            remaining -= toRemove;

            if (remaining <= 0) {
                return;
            }
        }
    }

    public static final class Factory implements ActionFactory {
        private final ItemService itemService;
        private final DialogService dialogService;
        private final GameConfiguration.PlayerConfiguration configuration;

        public Factory(ItemService itemService, DialogService dialogService, GameConfiguration.PlayerConfiguration configuration) {
            this.itemService = itemService;
            this.dialogService = dialogService;
            this.configuration = configuration;
        }

        @Override
        public String type() {
            return "DOPLON_TRADE";
        }

        @Override
        public Action create(ResponseAction entity) {
            final String[] arguments = entity.arguments().trim().split(":");
            final String type = arguments[0].trim();

            if (arguments.length == 2 && "temple".equals(type)) {
                return new DoplonTrade(itemService, dialogService, Integer.parseInt(arguments[1].trim()));
            }

            if (arguments.length >= 3 && ("reset".equals(type) || "forget".equals(type))) {
                return service(type, arguments);
            }

            if (arguments.length < 5 || !"buy".equals(type)) {
                throw new IllegalArgumentException("Invalid doploon trade arguments " + entity.arguments());
            }

            return buy(arguments);
        }

        /**
         * Create a service of the temple master : "reset:payment:amount:question" or "forget:payment:amount:question"
         */
        private Action service(String type, String @MinLen(3) [] arguments) {
            return new DoplonTrade(
                itemService,
                dialogService,
                "reset".equals(type) ? Service.RESET : Service.FORGET,
                Payment.parse(arguments[1].trim()),
                Math.max(1, Integer.parseInt(arguments[2].trim())),
                arguments.length > 3 ? Integer.parseInt(arguments[3].trim()) : 0,
                configuration.characteristicPointsOnLevelUp()
            );
        }

        /**
         * Create the purchase of an item : "buy:item:quantity:payment:amount:question:unique"
         */
        private Action buy(String @MinLen(5) [] arguments) {
            final List<Integer> items = new ArrayList<>();

            for (String item : arguments[1].split(",")) {
                items.add(Integer.parseInt(item.trim()));
            }

            return new DoplonTrade(
                itemService,
                dialogService,
                items,
                Math.max(1, Integer.parseInt(arguments[2].trim())),
                Payment.parse(arguments[3].trim()),
                Math.max(1, Integer.parseInt(arguments[4].trim())),
                arguments.length > 5 ? Integer.parseInt(arguments[5].trim()) : 0,
                arguments.length > 6 && "unique".equals(arguments[6].trim())
            );
        }
    }

    /**
     * What is bought with the doploons
     */
    public enum Service {
        /**
         * An item
         */
        ITEM,
        /**
         * Reset of the characteristics, once per character
         */
        RESET,
        /**
         * Forget of a spell
         */
        FORGET,
    }

    /**
     * The doploons to pay
     */
    public enum Payment {
        /**
         * Doploons of the temple of the dialog
         */
        TEMPLE,
        /**
         * Doploons of each one of the 12 temples
         */
        EACH,
        /**
         * Doploons of any temple
         */
        ANY,
        /**
         * Doploons of the class of the player
         */
        CLASS,
        ;

        /**
         * Parse the payment argument : "temple", "each", "any" or "class"
         */
        public static Payment parse(String value) {
            switch (value) {
                case "each":
                    return EACH;
                case "any":
                    return ANY;
                case "temple":
                    return TEMPLE;
                case "class":
                    return CLASS;
                default:
                    throw new IllegalArgumentException("Invalid doploon payment " + value);
            }
        }
    }
}
