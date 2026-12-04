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

package fr.quatrevieux.araknemu.game.exploration.interaction.action.object;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ExplorationActionRegistry;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObjectService;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;

/**
 * Register actions on interactive objects
 */
public final class InteractiveObjectActionsFactories implements ExplorationActionRegistry.SelfRegisterable {
    private final InteractiveObjectService service;

    public InteractiveObjectActionsFactories(InteractiveObjectService service) {
        this.service = service;
    }

    @Override
    public void register(ExplorationActionRegistry factory) {
        factory.register(ActionType.USE_INTERACTIVE_OBJECT, this::use);
    }

    /**
     * Arguments: cell id and skill id
     */
    private UseInteractiveObject use(ExplorationPlayer player, ActionType action, String[] arguments) {
        if (arguments.length < 2) {
            throw new IllegalArgumentException("Missing cell or skill id");
        }

        final ExplorationMap map = player.map();

        if (map == null) {
            throw new IllegalStateException("The player is not on a map");
        }

        final int cellId = Integer.parseInt(arguments[0]);
        final int skillId = Integer.parseInt(arguments[1]);

        final InteractiveObject object = service.get(map, cellId);

        if (object == null) {
            throw new IllegalArgumentException("No interactive object found on cell " + cellId);
        }

        if (!object.hasSkill(skillId)) {
            throw new IllegalArgumentException("The skill " + skillId + " cannot be used on the object " + object.template().id());
        }

        final Skill skill = service.skill(skillId);

        if (skill == null) {
            throw new IllegalArgumentException("The skill " + skillId + " is not supported");
        }

        return new UseInteractiveObject(player, object, skill);
    }
}
