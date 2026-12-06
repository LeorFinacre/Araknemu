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

package fr.quatrevieux.araknemu.network.game.in.quest;

import fr.quatrevieux.araknemu.core.network.parser.Packet;
import fr.quatrevieux.araknemu.core.network.parser.ParsePacketException;
import fr.quatrevieux.araknemu.core.network.parser.SinglePacketParser;
import org.checkerframework.common.value.qual.MinLen;

/**
 * Ask the detail of a quest step
 *
 * Format : QS[quest id] for the current step, or QS[quest id]|[+-delta] for a step relative to the displayed one
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Quests.as
 */
public final class QuestStepRequest implements Packet {
    private final int questId;
    private final int delta;

    public QuestStepRequest(int questId, int delta) {
        this.questId = questId;
        this.delta = delta;
    }

    public int questId() {
        return questId;
    }

    /**
     * The step position relative to the displayed step (0 for the current step)
     */
    public int delta() {
        return delta;
    }

    public static final class Parser implements SinglePacketParser<QuestStepRequest> {
        @Override
        public QuestStepRequest parse(String input) throws ParsePacketException {
            final String[] parts = input.split("\\|", 2);

            try {
                return new QuestStepRequest(
                    Integer.parseInt(parts[0]),
                    parts.length > 1 ? Integer.parseInt(parts[1].replace("+", "")) : 0
                );
            } catch (NumberFormatException e) {
                throw new ParsePacketException(code() + input, "Invalid quest step request", e);
            }
        }

        @Override
        public @MinLen(2) String code() {
            return "QS";
        }
    }
}
