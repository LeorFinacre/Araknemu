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

package fr.quatrevieux.araknemu.game.exploration.interaction.spell;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.player.spell.SpellBookEntry;
import fr.quatrevieux.araknemu.network.game.out.info.Information;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellForgetDialog;
import fr.quatrevieux.araknemu.network.game.out.spell.SpellUpgradeError;

import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;

/**
 * Dialog for forget a spell : the chosen spell is set to level 1, and all its upgrade points are given back
 * Only one spell can be forgotten : the dialog is closed after
 * The forget may have a cost (like doploons), paid only when the spell is forgotten
 */
public final class SpellForgetInteraction implements Interaction {
    private final ExplorationPlayer player;
    private final BooleanSupplier payment;

    public SpellForgetInteraction(ExplorationPlayer player) {
        this(player, () -> true);
    }

    /**
     * @param player The player
     * @param payment Pay the forget, called just before forgetting the spell. Returns false if the player cannot pay : the spell is not forgotten
     */
    public SpellForgetInteraction(ExplorationPlayer player, BooleanSupplier payment) {
        this.player = player;
        this.payment = payment;
    }

    @Override
    public SpellForgetInteraction start() {
        player.send(SpellForgetDialog.open());

        return this;
    }

    @Override
    public void stop() {
        player.send(SpellForgetDialog.close());
    }

    /**
     * Forget the given spell, and close the dialog
     * If the spell cannot be forgotten (not learned, or at level 1), an error is sent and the dialog is closed
     *
     * @param spellId The spell to forget
     */
    public void forget(int spellId) {
        player.interactions().remove();

        final SpellBookEntry entry;

        try {
            entry = player.properties().spells().entry(spellId);
        } catch (NoSuchElementException e) {
            player.send(new SpellUpgradeError());
            return;
        }

        if (!entry.forgettable()) {
            player.send(new SpellUpgradeError());
            return;
        }

        if (!payment.getAsBoolean()) {
            player.send(new SpellUpgradeError());
            return;
        }

        final int level = entry.spell().level();

        player.send(Information.spellForgotten(level, entry.forget()));
    }

    /**
     * Close the dialog without forgetting any spell
     */
    public void cancel() {
        player.interactions().remove();
    }
}
