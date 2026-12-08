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

package fr.quatrevieux.araknemu.game.admin.player;

import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.monster.group.MonsterGroup;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.network.game.out.game.ReplaceSprite;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.kohsuke.args4j.Argument;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Display or change the bonus (stars) of the monster groups on the map of the player
 */
public final class Stars extends AbstractCommand<Stars.Arguments> {
    private final GamePlayer player;

    public Stars(GamePlayer player) {
        this.player = player;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Display or change the bonus (stars) of the monster groups on the map of the player")
                    .line("One star is displayed for 20%, red stars after 100%")
                    .line("The bonus continues to increase normally after the change")
                    .example("stars", "Display the bonus of the monster groups on the current map")
                    .example("stars 100", "Set 100% of bonus (5 yellow stars) to the monster groups on the current map")
                    .example("@John stars 200", "Set the maximum bonus to the monster groups on the map of John")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "stars";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final ExplorationMap map = player.isExploring() ? player.exploration().map() : null;

        if (map == null) {
            performer.error("The player must be exploring");
            return;
        }

        final List<MonsterGroup> groups = map.creatures().stream()
            .filter(MonsterGroup.class::isInstance)
            .map(MonsterGroup.class::cast)
            .collect(Collectors.toList())
        ;

        if (groups.isEmpty()) {
            performer.error("There is no monster group on the map {}", map.id());
            return;
        }

        final Integer percent = arguments.percent;

        if (percent == null) {
            for (MonsterGroup group : groups) {
                performer.info("Group {} on cell {}: {}%", group.id(), group.cell().id(), group.bonus());
            }

            return;
        }

        final int value = percent;

        if (value < 0) {
            performer.error("The bonus must be a positive number");
            return;
        }

        for (MonsterGroup group : groups) {
            final int bonus = group.setBonus(value);

            map.send(new ReplaceSprite(group.sprite()));
            performer.success("Group {} on cell {}: {}%", group.id(), group.cell().id(), bonus);
        }
    }

    public static final class Arguments {
        @Argument(
            metaVar = "PERCENT",
            usage = "The new bonus, in percent. If not given, the current bonus of the groups is displayed."
        )
        private @Nullable Integer percent = null;
    }
}
