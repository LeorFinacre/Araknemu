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
 * Copyright (c) 2017-2019 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.fight.fighter.player;

import fr.quatrevieux.araknemu.game.fight.FighterSprite;
import fr.quatrevieux.araknemu.game.fight.castable.Castable;
import fr.quatrevieux.araknemu.game.fight.castable.closeCombat.CastableWeapon;
import fr.quatrevieux.araknemu.game.fight.event.FighterReadyStateChanged;
import fr.quatrevieux.araknemu.game.fight.fighter.AbstractPlayableFighter;
import fr.quatrevieux.araknemu.game.fight.fighter.BaseFighterSpellList;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterCharacteristics;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterLife;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterSpellList;
import fr.quatrevieux.araknemu.game.fight.fighter.operation.FighterOperation;
import fr.quatrevieux.araknemu.game.fight.team.FightTeam;
import fr.quatrevieux.araknemu.game.item.type.Weapon;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.PlayerSessionScope;
import fr.quatrevieux.araknemu.game.player.inventory.InventoryEntry;
import fr.quatrevieux.araknemu.game.player.inventory.slot.WeaponSlot;
import fr.quatrevieux.araknemu.game.spell.boost.DispatcherSpellsBoosts;
import fr.quatrevieux.araknemu.game.spell.SpellList;
import fr.quatrevieux.araknemu.game.spell.boost.SimpleSpellsBoosts;
import fr.quatrevieux.araknemu.network.game.GameSession;
import org.checkerframework.checker.index.qual.Positive;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;

import java.util.Optional;

/**
 * Fighter for a player
 */
public final class PlayerFighter extends AbstractPlayableFighter implements PlayerSessionScope {
    private volatile GamePlayer player;
    private final PlayerFighterProperties properties;
    private final PlayerFighterSprite sprite;
    private final FighterSpellList spells;

    private boolean ready = false;
    private volatile boolean muted = false;
    private @MonotonicNonNull Castable closeCombat;
    private @MonotonicNonNull FightTeam team;

    public PlayerFighter(GamePlayer player) {
        this(player, player.properties().spells());
    }

    /**
     * @param player The player
     * @param spells The spells usable in fight (ex: the spells of an incarnation)
     */
    @SuppressWarnings({"assignment", "argument", "method.invocation"})
    public PlayerFighter(GamePlayer player, SpellList spells) {
        this.player = player;

        final CurrentPlayerView current = new CurrentPlayerView(this);

        this.properties = new PlayerFighterProperties(this, current.properties());
        this.sprite = new PlayerFighterSprite(this, current.spriteInfo());
        this.spells = new BaseFighterSpellList(
            spells,
            new DispatcherSpellsBoosts(new SimpleSpellsBoosts(), dispatcher())
        );
    }

    @Override
    public void init() {
        properties.life().init();

        super.init();
    }

    /**
     * Get the base player data
     */
    public GamePlayer player() {
        return player;
    }

    /**
     * Attach the fighter to a newly loaded player
     *
     * Used when a disconnected player comes back into its fight : the player is loaded again with its new session,
     * and replaces the previous one. The fight data (life, buffs, cell...) are kept by the fighter.
     *
     * The packets are not sent to the new player until {@link PlayerFighter#rejoin()} is called,
     * because the client is not ready to display the fight yet.
     *
     * @param player The new player. Must be the same character as the current one.
     */
    public void reattach(GamePlayer player) {
        if (player.id() != this.player.id()) {
            throw new IllegalArgumentException("The fighter can only be attached to the same character");
        }

        this.muted = true;
        this.player = player;
    }

    /**
     * Start the fight session of the attached player, and send it again the fight packets
     *
     * @see PlayerFighter#reattach(GamePlayer)
     */
    public void rejoin() {
        muted = false;
        player.start(this);
    }

    @Override
    public int id() {
        return player.id();
    }

    @Override
    public FighterSprite sprite() {
        return sprite;
    }

    @Override
    public FighterLife life() {
        return properties.life();
    }

    @Override
    public FighterCharacteristics characteristics() {
        return properties.characteristics();
    }

    /**
     * Get the properties of the current character
     */
    @Override
    public PlayerFighterProperties properties() {
        return properties;
    }

    @Override
    public FighterSpellList spells() {
        return spells;
    }

    @Override
    public void dispatch(Object event) {
        final boolean fighting = player.isFighting();

        player.dispatch(event);

        // Forward event to fighter is the player is not in fight (i.e. has left or not yet join the fight)
        // Note: because the first dispatch may change the isFighting value, this value should be checked before and after
        if (!fighting && !player.isFighting()) {
            dispatcher().dispatch(event);
        }
    }

    @Override
    public void register(GameSession session) {
        session.setFighter(this);
    }

    @Override
    public void unregister(GameSession session) {
        session.setFighter(null);
    }

    @Override
    public Optional<Castable> closeCombat() {
        return Optional.of(getCloseCombat());
    }

    @Override
    public @Positive int level() {
        return player.properties().experience().level();
    }

    @Override
    public FightTeam team() {
        if (team == null) {
            throw new IllegalStateException("Team is not set");
        }

        return team;
    }

    /**
     * Set the fighter team
     */
    public void setTeam(FightTeam team) {
        this.team = team;
    }

    @Override
    public void send(Object packet) {
        if (!muted) {
            player.send(packet);
        }
    }

    @Override
    public boolean ready() {
        return ready;
    }

    @Override
    public <O extends FighterOperation> O apply(O operation) {
        operation.onPlayer(this);

        return operation;
    }

    /**
     * Change the ready flag
     */
    public void setReady(boolean ready) {
        this.ready = ready;
        fight().dispatch(new FighterReadyStateChanged(this));
    }

    @Override
    public boolean invoked() {
        return false;
    }

    private Castable getCloseCombat() {
        if (closeCombat != null) {
            return closeCombat;
        }

        return closeCombat = player.inventory()
            .bySlot(WeaponSlot.SLOT_ID)
            .map(InventoryEntry::item)
            .filter(Weapon.class::isInstance)
            .map(Weapon.class::cast)
            .<Castable>map(weapon -> new CastableWeapon(player.race().weaponAbility(weapon.type()), weapon))
            .orElseGet(player.race()::closeCombat)
        ;
    }
}
