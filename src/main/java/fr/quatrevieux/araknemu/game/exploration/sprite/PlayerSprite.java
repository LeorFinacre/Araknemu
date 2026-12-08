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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.exploration.sprite;

import fr.arakne.utils.maps.constant.Direction;
import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.Emote;
import fr.quatrevieux.araknemu.data.value.GuildEmblem;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.guild.GameGuild;
import fr.quatrevieux.araknemu.game.guild.GameGuildMember;
import fr.quatrevieux.araknemu.game.mount.GameMount;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteSize;
import fr.quatrevieux.araknemu.game.world.creature.Sprite;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Sprite for exploration player
 *
 * The sprite type ID MUST be the class id
 *
 * https://github.com/Emudofus/Dofus/blob/1.29/dofus/aks/Game.as#L764
 */
public final class PlayerSprite implements Sprite {
    /**
     * Gfx of the "Disciple Mercenaire" npc, taken by the mercenaries when their PvP mode is enabled
     */
    public static final int MERCENARY_GFX_ID = 8007;

    private final ExplorationPlayer exploration;

    /**
     * Cached constant part of the sprite
     * The integrity of this field is ensured by the constantPartHash field
     */
    private @Nullable String constantPart = null;

    /**
     * Store a hash code of the last computed constant part
     */
    private int constPartHash = 0;

    public PlayerSprite(ExplorationPlayer exploration) {
        this.exploration = exploration;
    }

    @Override
    public int id() {
        return exploration.player().spriteInfo().id();
    }

    @Override
    public int cell() {
        return exploration.position().cell();
    }

    @Override
    public Direction orientation() {
        return exploration.orientation();
    }

    @Override
    public Type type() {
        return Type.PLAYER;
    }

    @Override
    public int gfxId() {
        return exploration.player().spriteInfo().gfxId();
    }

    @Override
    public String name() {
        return exploration.player().name();
    }

    /**
     * cell;direction;bonus;id;name;type,title;gfxID^"scaleX"x"scaleY";sex;alignment;color1;color2;color3;accessories;aura;emote;emoteTimer;guildName;guildEmblem;restrictions;mount,mountColor1,mountColor2,mountColor3
     */
    @Override
    public String toString() {
        return
            cell() + ";" +
            orientation().ordinal() + ";" +
            constantPart()
        ;
    }

    /**
     * Get the aura of a player: 1 from the level 100, 2 at the level 200, or 0 for no aura
     *
     * @param level The player level
     */
    public static int aura(int level) {
        if (level >= 200) {
            return 2;
        }

        return level >= 100 ? 1 : 0;
    }

    /**
     * Format the appearance of the player : "gfxId^size;gender;alignment;colors;accessories"
     * A disguised mercenary (see {@link PlayerAlignment#disguised()}) has the appearance of the "Disciple Mercenaire" npc
     *
     * @param disguised Does the player have the mercenary appearance ?
     * @param info The player appearance
     * @param alignment The alignment part, see {@link PlayerSprite#alignmentPart(PlayerAlignment, int, int)}
     */
    private static String appearancePart(boolean disguised, SpriteInfo info, String alignment) {
        if (disguised) {
            return MERCENARY_GFX_ID + "^100;" + info.gender().ordinal() + ";" + alignment + ";-1;-1;-1;,,,,";
        }

        return info.gfxId() + "^" + info.size() + ";" +
            info.gender().ordinal() + ";" +
            alignment + ";" +
            info.colors().toHexString(";") + ";" +
            info.accessories()
        ;
    }

    /**
     * Format the alignment part of the sprite : side, alignment level, grade (only with the wings), level + sprite id, and dishonor flag
     *
     * @param alignment The player alignment
     * @param level The player level
     * @param id The sprite id
     */
    public static String alignmentPart(PlayerAlignment alignment, int level, int id) {
        final boolean wings = alignment.pvpEnabled();

        return alignment.side().id() + ",0," +
            (wings ? alignment.grade() : 0) + "," +
            (level + id) +
            (wings && alignment.dishonor() > 0 ? ",1" : "")
        ;
    }

    /**
     * Format the guild name and emblem
     * The emblem values are encoded in base 36 and separated by comma
     */
    private static String guildPart(GameGuild guild) {
        final GuildEmblem emblem = guild.emblem();

        return guild.name() + ";" +
            Integer.toString(emblem.backgroundId(), 36) + "," +
            Integer.toString(emblem.backgroundColor(), 36) + "," +
            Integer.toString(emblem.symbolId(), 36) + "," +
            Integer.toString(emblem.symbolColor(), 36)
        ;
    }

    /**
     * Get the part of the sprite which change rarely
     * This value is cached to avoid recomputation and allocation
     */
    private String constantPart() {
        final int id = id();
        final String name = name();
        final Race race = exploration.player().spriteInfo().race();
        final int gfxId = gfxId();
        final SpriteSize size = exploration.player().spriteInfo().size();
        final Gender gender = exploration.player().spriteInfo().gender();
        final Colors colors = exploration.player().spriteInfo().colors();
        final String accessories = exploration.player().spriteInfo().accessories().toString();
        final int restrictions = exploration.restrictions().toInt();
        final GameGuildMember guildMember = exploration.player().guildMember();
        final String guild = guildMember != null ? guildPart(guildMember.guild()) : ";";
        final Emote emote = exploration.emote();
        final String emotePart = emote != null ? Integer.toString(emote.id()) : "";
        final int aura = aura(exploration.player().properties().experience().level());
        final GameMount mount = exploration.player().mount();
        final String mountPart = mount != null && mount.riding() ? Integer.toString(mount.entity().modelId()) : "";
        final String alignment = alignmentPart(exploration.player().properties().alignment(), exploration.player().properties().experience().level(), id);
        final boolean disguised = mountPart.isEmpty() && exploration.player().properties().alignment().disguised();
        final String lastResult = constantPart;

        int newHash = 17 * id;

        newHash = 31 * newHash + name.hashCode();
        newHash = 31 * newHash + race.hashCode();
        newHash = 31 * newHash + gfxId;
        newHash = 31 * newHash + size.hashCode();
        newHash = 31 * newHash + gender.hashCode();
        newHash = 31 * newHash + colors.hashCode();
        newHash = 31 * newHash + accessories.hashCode();
        newHash = 31 * newHash + restrictions;
        newHash = 31 * newHash + guild.hashCode();
        newHash = 31 * newHash + emotePart.hashCode();
        newHash = 31 * newHash + aura;
        newHash = 31 * newHash + mountPart.hashCode();
        newHash = 31 * newHash + alignment.hashCode();
        newHash = 31 * newHash + (disguised ? 1 : 0);

        if (lastResult != null && newHash == constPartHash) {
            return lastResult;
        }

        constPartHash = newHash;

        return constantPart = "0;" + // bonus
            id + ";" +
            name + ";" +
            race.ordinal() + ";" + // @todo title
            appearancePart(disguised, exploration.player().spriteInfo(), alignment) + ";" +
            (aura > 0 ? Integer.toString(aura) : "") + ";" +
            emotePart + ";" + // Static emote
            ";" + // @todo emote timer
            guild + ";" +
            Integer.toString(restrictions, 36) + ";" +
            mountPart
        ;
    }
}
