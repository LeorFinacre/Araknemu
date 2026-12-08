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

package fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.map.cell.trigger.action.ClickableCellAction;
import fr.quatrevieux.araknemu.game.player.emote.EmoteBook;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Learn an emote when the player touches the object of the cell (i.e. pedestal of the emotes rooms)
 * The action is performed only when the pedestal is clicked : the player stops next to it (see ClickableCellAction)
 *
 * Arguments: the emote id
 */
public final class LearnEmote implements ClickableCellAction {
    public static final int ACTION_ID = 1;

    private final @NonNegative int cell;
    private final Emote emote;

    public LearnEmote(@NonNegative int cell, Emote emote) {
        this.cell = cell;
        this.emote = emote;
    }

    @Override
    public void perform(ExplorationPlayer player) {
        final EmoteBook emotes = player.player().emotes();

        if (emotes.has(emote)) {
            player.send(Error.emoteAlreadyKnown());
            return;
        }

        emotes.learn(emote);
    }

    @Override
    public @NonNegative int cell() {
        return cell;
    }

    public Emote emote() {
        return emote;
    }
}
