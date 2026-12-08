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

package fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.emote;

import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.world.entity.environment.npc.ResponseAction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.Action;
import fr.quatrevieux.araknemu.game.exploration.npc.dialog.action.ActionFactory;
import fr.quatrevieux.araknemu.game.player.emote.EmoteBook;

/**
 * Teach an emote to the player, if it's not already known
 * Nothing is done (and no error is sent) if the player already knows the emote
 *
 * Arguments: the emote id
 *
 * Used by the NPC at the end of the dungeons (ex: "S'allonger" at the exit of the sandy dungeon)
 */
public final class TeachEmote implements Action {
    private final Emote emote;

    public TeachEmote(Emote emote) {
        this.emote = emote;
    }

    @Override
    public boolean check(ExplorationPlayer player) {
        return true;
    }

    @Override
    public void apply(ExplorationPlayer player) {
        final EmoteBook emotes = player.player().emotes();

        if (!emotes.has(emote)) {
            emotes.learn(emote);
        }
    }

    public Emote emote() {
        return emote;
    }

    public static final class Factory implements ActionFactory {
        @Override
        public String type() {
            return "TEACH_EMOTE";
        }

        @Override
        public Action create(ResponseAction entity) {
            final Emote emote = Emote.byId(Integer.parseInt(entity.arguments().trim()));

            if (emote == null) {
                throw new IllegalArgumentException("Invalid emote " + entity.arguments() + " for the response " + entity.responseId());
            }

            return new TeachEmote(emote);
        }
    }
}
