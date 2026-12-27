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

package fr.quatrevieux.araknemu.game.conquest;

import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.interactive.InteractiveObject;
import fr.quatrevieux.araknemu.game.exploration.interactive.skill.Skill;
import fr.quatrevieux.araknemu.network.game.out.info.Error;

/**
 * Skill of an advantage of a conquest village, like the pyrotechnic workbench of the Village des Brigandins
 *
 * When the interactive object is on a subarea of a village owned by a conquering alignment,
 * only the players of this alignment can use it. Elsewhere, or in a neutral village, the skill is usable by everyone.
 */
public final class VillageSkill implements Skill {
    private final Skill skill;
    private final ConquestService conquestService;

    public VillageSkill(Skill skill, ConquestService conquestService) {
        this.skill = skill;
        this.conquestService = conquestService;
    }

    @Override
    public int id() {
        return skill.id();
    }

    @Override
    public boolean start(ExplorationPlayer player, InteractiveObject object) {
        final Village village = conquestService.village(object.map().subArea());

        if (village != null && !village.canUseAdvantages(player.player().properties().alignment().side())) {
            player.send(Error.cantDoOnCurrentState());
            return false;
        }

        return skill.start(player, object);
    }

    @Override
    public void end(ExplorationPlayer player, InteractiveObject object) {
        skill.end(player, object);
    }

    @Override
    public void cancel(ExplorationPlayer player, InteractiveObject object) {
        skill.cancel(player, object);
    }

    @Override
    public boolean instant() {
        return skill.instant();
    }

    @Override
    public int duration(ExplorationPlayer player, InteractiveObject object) {
        return skill.duration(player, object);
    }

    @Override
    public int animation(ExplorationPlayer player, InteractiveObject object) {
        return skill.animation(player, object);
    }

    @Override
    public int range(ExplorationPlayer player, InteractiveObject object) {
        return skill.range(player, object);
    }
}
