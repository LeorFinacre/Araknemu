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
import fr.quatrevieux.araknemu.game.admin.exception.AdminException;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.mount.MountExperience;
import fr.quatrevieux.araknemu.game.mount.MountService;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

import java.util.NoSuchElementException;

/**
 * Give a mount certificate to a player
 */
public final class GiveMount extends AbstractCommand<GiveMount.Arguments> {
    private final GamePlayer player;
    private final MountService service;

    public GiveMount(GamePlayer player, MountService service) {
        this.player = player;
        this.service = service;
    }

    @Override
    protected void build(AbstractCommand<Arguments>.Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Give a mount certificate to a player. The certificate must be put in the shed of a mount park to equip the mount")
                    .example("@John givemount 20", "John will receive a level 1 almond dragoturkey")
                    .example("@John givemount 18 --level 100", "John will receive a level 100 golden dragoturkey")
                    .example("@John givemount 1 --wild", "John will receive a wild almond dragoturkey, which cannot be ridden")
            )
            .requires(Permission.MANAGE_PLAYER)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "givemount";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) throws AdminException {
        if (arguments.level < 1 || arguments.level > MountExperience.MAX_LEVEL) {
            performer.error("The level must be between 1 and {}", MountExperience.MAX_LEVEL);
            return;
        }

        final GameMount mount;

        try {
            mount = service.create(player, arguments.model, arguments.wild);
        } catch (NoSuchElementException e) {
            performer.error("The mount model {} is not found", arguments.model);
            return;
        }

        if (arguments.level > 1) {
            service.addExperience(mount, MountExperience.min(arguments.level));
        }

        player.inventory().add(service.certificate(mount, player));
        performer.success("The mount {} (model {}, level {}) has been given to {}", mount.id(), arguments.model, mount.level(), player.name());
    }

    public static final class Arguments {
        @Argument(required = true, metaVar = "MODEL", usage = "The mount model id (i.e. its color).")
        private int model;

        @Option(name = "--level", usage = "The mount level, from 1 to 100. Default to 1.")
        private int level = 1;

        @Option(name = "--wild", usage = "Create a wild mount, which cannot be ridden.")
        private boolean wild = false;
    }
}
