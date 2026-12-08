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

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionQueue;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.ActionType;
import fr.quatrevieux.araknemu.game.exploration.interaction.action.BlockingAction;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.game.exploration.map.cell.Adjacency;
import fr.quatrevieux.araknemu.game.exploration.sprite.PlayerSprite;
import fr.quatrevieux.araknemu.network.game.out.game.action.GameActionResponse;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Use a skill on an interactive object
 *
 * The client moves the player next to the object before sending this action,
 * so the action is started once the move is finished.
 * The action ends when the client acknowledges it, after the skill duration
 */
public final class UseInteractiveObject implements BlockingAction {
    /**
     * Delay before the start of the action, when the aura of the player is loading. See {@link UseInteractiveObject#start(ActionQueue)}
     */
    public static final int AURA_LOADING_DELAY = 200;

    private final ExplorationPlayer player;
    private final InteractiveObject object;
    private final Skill skill;

    private int id;
    private volatile boolean cancelled = false;

    public UseInteractiveObject(ExplorationPlayer player, InteractiveObject object, Skill skill) {
        this.player = player;
        this.object = object;
        this.skill = skill;
    }

    @Override
    public void start(ActionQueue queue) {
        if (player.map() != object.map() || !inRange()) {
            player.send(GameActionResponse.NOOP);
            return;
        }

        if (!skill.start(player, object)) {
            player.send(GameActionResponse.NOOP);
            return;
        }

        // The effect of an instant skill is already performed : no action to wait for
        if (skill.instant()) {
            return;
        }

        queue.setPending(this);

        // The client displays the aura of the player when it stops facing south (i.e. at the end of the move),
        // and loads it asynchronously : if the action starts before the end of the loading, the action animation
        // does not remove the aura. So wait for the aura to be loaded before starting the action.
        if (player.orientation() == Direction.SOUTH && PlayerSprite.aura(player.player().properties().experience().level()) > 0) {
            object.schedule(this::sendStart, AURA_LOADING_DELAY);
        } else {
            sendStart();
        }
    }

    @Override
    public void end() {
        skill.end(player, object);
    }

    @Override
    public void cancel(@Nullable String argument) {
        cancelled = true;
        skill.cancel(player, object);
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public ExplorationPlayer performer() {
        return player;
    }

    @Override
    public ActionType type() {
        return ActionType.INTERACTIVE_OBJECT_ACTION;
    }

    @Override
    public Object[] arguments() {
        final int animation = skill.animation(player, object);
        final String argument = object.cell().id() + "," + skill.duration(player, object);

        // Without animation, the client plays the animation of the equipped tool
        return new Object[] {animation == Skill.TOOL_ANIMATION ? argument : argument + "," + animation};
    }

    public InteractiveObject object() {
        return object;
    }

    public Skill skill() {
        return skill;
    }

    /**
     * Check if the player can reach the object : on an adjacent cell, or in the range of the skill (like a fishing rod)
     */
    private void sendStart() {
        if (!cancelled) {
            object.map().send(new GameActionResponse(this));
        }
    }

    private boolean inRange() {
        if (Adjacency.adjacent(player.cell(), object.cell())) {
            return true;
        }

        final int range = skill.range(player, object);

        return range > 1 && player.cell().coordinate().distance(object.cell()) <= range;
    }
}
