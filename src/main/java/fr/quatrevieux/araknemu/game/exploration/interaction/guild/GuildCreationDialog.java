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

package fr.quatrevieux.araknemu.game.exploration.interaction.guild;

import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GuildException;
import fr.quatrevieux.araknemu.game.guild.GuildService;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.network.game.out.guild.CloseGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreated;
import fr.quatrevieux.araknemu.network.game.out.guild.GuildCreationError;
import fr.quatrevieux.araknemu.network.game.out.guild.OpenGuildCreation;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Dialog for create a guild
 * The guild can only be created while this dialog is open
 */
public final class GuildCreationDialog implements Interaction {
    /**
     * Item template id of the guildalogemme, consumed to create a guild
     */
    public static final int GUILDALOGEMME = 1575;

    /**
     * Error message "Tu ne possèdes pas l'objet nécessaire."
     */
    public static final int MISSING_ITEM_ERROR = 4;

    private final ExplorationPlayer player;
    private final GuildService service;
    private final boolean consumeGuildalogemme;

    /**
     * Creates the dialog without cost (used by administrators)
     */
    public GuildCreationDialog(ExplorationPlayer player, GuildService service) {
        this(player, service, false);
    }

    /**
     * @param player The guild creator
     * @param service The guild service
     * @param consumeGuildalogemme Does a guildalogemme is required and consumed to create the guild ?
     */
    public GuildCreationDialog(ExplorationPlayer player, GuildService service, boolean consumeGuildalogemme) {
        this.player = player;
        this.service = service;
        this.consumeGuildalogemme = consumeGuildalogemme;
    }

    @Override
    public Interaction start() {
        player.send(new OpenGuildCreation());

        return this;
    }

    @Override
    public void stop() {
        player.send(new CloseGuildCreation());
    }

    /**
     * Create the guild and close the dialog
     * If the creation fails, an error is sent, and the dialog stays open
     *
     * @param name The guild name
     * @param emblem The guild emblem
     *
     * @return The created guild, or null on error
     */
    public @Nullable GameGuild create(String name, GuildEmblem emblem) {
        final InventoryEntry guildalogemme = consumeGuildalogemme ? guildalogemme(player) : null;

        if (consumeGuildalogemme && guildalogemme == null) {
            player.send(new Error(MISSING_ITEM_ERROR));
            player.interactions().remove();
            stop();

            return null;
        }

        final GameGuild guild;

        try {
            guild = service.create(player.player(), name, emblem);
        } catch (GuildException e) {
            player.send(error(e.reason()));
            return null;
        }

        if (guildalogemme != null) {
            guildalogemme.remove(1);
        }

        player.interactions().remove();
        player.send(new GuildCreated());
        stop();

        return guild;
    }

    /**
     * Get the inventory entry of the guildalogemme of the player
     *
     * @return The entry, or null if the player has no guildalogemme
     */
    public static @Nullable InventoryEntry guildalogemme(ExplorationPlayer player) {
        return player.inventory().stream()
            .filter(entry -> entry.templateId() == GUILDALOGEMME)
            .findFirst()
            .orElse(null)
        ;
    }

    private static GuildCreationError error(GuildException.Reason reason) {
        switch (reason) {
            case ALREADY_IN_GUILD:
                return GuildCreationError.alreadyInGuild();

            case EMBLEM_ALREADY_USED:
                return GuildCreationError.emblemAlreadyUsed();

            default:
                // The client has no specific message for invalid name
                return GuildCreationError.nameAlreadyUsed();
        }
    }
}
