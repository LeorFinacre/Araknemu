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

package fr.quatrevieux.araknemu.data.living.entity.mount;

import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.index.qual.Positive;

/**
 * A mount (i.e. a dragoturkey) owned by a player
 */
public final class Mount {
    public static final int LOCATION_CERTIFICATE = 0;
    public static final int LOCATION_SHED = 1;
    public static final int LOCATION_EQUIPPED = 2;
    public static final int LOCATION_PARK = 3;

    private final int id;
    private final int serverId;
    private int ownerId;
    private @NonNegative int modelId;
    private String name;
    private @NonNegative int gender;
    private @Positive int level;
    private @NonNegative long experience;
    private String capacities;
    private boolean wild;
    private boolean castrated;
    private @NonNegative int location;
    private @NonNegative int parkMapId = 0;
    private int parkCell = -1;
    private @NonNegative long fecundationDate = 0;
    private int coupleId = 0;
    private boolean riding;
    private @NonNegative int xpPercent;
    private @NonNegative int energy;
    private @NonNegative int maturity;
    private int serenity;
    private @NonNegative int love;
    private @NonNegative int stamina;
    private @NonNegative int tiredness;
    private @NonNegative int reproductions;
    private String ancestors;

    public Mount(int id, int serverId, int ownerId, @NonNegative int modelId, String name, @NonNegative int gender, @Positive int level, @NonNegative long experience, String capacities, boolean wild, boolean castrated, @NonNegative int location, boolean riding, @NonNegative int xpPercent, @NonNegative int energy, @NonNegative int maturity, int serenity, @NonNegative int love, @NonNegative int stamina, @NonNegative int tiredness, @NonNegative int reproductions, String ancestors) {
        this.id = id;
        this.serverId = serverId;
        this.ownerId = ownerId;
        this.modelId = modelId;
        this.name = name;
        this.gender = gender;
        this.level = level;
        this.experience = experience;
        this.capacities = capacities;
        this.wild = wild;
        this.castrated = castrated;
        this.location = location;
        this.riding = riding;
        this.xpPercent = xpPercent;
        this.energy = energy;
        this.maturity = maturity;
        this.serenity = serenity;
        this.love = love;
        this.stamina = stamina;
        this.tiredness = tiredness;
        this.reproductions = reproductions;
        this.ancestors = ancestors;
    }

    /**
     * The mount id. This id is used on the certificate
     */
    public int id() {
        return id;
    }

    public int serverId() {
        return serverId;
    }

    /**
     * The owner player id
     */
    public int ownerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * The mount model (i.e. its color), see the mount template
     */
    public @NonNegative int modelId() {
        return modelId;
    }

    public void setModelId(@NonNegative int modelId) {
        this.modelId = modelId;
    }

    /**
     * The name given by the owner. Empty if not named
     */
    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * 0 for a male, 1 for a female
     */
    public @NonNegative int gender() {
        return gender;
    }

    public void setGender(@NonNegative int gender) {
        this.gender = gender;
    }

    /**
     * The mount level, from 1 to 100
     */
    public @Positive int level() {
        return level;
    }

    public void setLevel(@Positive int level) {
        this.level = level;
    }

    /**
     * The total mount experience
     */
    public @NonNegative long experience() {
        return experience;
    }

    public void setExperience(@NonNegative long experience) {
        this.experience = experience;
    }

    /**
     * The special capacities, as a comma separated list of ids. Empty if none
     */
    public String capacities() {
        return capacities;
    }

    public void setCapacities(String capacities) {
        this.capacities = capacities;
    }

    /**
     * Does the mount is wild ? A wild mount cannot be ridden
     */
    public boolean wild() {
        return wild;
    }

    public void setWild(boolean wild) {
        this.wild = wild;
    }

    /**
     * Does the mount is castrated ? A castrated mount cannot breed
     */
    public boolean castrated() {
        return castrated;
    }

    public void setCastrated(boolean castrated) {
        this.castrated = castrated;
    }

    /**
     * Where the mount is stored : 0 in a certificate, 1 in the shed, 2 equipped, 3 in the mount park
     */
    public @NonNegative int location() {
        return location;
    }

    public void setLocation(@NonNegative int location) {
        this.location = location;
    }

    /**
     * The map of the mount park where the mount is stored
     * Only relevant for the location {@link Mount#LOCATION_PARK}
     */
    public @NonNegative int parkMapId() {
        return parkMapId;
    }

    public void setParkMapId(@NonNegative int parkMapId) {
        this.parkMapId = parkMapId;
    }

    /**
     * The cell of the mount into the park, or -1 if not known (the mount appears in front of the door)
     */
    public int parkCell() {
        return parkCell;
    }

    public void setParkCell(int parkCell) {
        this.parkCell = parkCell;
    }

    /**
     * The fecundation time, as unix timestamp in milliseconds, or 0 if the mount is not fecundated
     */
    public @NonNegative long fecundationDate() {
        return fecundationDate;
    }

    public void setFecundationDate(@NonNegative long fecundationDate) {
        this.fecundationDate = fecundationDate;
    }

    /**
     * The mount id of the father of the coming babies, or 0 if the mount is not fecundated
     */
    public int coupleId() {
        return coupleId;
    }

    public void setCoupleId(int coupleId) {
        this.coupleId = coupleId;
    }

    /**
     * Does the owner rides the mount ?
     */
    public boolean riding() {
        return riding;
    }

    public void setRiding(boolean riding) {
        this.riding = riding;
    }

    /**
     * The percent of the experience won by the owner given to the mount
     */
    public @NonNegative int xpPercent() {
        return xpPercent;
    }

    public void setXpPercent(@NonNegative int xpPercent) {
        this.xpPercent = xpPercent;
    }

    /**
     * The current energy
     */
    public @NonNegative int energy() {
        return energy;
    }

    public void setEnergy(@NonNegative int energy) {
        this.energy = energy;
    }

    /**
     * The current maturity
     */
    public @NonNegative int maturity() {
        return maturity;
    }

    public void setMaturity(@NonNegative int maturity) {
        this.maturity = maturity;
    }

    /**
     * The current serenity. Negative value means aggressive
     */
    public int serenity() {
        return serenity;
    }

    public void setSerenity(int serenity) {
        this.serenity = serenity;
    }

    /**
     * The current love
     */
    public @NonNegative int love() {
        return love;
    }

    public void setLove(@NonNegative int love) {
        this.love = love;
    }

    /**
     * The current stamina
     */
    public @NonNegative int stamina() {
        return stamina;
    }

    public void setStamina(@NonNegative int stamina) {
        this.stamina = stamina;
    }

    /**
     * The current tiredness
     */
    public @NonNegative int tiredness() {
        return tiredness;
    }

    public void setTiredness(@NonNegative int tiredness) {
        this.tiredness = tiredness;
    }

    /**
     * The number of reproductions
     */
    public @NonNegative int reproductions() {
        return reproductions;
    }

    public void setReproductions(@NonNegative int reproductions) {
        this.reproductions = reproductions;
    }

    /**
     * The ancestors models, as comma separated list
     */
    public String ancestors() {
        return ancestors;
    }

    public void setAncestors(String ancestors) {
        this.ancestors = ancestors;
    }

    /**
     * Create a copy of the entity with a new id
     */
    public Mount withId(int id) {
        final Mount mount = new Mount(id, serverId, ownerId, modelId, name, gender, level, experience, capacities, wild, castrated, location, riding, xpPercent, energy, maturity, serenity, love, stamina, tiredness, reproductions, ancestors);

        mount.setParkMapId(parkMapId);
        mount.setParkCell(parkCell);
        mount.setFecundationDate(fecundationDate);
        mount.setCoupleId(coupleId);

        return mount;
    }
}
