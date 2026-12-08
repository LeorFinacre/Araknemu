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

package fr.quatrevieux.araknemu.game.player.spouse;

import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.arakne.utils.value.constant.Gender;
import fr.quatrevieux.araknemu.data.living.entity.player.Player;
import fr.quatrevieux.araknemu.data.living.repository.player.PlayerRepository;
import fr.quatrevieux.araknemu.game.chat.ChannelType;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerService;
import fr.quatrevieux.araknemu.game.player.inventory.PlayerInventory;
import fr.quatrevieux.araknemu.game.player.inventory.slot.HelmetSlot;
import fr.quatrevieux.araknemu.game.player.inventory.slot.InventorySlots;
import fr.quatrevieux.araknemu.game.player.inventory.slot.RingSlot;
import fr.quatrevieux.araknemu.network.game.out.chat.MessageSent;
import fr.quatrevieux.araknemu.network.game.out.chat.NpcMessage;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.value.qual.IntRange;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handle the marriages, celebrated by the priest of the Amakna chapel
 *
 * The groom and the bride must stand on their place in front of the priest,
 * wearing the wedding hat of their gender and a wedding ring.
 * The priest asks each of them, and they are married when both accept.
 */
public final class MarriageService {
    /**
     * The map of the Amakna chapel
     */
    public static final int CHAPEL_MAP = 2019;

    /**
     * The cell of the groom, in front of the priest
     */
    public static final int GROOM_CELL = 282;

    /**
     * The cell of the bride, in front of the priest
     */
    public static final int BRIDE_CELL = 297;

    /**
     * Item template id of the groom hat
     */
    public static final int GROOM_HAT = 6660;

    /**
     * Item template id of the bride hat
     */
    public static final int BRIDE_HAT = 6662;

    /**
     * Item template id of the wedding ring
     */
    public static final int WEDDING_RING = 1501;

    /**
     * Kamas required to divorce
     */
    public static final long DIVORCE_COST = 50000;

    /**
     * Information message "Your marriage with %1 has been cancelled"
     */
    public static final int MARRIAGE_CANCELLED_MESSAGE = 47;

    /**
     * Name of the priest displayed on the chat
     */
    public static final String PRIEST_NAME = "Prêtre";

    /**
     * Texts of the priest, from the 1.29 lang (A_ASK_MARRIAGE_B, A_MARRIED_B and A_NOT_MARRIED_B)
     */
    public static final String ASK_TEXT = "%s acceptez-vous d'épouser %s ?";
    public static final String MARRIED_TEXT = "Je déclare %s et %s unis par les liens sacrés du mariage.";
    public static final String NOT_MARRIED_TEXT = "Je ne déclare pas %s et %s unis par les liens sacrés du mariage, tant pis !";

    /**
     * Answers of the players, displayed on the chat
     */
    public static final String YES = "Oui";
    public static final String NO = "Non";

    private final PlayerService playerService;
    private final PlayerRepository repository;
    private final int chapelMap;
    private final int groomCell;
    private final int brideCell;
    private final Map<Integer, Ceremony> ceremonies = new ConcurrentHashMap<>();

    public MarriageService(PlayerService playerService, PlayerRepository repository) {
        this(playerService, repository, CHAPEL_MAP, GROOM_CELL, BRIDE_CELL);
    }

    /**
     * @param chapelMap The map where the marriages are celebrated
     * @param groomCell The cell of the groom
     * @param brideCell The cell of the bride
     */
    public MarriageService(PlayerService playerService, PlayerRepository repository, int chapelMap, int groomCell, int brideCell) {
        this.playerService = playerService;
        this.repository = repository;
        this.chapelMap = chapelMap;
        this.groomCell = groomCell;
        this.brideCell = brideCell;
    }

    /**
     * Check if the player is ready to be married: not married, on its place in the chapel, and wearing the wedding hat and ring
     */
    public boolean ready(ExplorationPlayer player) {
        final ExplorationMap map = player.map();
        final boolean groom = player.player().spriteInfo().gender() == Gender.MALE;

        if (map == null || map.id() != chapelMap || player.player().properties().spouse().married()) {
            return false;
        }

        if (player.position().cell() != (groom ? groomCell : brideCell)) {
            return false;
        }

        final PlayerInventory inventory = player.inventory();

        return wears(inventory, HelmetSlot.SLOT_ID, groom ? GROOM_HAT : BRIDE_HAT)
            && (wears(inventory, RingSlot.RING1, WEDDING_RING) || wears(inventory, RingSlot.RING2, WEDDING_RING))
        ;
    }

    /**
     * Start the wedding ceremony
     * The partner is the player of the other gender ready to be married on the chapel
     *
     * @param player The player who asks the priest
     * @param priest The priest sprite id
     *
     * @return false if the ceremony cannot start
     */
    public boolean start(ExplorationPlayer player, int priest) {
        final ExplorationMap map = player.map();

        if (map == null || !ready(player)) {
            return false;
        }

        final ExplorationPlayer partner = map.creatures().stream()
            .filter(ExplorationPlayer.class::isInstance)
            .map(ExplorationPlayer.class::cast)
            .filter(other -> other != player && other.player().spriteInfo().gender() != player.player().spriteInfo().gender() && ready(other))
            .findFirst()
            .orElse(null)
        ;

        if (partner == null) {
            return false;
        }

        final Ceremony ceremony = new Ceremony(map, player, partner, priest);

        cancel(player);
        cancel(partner);

        ceremonies.put(player.id(), ceremony);
        ceremonies.put(partner.id(), ceremony);
        ceremony.ask(player);

        return true;
    }

    /**
     * The player accepts the marriage
     */
    public void accept(ExplorationPlayer player) {
        final Ceremony ceremony = ceremonies.get(player.id());

        if (ceremony == null || ceremony.asked != player) {
            return;
        }

        ceremony.map.send(new MessageSent(player.player(), ChannelType.MESSAGES, YES, ""));

        if (ceremony.asked == ceremony.first) {
            ceremony.ask(ceremony.second);
            return;
        }

        end(ceremony);

        if (!ready(ceremony.first) || !ready(ceremony.second)) {
            ceremony.send(ActionType.MARRIAGE_REFUSE);
            return;
        }

        ceremony.first.player().properties().spouse().marry(ceremony.second.id());
        ceremony.second.player().properties().spouse().marry(ceremony.first.id());
        playerService.save(ceremony.first.player());
        playerService.save(ceremony.second.player());

        ceremony.send(ActionType.MARRIAGE_ACCEPT);
    }

    /**
     * The player refuses the marriage
     */
    public void refuse(ExplorationPlayer player) {
        final Ceremony ceremony = ceremonies.get(player.id());

        if (ceremony == null || ceremony.asked != player) {
            return;
        }

        end(ceremony);
        ceremony.map.send(new MessageSent(player.player(), ChannelType.MESSAGES, NO, ""));
        ceremony.send(ActionType.MARRIAGE_REFUSE);
    }

    /**
     * Get the spouse of the player, if it is online
     */
    public Optional<GamePlayer> onlineSpouse(GamePlayer player) {
        final int spouseId = player.properties().spouse().id();

        if (spouseId <= 0) {
            return Optional.empty();
        }

        return playerService.filter(other -> other.id() == spouseId).findFirst();
    }

    /**
     * Get the spouse character, online or not
     */
    public Optional<Player> spouse(GamePlayer player) {
        final int spouseId = player.properties().spouse().id();

        if (spouseId <= 0) {
            return Optional.empty();
        }

        try {
            return Optional.of(repository.get(new Player(spouseId)));
        } catch (EntityNotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * Break the marriage of the player
     * The spouse is also divorced, online or not
     */
    public void divorce(GamePlayer player) {
        final int spouseId = player.properties().spouse().id();

        if (spouseId <= 0) {
            return;
        }

        final GamePlayer onlineSpouse = onlineSpouse(player).orElse(null);
        String spouseName = "";

        if (onlineSpouse != null) {
            spouseName = onlineSpouse.name();
            onlineSpouse.properties().spouse().divorce();
            playerService.save(onlineSpouse);
            onlineSpouse.send(new Information(MARRIAGE_CANCELLED_MESSAGE, player.name()));
        } else {
            final Player spouse = spouse(player).orElse(null);

            if (spouse != null) {
                spouseName = spouse.name();
                spouse.setSpouseId(0);
                repository.save(spouse);
            }
        }

        player.properties().spouse().divorce();
        playerService.save(player);
        player.send(new Information(MARRIAGE_CANCELLED_MESSAGE, spouseName));
    }

    private void cancel(ExplorationPlayer player) {
        final Ceremony ceremony = ceremonies.get(player.id());

        if (ceremony != null) {
            end(ceremony);
        }
    }

    private void end(Ceremony ceremony) {
        ceremonies.remove(ceremony.first.id(), ceremony);
        ceremonies.remove(ceremony.second.id(), ceremony);
    }

    private static boolean wears(PlayerInventory inventory, @IntRange(from = 0, to = InventorySlots.SLOT_MAX) int slot, int itemTemplateId) {
        return inventory.bySlot(slot).map(entry -> entry.templateId() == itemTemplateId).orElse(false);
    }

    private static final class Ceremony {
        private final ExplorationMap map;
        private final ExplorationPlayer first;
        private final ExplorationPlayer second;
        private final int priest;
        private @Nullable ExplorationPlayer asked;

        private Ceremony(ExplorationMap map, ExplorationPlayer first, ExplorationPlayer second, int priest) {
            this.map = map;
            this.first = first;
            this.second = second;
            this.priest = priest;
        }

        /**
         * Ask the player if it accepts to marry the other one
         */
        private void ask(ExplorationPlayer player) {
            final ExplorationPlayer other = player == first ? second : first;

            asked = player;
            map.send(new GameActionResponse("", ActionType.MARRIAGE_ASK, player.id(), player.id() + "," + other.id() + "," + priest));
            map.send(new NpcMessage(priest, PRIEST_NAME, String.format(ASK_TEXT, player.player().name(), other.player().name())));
        }

        /**
         * Send the ceremony result
         */
        private void send(ActionType result) {
            final String text = result == ActionType.MARRIAGE_ACCEPT ? MARRIED_TEXT : NOT_MARRIED_TEXT;

            map.send(new GameActionResponse("", result, first.id(), first.id() + "," + second.id() + "," + priest));
            map.send(new NpcMessage(priest, PRIEST_NAME, String.format(text, first.player().name(), second.player().name())));
        }
    }
}
