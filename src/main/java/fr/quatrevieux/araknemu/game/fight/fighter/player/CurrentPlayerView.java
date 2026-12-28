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

package fr.quatrevieux.araknemu.game.fight.fighter.player;

import fr.arakne.utils.value.Colors;
import fr.arakne.utils.value.constant.Gender;
import fr.arakne.utils.value.constant.Race;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.game.player.CharacterProperties;
import fr.quatrevieux.araknemu.game.player.alignment.PlayerAlignment;
import fr.quatrevieux.araknemu.game.player.characteristic.CharacterCharacteristics;
import fr.quatrevieux.araknemu.game.player.energy.PlayerEnergy;
import fr.quatrevieux.araknemu.game.player.experience.GamePlayerExperience;
import fr.quatrevieux.araknemu.game.player.spell.SpellBook;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteInfo;
import fr.quatrevieux.araknemu.game.player.sprite.SpriteSize;
import fr.quatrevieux.araknemu.game.world.creature.Life;
import fr.quatrevieux.araknemu.game.world.creature.accessory.Accessories;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.Characteristics;
import fr.quatrevieux.araknemu.game.world.creature.characteristics.MutableCharacteristics;
import org.checkerframework.checker.index.qual.NonNegative;

/**
 * Views on the data of the player of a fighter
 *
 * The views always read the current player of the fighter :
 * when a disconnected player comes back into its fight, the fighter is attached to the newly loaded player,
 * and its properties, characteristics and sprite follow it.
 */
final class CurrentPlayerView {
    private final PlayerFighter fighter;
    private final CharacterProperties properties = new Properties();
    private final CharacterCharacteristics characteristics = new CurrentCharacteristics();
    private final Life life = new CurrentLife();
    private final SpriteInfo spriteInfo = new CurrentSpriteInfo();

    CurrentPlayerView(PlayerFighter fighter) {
        this.fighter = fighter;
    }

    /**
     * The properties of the current player
     */
    public CharacterProperties properties() {
        return properties;
    }

    /**
     * The sprite information of the current player
     */
    public SpriteInfo spriteInfo() {
        return spriteInfo;
    }

    private CharacterProperties playerProperties() {
        return fighter.player().properties();
    }

    private final class Properties implements CharacterProperties {
        @Override
        public CharacterCharacteristics characteristics() {
            return characteristics;
        }

        @Override
        public Life life() {
            return life;
        }

        @Override
        public SpellBook spells() {
            return playerProperties().spells();
        }

        @Override
        public GamePlayerExperience experience() {
            return playerProperties().experience();
        }

        @Override
        public long kamas() {
            return playerProperties().kamas();
        }

        @Override
        public PlayerEnergy energy() {
            return playerProperties().energy();
        }

        @Override
        public PlayerAlignment alignment() {
            return playerProperties().alignment();
        }
    }

    private final class CurrentCharacteristics implements CharacterCharacteristics {
        @Override
        public int get(Characteristic characteristic) {
            return playerProperties().characteristics().get(characteristic);
        }

        @Override
        public MutableCharacteristics base() {
            return playerProperties().characteristics().base();
        }

        @Override
        public Characteristics stuff() {
            return playerProperties().characteristics().stuff();
        }

        @Override
        public Characteristics feats() {
            return playerProperties().characteristics().feats();
        }

        @Override
        public Characteristics boost() {
            return playerProperties().characteristics().boost();
        }

        @Override
        public int boostPoints() {
            return playerProperties().characteristics().boostPoints();
        }

        @Override
        public int initiative() {
            return playerProperties().characteristics().initiative();
        }

        @Override
        public int discernment() {
            return playerProperties().characteristics().discernment();
        }

        @Override
        public int pods() {
            return playerProperties().characteristics().pods();
        }
    }

    private final class CurrentLife implements Life {
        @Override
        public @NonNegative int max() {
            return playerProperties().life().max();
        }

        @Override
        public @NonNegative int current() {
            return playerProperties().life().current();
        }
    }

    private final class CurrentSpriteInfo implements SpriteInfo {
        @Override
        public int id() {
            return info().id();
        }

        @Override
        public String name() {
            return info().name();
        }

        @Override
        public Colors colors() {
            return info().colors();
        }

        @Override
        public int gfxId() {
            return info().gfxId();
        }

        @Override
        public SpriteSize size() {
            return info().size();
        }

        @Override
        public Accessories accessories() {
            return info().accessories();
        }

        @Override
        public Gender gender() {
            return info().gender();
        }

        @Override
        public Race race() {
            return info().race();
        }

        private SpriteInfo info() {
            return fighter.player().spriteInfo();
        }
    }
}
