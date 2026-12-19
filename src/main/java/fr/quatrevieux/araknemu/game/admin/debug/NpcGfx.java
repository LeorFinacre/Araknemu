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
 * Copyright (c) 2017-2026 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.admin.debug;

import fr.arakne.utils.maps.constant.Direction;
import fr.quatrevieux.araknemu.common.account.Permission;
import fr.quatrevieux.araknemu.game.admin.AbstractCommand;
import fr.quatrevieux.araknemu.game.admin.AdminPerformer;
import fr.quatrevieux.araknemu.game.admin.AdminUser;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import fr.quatrevieux.araknemu.network.game.out.game.AddSprites;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.kohsuke.args4j.Argument;
import org.kohsuke.args4j.Option;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Display temporary npcs with a given gfx, only to the admin user
 * Used to find the appearance of a npc : nothing is saved, and the npcs disappear when the map is changed or reloaded
 */
public final class NpcGfx extends AbstractCommand<NpcGfx.Arguments> {
    /**
     * Base of the sprite ids, to not conflict with the real npcs (negative ids) and players (positive ids)
     */
    public static final int SPRITE_ID_BASE = -1_000_000;

    @Override
    protected void build(Builder builder) {
        builder
            .help(
                formatter -> formatter
                    .description("Display temporary npcs with the given gfx, only to the current user")
                    .synopsis("npcgfx [options] GFX_ID... | npcgfx hide GFX_ID...")
                    .line("The npcs are displayed on the cells following the start cell (one npc by cell).")
                    .line("Nothing is saved : the npcs disappear when the map is changed, or with the hide action.")
                    .line("Clicking on them does nothing (they are unknown by the server).")
                    .example("npcgfx 9040", "Display the gfx 9040 on the current cell")
                    .example("npcgfx --template 84 9040 9072 9074", "Display 3 gfx named 'Vil Smisse', from the current cell")
                    .example("npcgfx --cell 250 --colors ff0000,-1,-1 30", "Display the gfx 30 with a red first color on the cell 250")
                    .example("npcgfx hide 9040 9072 9074", "Remove the displayed npcs")
            )
            .requires(Permission.DEBUG)
        ;
    }

    @Override
    public String name() {
        return "npcgfx";
    }

    @Override
    public void execute(AdminPerformer performer, Arguments arguments) {
        final AdminUser user = AdminUser.class.cast(performer);
        final ExplorationMap map = user.player().exploration().map();

        if (map == null) {
            performer.error("The player is not on map");
            return;
        }

        if (arguments.hide()) {
            for (int gfxId : arguments.gfxIds()) {
                user.send("GM|-" + spriteId(gfxId));
            }

            return;
        }

        final Integer givenCell = arguments.cell();
        final int startCell = givenCell != null ? givenCell : user.player().position().cell();
        final List<Sprite> sprites = new ArrayList<>();
        int cell = startCell;

        for (int gfxId : arguments.gfxIds()) {
            if (cell >= map.size()) {
                performer.error("No more cells on the map : the gfx {} and the following ones are not displayed", gfxId);
                break;
            }

            sprites.add(new TemporaryNpcSprite(gfxId, cell, arguments));
            ++cell;
        }

        if (sprites.isEmpty()) {
            performer.error("No gfx given");
            return;
        }

        user.send(new AddSprites(sprites));
        performer.success(
            "Displayed from the cell {} : {}",
            startCell,
            sprites.stream().map(sprite -> sprite.gfxId() + " (cell " + sprite.cell() + ")").collect(Collectors.joining(", "))
        );
    }

    @Override
    public Arguments createArguments() {
        return new Arguments();
    }

    /**
     * The sprite id of the temporary npc of the given gfx
     */
    public static int spriteId(int gfxId) {
        return SPRITE_ID_BASE - gfxId;
    }

    private static final class TemporaryNpcSprite implements Sprite {
        private final int gfxId;
        private final int cell;
        private final Arguments arguments;

        private TemporaryNpcSprite(int gfxId, int cell, Arguments arguments) {
            this.gfxId = gfxId;
            this.cell = cell;
            this.arguments = arguments;
        }

        @Override
        public int id() {
            return spriteId(gfxId);
        }

        @Override
        public int cell() {
            return cell;
        }

        @Override
        public int gfxId() {
            return gfxId;
        }

        @Override
        public Direction orientation() {
            return Direction.SOUTH_EAST;
        }

        @Override
        public Type type() {
            return Type.NPC;
        }

        @Override
        public String name() {
            return Integer.toString(arguments.template());
        }

        @Override
        public String toString() {
            return
                cell + ";" +
                orientation().ordinal() + ";" +
                "0;" + // Bonus
                id() + ";" +
                name() + ";" +
                type().id() + ";" +
                gfxId + "^" + arguments.scale() + "x" + arguments.scale() + ";" +
                arguments.sex() + ";" +
                arguments.colors().replace(',', ';') + ";" +
                arguments.accessories() + ";" +
                ";" + // Extra clip
                "0" // Custom artwork
            ;
        }
    }

    @SuppressWarnings("initialization.field.uninitialized")
    public static final class Arguments {
        @Option(name = "--cell", usage = "The cell of the first npc. By default, the cell of the current player")
        private @Nullable @NonNegative Integer cell = null;

        @Option(name = "--template", usage = "The npc template id, used by the client for the name of the npc. Default: 1")
        private int template = 1;

        @Option(name = "--scale", usage = "The scale in percent. Default: 100")
        private int scale = 100;

        @Option(name = "--sex", usage = "The sex : 0 for male, 1 for female. Default: 0")
        private int sex = 0;

        @Option(name = "--colors", usage = "The 3 colors, in hexadecimal separated by comma, -1 for the default color. Default: -1,-1,-1")
        private String colors = "-1,-1,-1";

        @Option(name = "--accessories", usage = "The accessories, as in NPC_TEMPLATE.ACCESSORIES. Default: 0,0,0,0,0")
        private String accessories = "0,0,0,0,0";

        @Argument(required = true, multiValued = true, metaVar = "GFX_ID", usage = "The gfx ids to display, or \"hide\" followed by the gfx ids to remove")
        private List<String> gfx = new ArrayList<>();

        public @Nullable @NonNegative Integer cell() {
            return cell;
        }

        public void setCell(@Nullable @NonNegative Integer cell) {
            this.cell = cell;
        }

        public int template() {
            return template;
        }

        public void setTemplate(int template) {
            this.template = template;
        }

        public int scale() {
            return scale;
        }

        public void setScale(int scale) {
            this.scale = scale;
        }

        public int sex() {
            return sex;
        }

        public void setSex(int sex) {
            this.sex = sex;
        }

        public String colors() {
            return colors;
        }

        public void setColors(String colors) {
            this.colors = colors;
        }

        public String accessories() {
            return accessories;
        }

        public void setAccessories(String accessories) {
            this.accessories = accessories;
        }

        public void setGfx(List<String> gfx) {
            this.gfx = gfx;
        }

        public boolean hide() {
            return !gfx.isEmpty() && "hide".equalsIgnoreCase(gfx.get(0));
        }

        /**
         * The gfx ids, without the "hide" action
         */
        public List<Integer> gfxIds() {
            return gfx.stream()
                .filter(value -> !"hide".equalsIgnoreCase(value))
                .map(Integer::parseInt)
                .collect(Collectors.toList())
            ;
        }
    }
}
