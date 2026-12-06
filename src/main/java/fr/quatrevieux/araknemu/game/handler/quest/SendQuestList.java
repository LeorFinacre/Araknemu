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

package fr.quatrevieux.araknemu.game.handler.quest;

import fr.quatrevieux.araknemu.game.handler.AbstractPlayingPacketHandler;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.in.quest.QuestListRequest;
import fr.quatrevieux.araknemu.network.game.out.quest.QuestList;

/**
 * Send the quests of the player
 */
public final class SendQuestList extends AbstractPlayingPacketHandler<QuestListRequest> {
    @Override
    public void handle(GameSession session, GamePlayer player, QuestListRequest packet) {
        session.send(new QuestList(player.quests().all()));
    }

    @Override
    public Class<QuestListRequest> packet() {
        return QuestListRequest.class;
    }
}
