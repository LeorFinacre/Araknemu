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

package fr.quatrevieux.araknemu.game.exploration.interaction.dialog;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.Interaction;
import fr.quatrevieux.araknemu.game.exploration.npc.GameNpc;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.NpcQuestion;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.Response;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogCreated;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogCreationError;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogLeaved;
import fr.quatrevieux.araknemu.network.game.out.dialog.DialogQuestion;
import org.checkerframework.checker.nullness.qual.EnsuresNonNull;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.checker.nullness.qual.RequiresNonNull;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.checkerframework.dataflow.qual.Pure;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Interaction for dialog with NPC
 */
public final class NpcDialog implements Interaction {
    private final ExplorationPlayer player;
    private final GameNpc npc;

    /**
     * Values stored by the actions during the dialog, like the choices of a multi-steps exchange
     */
    private final Map<String, Integer> values = new HashMap<>();

    /**
     * Store the current dialog
     */
    private @MonotonicNonNull Current current;

    public NpcDialog(ExplorationPlayer player, GameNpc npc) {
        this.player = player;
        this.npc = npc;
    }

    /**
     * Get the npc which the player is talking with
     */
    public GameNpc npc() {
        return npc;
    }

    @Override
    @SuppressWarnings("methodref.return") // orElseGet(null) is not supported
    public @Nullable Interaction start() {
        return npc.question(player)
            .map(this::success)
            .orElseGet(this::error)
        ;
    }

    @Override
    public void stop() {
        player.interactions().remove();
        player.send(new DialogLeaved());
    }

    /**
     * Store a value for the next responses of the dialog
     */
    public void setValue(String name, int value) {
        values.put(name, value);
    }

    /**
     * Get a value stored by a previous response of the dialog
     *
     * @return The value, or null if not set
     */
    public @Nullable Integer value(String name) {
        return values.get(name);
    }

    /**
     * Start next dialog question
     */
    public void next(NpcQuestion question) {
        final Collection<Response> available = question.responses(player);
        final Collection<Response> displayed = available.stream().filter(response -> !response.automatic()).collect(Collectors.toList());

        this.current = new Current(question, displayed);
        player.send(new DialogQuestion(question, displayed, player));

        // Automatic responses are applied after the question is displayed, so the player can read it
        for (Response response : available) {
            if (response.automatic()) {
                response.apply(player);
            }
        }
    }

    /**
     * Check the current dialog question id
     *
     * @throws IllegalArgumentException When invalid question id is given
     */
    @Pure
    @EnsuresNonNull({"current", "this.forQuestion(#1).current"})
    @SuppressWarnings("contracts.postcondition") // checker is so dumb...
    public @This NpcDialog forQuestion(int id) {
        if (current == null || current.question.id() != id) {
            throw new IllegalArgumentException("Invalid question id");
        }

        return this;
    }

    /**
     * Perform the response action
     *
     * @param id The chosen response
     *
     * @throws NoSuchElementException When response is not available
     */
    @RequiresNonNull("current")
    public void answer(int id) {
        for (Response response : current.responses) {
            if (response.id() == id) {
                response.apply(player);
                return;
            }
        }

        throw new NoSuchElementException("Invalid response id");
    }

    /**
     * The dialog is successfully started
     */
    private Interaction success(NpcQuestion question) {
        player.send(new DialogCreated(npc));
        next(question);

        return this;
    }

    /**
     * Cannot start the dialog
     */
    private @Nullable Interaction error() {
        player.send(new DialogCreationError());

        return null;
    }

    /**
     * Store the current dialog choices (question + responses)
     */
    private static final class Current {
        private final NpcQuestion question;
        private final Collection<Response> responses;

        public Current(NpcQuestion question, Collection<Response> responses) {
            this.question = question;
            this.responses = responses;
        }
    }
}
