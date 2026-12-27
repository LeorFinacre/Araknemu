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
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.Village;
import fr.quatrevieux.araknemu.game.conquest.VillageAttackService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.kohsuke.args4j.Argument;

/**
 * Place or remove the conquest prism of the subarea of the player
 */
public final class ManagePrism extends AbstractCommand<ManagePrism.Arguments> {
    private final GamePlayer player;
    private final ConquestService service;
    private final VillageAttackService villageService;

    public ManagePrism(GamePlayer player, ConquestService service, VillageAttackService villageService) {
        this.player = player;
        this.service = service;
        this.villageService = villageService;
    }

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Place or remove the conquest prism of the subarea of the player")
                    .line("The prism is placed on the current cell of the player, and the subarea takes its alignment.")
                    .line("Only the conquerable subareas can have a prism, and only one prism by subarea.")
                    .line("Actions : info, add, remove. The alignment of the added prism is bontarian or brakmarian (default : the player one).")
                    .line("Into a conquest village, add gives the village to the alignment, and remove makes it neutral.")
                    .line("Into a conquest village, attack opens the gate for the alignment (default : the player one), like a defeat of the guards.")
                    .example("prism", "Display the alignment and the prism of the current subarea")
                    .example("prism add bontarian", "Place a Bontarian prism on the current cell")
                    .example("@John prism remove", "Remove the prism of the subarea of John")
                    .example("prism attack brakmarian", "Open the gate of the current conquest village for the brakmarians")
            )
            .requires(Permission.SUPER_ADMIN)
            .arguments(Arguments::new)
        ;
    }

    @Override
    public String name() {
        return "prism";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final ExplorationMap map = player.isExploring() ? player.exploration().map() : null;

        if (map == null) {
            performer.error("{} is not on a map", player.name());
            return;
        }

        final ExplorationSubArea subArea = map.subArea();

        switch (arguments.action.toLowerCase()) {
            case "info" -> info(performer, subArea);
            case "add" -> add(performer, subArea, arguments.alignment);
            case "remove" -> remove(performer, subArea);
            case "attack" -> attack(performer, subArea, arguments.alignment);
            default -> performer.error("Invalid action {} : use info, add, remove or attack", arguments.action);
        }
    }

    private void info(AdminPerformer performer, ExplorationSubArea subArea) {
        final Prism prism = service.prism(subArea);

        performer.info(
            "Subarea {} : alignment {}, default alignment {}, {}",
            subArea.id(),
            subArea.alignment(),
            subArea.defaultAlignment(),
            subArea.conquestable() ? "conquerable" : "not conquerable"
        );

        if (prism != null) {
            performer.info("Prism {} of alignment {} on the map {} cell {}", prism.id(), prism.alignment(), prism.position().map(), prism.position().cell());
        }

        final Village village = service.village(subArea);

        if (village != null) {
            performer.info("Conquest village {} owned by {}, prism on the map {} cell {}", village.id(), village.owner(), village.entity().prismPosition().map(), village.entity().prismPosition().cell());

            if (village.attacked()) {
                performer.info("Attacked by {} : gate {}, prism room {}", String.valueOf(village.attacker()), village.doorOpen() ? "open" : "closed", village.prismRoomOpen() ? "open" : "closed");
            }
        }
    }

    private void add(AdminPerformer performer, ExplorationSubArea subArea, @Nullable String alignmentName) {
        final Alignment alignment = alignmentName == null ? player.properties().alignment().side() : parseAlignment(alignmentName);

        if (!ConquestService.canConquer(alignment)) {
            performer.error("Invalid alignment : use bontarian or brakmarian");
            return;
        }

        final Village village = service.village(subArea);

        if (village != null) {
            service.changeVillageOwner(village, alignment);
            performer.success("The conquest village {} is now {}", village.id(), alignment.name().toLowerCase());
            return;
        }

        if (!subArea.conquestable()) {
            performer.error("The subarea {} cannot be conquered", subArea.id());
            return;
        }

        if (service.prism(subArea) != null) {
            performer.error("The subarea {} has already a prism : remove it first", subArea.id());
            return;
        }

        service.place(subArea, alignment, player.position(), Math.max(1, player.properties().alignment().grade()));
        performer.success("The subarea {} is now {}", subArea.id(), alignment.name().toLowerCase());
    }

    private void attack(AdminPerformer performer, ExplorationSubArea subArea, @Nullable String alignmentName) {
        final Alignment alignment = alignmentName == null ? player.properties().alignment().side() : parseAlignment(alignmentName);
        final Village village = service.village(subArea);

        if (village == null) {
            performer.error("The subarea {} is not part of a conquest village", subArea.id());
            return;
        }

        if (!villageService.openDoor(village, alignment)) {
            performer.error("The conquest village {} cannot be attacked by {} : already attacked, or invalid alignment", village.id(), alignment.name().toLowerCase());
            return;
        }

        performer.success("The gate of the conquest village {} is open for the {} alignment", village.id(), alignment.name().toLowerCase());
    }

    private void remove(AdminPerformer performer, ExplorationSubArea subArea) {
        final Village village = service.village(subArea);

        if (village != null) {
            service.changeVillageOwner(village, Alignment.NEUTRAL);
            performer.success("The conquest village {} is now neutral", village.id());
            return;
        }

        if (!service.remove(subArea)) {
            performer.error("The subarea {} has no prism", subArea.id());
            return;
        }

        performer.success("The prism of the subarea {} is removed", subArea.id());
    }

    private static Alignment parseAlignment(String name) {
        return switch (name.toLowerCase()) {
            case "bontarian" -> Alignment.BONTARIAN;
            case "brakmarian" -> Alignment.BRAKMARIAN;
            default -> Alignment.NONE;
        };
    }

    public static final class Arguments {
        @Argument(
            index = 0,
            metaVar = "ACTION",
            usage = "The action : info (default), add, remove or attack"
        )
        private String action = "info";

        @Argument(
            index = 1,
            metaVar = "ALIGNMENT",
            usage = "The alignment of the added prism : bontarian or brakmarian. Default : the alignment of the player"
        )
        private @Nullable String alignment = null;
    }
}
