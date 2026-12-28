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

package fr.quatrevieux.araknemu.data.constant;

import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Items effects known by the server
 *
 * The effect data (type, characteristic...) are stored into the ITEM_EFFECT table,
 * and loaded by {@link fr.quatrevieux.araknemu.game.item.effect.ItemEffectTemplates}.
 * This enum only gives a name to the effects used by the server code, and lists the effects allowed on items.
 */
public enum Effect {
    NONE(0),

    DIVORCE(7),
    LEARN_EMOTE(10),

    HEAL2(81),
    STOLEN_AP(84),
    STOLEN_WATER(91),
    STOLEN_EARTH(92),
    STOLEN_WIND(93),
    STOLEN_FIRE(94),
    STOLEN_NEUTRAL(95),
    INFLICT_DAMAGE_WATER(96),
    INFLICT_DAMAGE_EARTH(97),
    INFLICT_DAMAGE_WIND(98),
    INFLICT_DAMAGE_FIRE(99),
    INFLICT_DAMAGE_NEUTRAL(100),
    SUB_ACTION_POINTS_DODGE(101),


    HEAL(108),
    ADD_LIFE(110),

    ADD_ACTION_POINTS(111),
    ADD_DAMAGE(112),
    MULTIPLY_DAMAGE(114), // Known by the client, without item behaviour
    ADD_CRITICAL_HIT(115),
    SUB_RANGE_POINTS(116),
    ADD_RANGE_POINTS(117),
    ADD_STRENGTH(118),
    ADD_AGILITY(119),
    ADD_DAMAGE2(121),
    ADD_CRITICAL_FAILURE(122),
    ADD_CHANCE(123),
    ADD_WISDOM(124),
    ADD_VITALITY(125),
    ADD_INTELLIGENCE(126),

    SUB_MOVEMENT_POINTS_DODGE(127),

    ADD_MOVEMENT_POINTS(128),
    STOLEN_KAMAS(130),
    ADD_DAMAGE_PERCENT(138),

    ADD_ENERGY_POINTS(139),
    CHANGE_SPEAK(146),
    CHANGE_APPEARANCE(149),

    SUB_CHANCE(152),
    SUB_VITALITY(153),
    SUB_AGILITY(154),
    SUB_INTELLIGENCE(155),
    SUB_WISDOM(156),
    SUB_STRENGTH(157),
    ADD_PODS(158),
    SUB_PODS(159),
    ADD_DODGE_AP(160),
    ADD_DODGE_MP(161),
    SUB_DODGE_AP(162),
    SUB_DODGE_MP(163),
    SUB_DAMAGE(164),
    SUB_ACTION_POINTS(168),
    SUB_MOVEMENT_POINTS(169),
    SUB_CRITICAL_HIT(171),
    SUB_REDUCE_DAMAGE_MAGIC(172),
    SUB_REDUCE_DAMAGE_PHYSIC(173),
    ADD_INITIATIVE(174),
    SUB_INITIATIVE(175),
    ADD_DISCERNMENT(176),
    SUB_DISCERNMENT(177),
    ADD_HEAL_POINTS(178),
    SUB_HEAL_POINTS(179),
    ADD_SUMMONS(182),

    ADD_REDUCE_DAMAGE_MAGIC(183), // No server characteristic matches it: no item behaviour
    ADD_REDUCE_DAMAGE_PHYSIC(184),

    UNKNOWN_193(193),
    EARN_KAMAS(194),
    TRANSFORM_TO(197),
    RESURECT(206),

    ADD_REDUCE_DAMAGE_PERCENT_EARTH(210),
    ADD_REDUCE_DAMAGE_PERCENT_WATER(211),
    ADD_REDUCE_DAMAGE_PERCENT_WIND(212),
    ADD_REDUCE_DAMAGE_PERCENT_FIRE(213),
    ADD_REDUCE_DAMAGE_PERCENT_NEUTRAL(214),
    SUB_REDUCE_DAMAGE_PERCENT_EARTH(215),
    SUB_REDUCE_DAMAGE_PERCENT_WATER(216),
    SUB_REDUCE_DAMAGE_PERCENT_WIND(217),
    SUB_REDUCE_DAMAGE_PERCENT_FIRE(218),
    SUB_REDUCE_DAMAGE_PERCENT_NEUTRAL(219),

    ADD_COUNTER_DAMAGE(220),
    GIFT_CONTENT(222), // "Qu'y a-t-il la dedans ?" : displayed on the gifts (ex: "Cadeau de Nowel"), without parameters
    ADD_TRAP_DAMAGE(225),
    ADD_TRAP_PERCENT_DAMAGE(226),

    ADD_REDUCE_DAMAGE_EARTH(240),
    ADD_REDUCE_DAMAGE_WATER(241),
    ADD_REDUCE_DAMAGE_WIND(242),
    ADD_REDUCE_DAMAGE_FIRE(243),
    ADD_REDUCE_DAMAGE_NEUTRAL(244),
    SUB_REDUCE_DAMAGE_WATER(246),
    SUB_REDUCE_DAMAGE_EARTH(245),
    SUB_REDUCE_DAMAGE_WIND(247),
    SUB_REDUCE_DAMAGE_FIRE(248),
    SUB_REDUCE_DAMAGE_NEUTRAL(249),

    ADD_REDUCE_DAMAGE_PERCENT_PVP_EARTH(250),
    ADD_REDUCE_DAMAGE_PERCENT_PVP_WATER(251),
    ADD_REDUCE_DAMAGE_PERCENT_PVP_WIND(252),
    ADD_REDUCE_DAMAGE_PERCENT_PVP_FIRE(253),
    ADD_REDUCE_DAMAGE_PERCENT_PVP_NEUTRAL(254),
    SUB_REDUCE_DAMAGE_PERCENT_PVP_WATER(255),
    SUB_REDUCE_DAMAGE_PERCENT_PVP_EARTH(256),
    SUB_REDUCE_DAMAGE_PERCENT_PVP_WIND(257),
    SUB_REDUCE_DAMAGE_PERCENT_PVP_FIRE(258),
    SUB_REDUCE_DAMAGE_PERCENT_PVP_NEUTRAL(259),

    ADD_REDUCE_DAMAGE_PVP_EARTH(260),
    ADD_REDUCE_DAMAGE_PVP_WATER(261),
    ADD_REDUCE_DAMAGE_PVP_WIND(262),
    ADD_REDUCE_DAMAGE_PVP_FIRE(263),
    ADD_REDUCE_DAMAGE_PVP_NEUTRAL(264),

    SPELL_ADD_RANGE(281),
    SPELL_SET_MODIFIABLE_RANGE(282),
    SPELL_ADD_DAMAGE(283),
    SPELL_ADD_HEAL(284),
    SPELL_SUB_AP(285),
    SPELL_SUB_DELAY(286),
    SPELL_ADD_CRITICAL_HIT(287),
    SPELL_REMOVE_LINE_CAST(288),
    SPELL_REMOVE_LINE_OF_SIGHT(289),
    SPELL_ADD_PER_TURN_CAST(290),
    SPELL_ADD_PER_TARGET_CAST(291),
    SPELL_SET_DELAY(292),

    SPELL_ADD_BASE_DAMAGE(293),
    SPELL_SUB_RANGE(294),

    RETURN_TO_SAVE_POINT(600),
    LEARN_JOB(603),
    LEARN_SPELL(604),
    ADD_XP(605),
    ADD_CHARACT_WISDOM(606),
    ADD_CHARACT_STRENGTH(607),
    ADD_CHARACT_LUCK(608),
    ADD_CHARACT_AGILITY(609),
    ADD_CHARACT_VITALITY(610),
    ADD_CHARACT_INTELLIGENCE(611),
    ADD_CHARACT_POINT(612),
    ADD_SPELL_POINT(613),

    ADD_JOB_XP(614),
    FORGOT_JOB(615),
    FORGOT_SPELL_LEVEL(616),
    CONSULT(620),
    INVOKE_CAPTURE(621),
    SOUL_STONE_MONSTER(623), // A monster captured into a full soul stone
    FIREWORK(654),
    INCARNATION_LEVEL(669), // Experience of an incarnation weapon as first parameter, level as third (displayed)

    CHANGE_ATTACK_ELEMENT(700),
    REPAIR_BREAKABLE_ITEM(702),

    MONSTER_CAPTURE(705),
    MOUNT_CAPTURE(706),

    ADDITIONAL_COST(710),
    PET_SOUL(717), // Monsters killed by a soul eater pet : monster id as first parameter, count as third
    HUNTER_WEAPON(795),
    PET_LIFE(800),
    RECEIVED_DATE(805), // Date when the item has been received : year, month * 100 + day (month from 0), hour * 100 + minute
    PET_CORPULENCE(806), // Value as first parameter, 7 on the second if obese, 7 on the third if lean
    PET_LAST_MEAL(807), // Meals count since the last gain as first parameter, item template id of the last meal as third
    PET_LAST_MEAL_DATE(808), // Year, month * 100 + day (month from 0), hour * 100 + minute
    SIZE(810),
    REMAINING_TURNS(811),
    BREAKABLE_ITEM_POINTS(812),
    KEY_RING_KEY(814), // Dungeon key available on the key ring : key item template id as third parameter
    RUNE_FRAGMENT(815), // Runes contained by a "Fragment Magique" : rune item template id as first parameter, quantity as second. Not displayed by the client

    ADD_SERENITY(930),
    ADD_AGGRESSIVENESS(931),
    ADD_ENDURANCE(932),
    SUB_ENDURANCE(933),
    ADD_LOVE(934),
    SUB_LOVE(935),
    ADD_MATURITY(936),
    SUB_MATURITY(937),
    INCREASE_CAPACITY(939),
    INCREASED_CAPACITY(940),
    MOUNT_PARK_OBJECT(948),

    SMITHMAGIC_WELL(984), // Weight stored by the smithmagic, as first parameter. Not displayed by the client
    MODIFIED_BY(985), // Name of the smithmagus who signed the item, as text

    MOUNT_CERTIFICATE(995),
    MOUNT_OWNER(996),
    MOUNT_NAME(997),
    MOUNT_VALIDITY(998),

    // Living items (Obvijevans) : the values are stored as third parameter, read by the client
    LIVING_ITEM_TEMPLATE(970), // Template of the living item, on its host item (the client takes the appearance from it)
    LIVING_ITEM_MOOD(971), // 0 for lean, 1 for satisfied, 2 for fat
    LIVING_ITEM_SKIN(972), // Chosen skin, from 1 to the level
    LIVING_ITEM_TYPE(973), // Item type of the hosts and of the food
    LIVING_ITEM_EXPERIENCE(974),
    ;

    private static final Map<Integer, Effect> effects = new HashMap<>();

    private final int id;

    static {
        for (Effect effect : values()) {
            effects.put(effect.id, effect);
        }
    }

    private Effect(int id) {
        this.id = id;
    }

    /**
     * Get the effect id
     */
    public int id() {
        return id;
    }

    /**
     * Get effect by its id
     *
     * @see Effect#id()
     */
    public static Effect byId(int id) {
        final Effect effect = effects.get(id);

        if (effect == null) {
            throw new NoSuchElementException("Effect " + id + " is not supported");
        }

        return effect;
    }

    /**
     * Get effect by its id, or null if the effect is not known by the server
     *
     * @see Effect#byId(int)
     */
    public static @Nullable Effect byIdOrNull(int id) {
        return effects.get(id);
    }
}
