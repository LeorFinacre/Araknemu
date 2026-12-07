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

package fr.quatrevieux.araknemu.game.job.craft;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeParty;
import fr.quatrevieux.araknemu.game.exploration.exchange.ExchangeType;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeDialog;
import fr.quatrevieux.araknemu.game.exploration.interaction.exchange.ExchangeInteraction;
import fr.quatrevieux.araknemu.game.world.creature.Creature;
import fr.quatrevieux.araknemu.network.game.out.exchange.ExchangeCreated;

/**
 * Party of a secure craft : the crafter or the customer
 */
public final class SecureCraftParty implements ExchangeParty {
    private final SecureCraft craft;
    private final ExplorationPlayer player;
    private final ExplorationPlayer other;
    private final ExchangeType type;

    SecureCraftParty(SecureCraft craft, ExplorationPlayer player, ExplorationPlayer other, ExchangeType type) {
        this.craft = craft;
        this.player = player;
        this.other = other;
        this.type = type;
    }

    @Override
    public ExchangeType type() {
        return type;
    }

    @Override
    public ExplorationPlayer actor() {
        return player;
    }

    @Override
    public Creature target() {
        return other;
    }

    @Override
    public ExchangeCreated created() {
        return craft.created(type);
    }

    @Override
    public ExchangeInteraction dialog() {
        return new ExchangeDialog(this);
    }

    @Override
    public void leave() {
        craft.leave();
    }

    @Override
    public void toggleAccept() {
        craft.toggleReady(player);
    }

    @Override
    public void kamas(long quantity) {
        // Kamas are only used on the payment
    }

    @Override
    public void item(int itemEntryId, int quantity) {
        craft.ingredient(player, itemEntryId, quantity);
    }

    @Override
    public void send(Object packet) {
        player.send(packet);
    }

    /**
     * Add or remove an item of the payment
     *
     * @param payment 1 for the payment, 2 for the payment given only on success
     * @param itemEntryId The inventory entry id
     * @param quantity The quantity to add, or negative to remove
     */
    public void paymentItem(int payment, int itemEntryId, int quantity) {
        craft.paymentItem(player, payment, itemEntryId, quantity);
    }

    /**
     * Set the kamas of the payment
     *
     * @param payment 1 for the payment, 2 for the payment given only on success
     * @param kamas The kamas
     */
    public void paymentKamas(int payment, long kamas) {
        craft.paymentKamas(player, payment, kamas);
    }

    /**
     * Get the secure craft party of the player
     *
     * @throws IllegalArgumentException When the player is not on a secure craft
     */
    public static SecureCraftParty current(ExplorationPlayer player) {
        final ExchangeParty party = player.interactions().get(ExchangeDialog.class).party();

        if (!(party instanceof SecureCraftParty)) {
            throw new IllegalArgumentException("The current exchange is not a secure craft");
        }

        return (SecureCraftParty) party;
    }
}
