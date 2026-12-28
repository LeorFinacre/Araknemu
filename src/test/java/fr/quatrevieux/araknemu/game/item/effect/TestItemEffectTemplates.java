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

package fr.quatrevieux.araknemu.game.item.effect;

import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * Items effects data used by the tests: same values as the ITEM_EFFECT table of the SQL script
 * (effects handled by the server only)
 */
public final class TestItemEffectTemplates {
    private TestItemEffectTemplates() {}

    /**
     * All the effects data
     */
    public static List<ItemEffectTemplate> all() {
        return Arrays.asList(
            new ItemEffectTemplate(0, EffectType.SPECIAL, null, 0, ""),
            new ItemEffectTemplate(7, EffectType.USE, null, 0, "Divorcer le couple"),
            new ItemEffectTemplate(10, EffectType.USE, null, 0, "Permet d'utiliser l'émoticon #3"),
            new ItemEffectTemplate(81, EffectType.WEAPON, null, 0, "PDV rendus : #1{~1~2 à }#2"),
            new ItemEffectTemplate(84, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PA"),
            new ItemEffectTemplate(91, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PDV (eau)"),
            new ItemEffectTemplate(92, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PDV (terre)"),
            new ItemEffectTemplate(93, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PDV (air)"),
            new ItemEffectTemplate(94, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PDV (feu)"),
            new ItemEffectTemplate(95, EffectType.WEAPON, null, 0, "Vole #1{~1~2 à }#2 PDV (neutre)"),
            new ItemEffectTemplate(96, EffectType.WEAPON, null, 0, "Dommages : #1{~1~2 à }#2 (eau)"),
            new ItemEffectTemplate(97, EffectType.WEAPON, null, 0, "Dommages : #1{~1~2 à }#2 (terre)"),
            new ItemEffectTemplate(98, EffectType.WEAPON, null, 0, "Dommages : #1{~1~2 à }#2 (air)"),
            new ItemEffectTemplate(99, EffectType.WEAPON, null, 0, "Dommages : #1{~1~2 à }#2 (feu)"),
            new ItemEffectTemplate(100, EffectType.WEAPON, null, 0, "Dommages : #1{~1~2 à }#2 (neutre)"),
            new ItemEffectTemplate(101, EffectType.WEAPON, null, 0, "PA perdus à la cible : #1{~1~2 à }#2"),
            new ItemEffectTemplate(108, EffectType.WEAPON, null, 0, "PDV rendus : #1{~1~2 à }#2"),
            new ItemEffectTemplate(110, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en vie"),
            new ItemEffectTemplate(111, EffectType.CHARACTERISTIC, Characteristic.ACTION_POINT, 1, "+#1{~1~2 à }#2 PA"),
            new ItemEffectTemplate(112, EffectType.CHARACTERISTIC, Characteristic.FIXED_DAMAGE, 1, "+#1{~1~2 à }#2 de dommages"),
            new ItemEffectTemplate(114, EffectType.SPECIAL, null, 0, "Multiplie les dommages par #1"),
            new ItemEffectTemplate(115, EffectType.CHARACTERISTIC, Characteristic.CRITICAL_BONUS, 1, "+#1{~1~2 à }#2 aux coups critiques"),
            new ItemEffectTemplate(116, EffectType.CHARACTERISTIC, Characteristic.SIGHT_BOOST, -1, "-#1{~1~2 à -}#2 à la portée"),
            new ItemEffectTemplate(117, EffectType.CHARACTERISTIC, Characteristic.SIGHT_BOOST, 1, "+#1{~1~2 à }#2 à la portée"),
            new ItemEffectTemplate(118, EffectType.CHARACTERISTIC, Characteristic.STRENGTH, 1, "+#1{~1~2 à }#2 en force"),
            new ItemEffectTemplate(119, EffectType.CHARACTERISTIC, Characteristic.AGILITY, 1, "+#1{~1~2 à }#2 en agilité"),
            new ItemEffectTemplate(121, EffectType.CHARACTERISTIC, Characteristic.FIXED_DAMAGE, 1, "+#1{~1~2 à }#2 de dommages"),
            new ItemEffectTemplate(122, EffectType.CHARACTERISTIC, Characteristic.FAIL_MALUS, 1, "+#1{~1~2 à }#2 aux échecs critiques"),
            new ItemEffectTemplate(123, EffectType.CHARACTERISTIC, Characteristic.LUCK, 1, "+#1{~1~2 à }#2 à la chance"),
            new ItemEffectTemplate(124, EffectType.CHARACTERISTIC, Characteristic.WISDOM, 1, "+#1{~1~2 à }#2 en sagesse"),
            new ItemEffectTemplate(125, EffectType.CHARACTERISTIC, Characteristic.VITALITY, 1, "+#1{~1~2 à }#2 en vitalité"),
            new ItemEffectTemplate(126, EffectType.CHARACTERISTIC, Characteristic.INTELLIGENCE, 1, "+#1{~1~2 à }#2 en intelligence"),
            new ItemEffectTemplate(127, EffectType.WEAPON, null, 0, "PM perdus : #1{~1~2 à }#2"),
            new ItemEffectTemplate(128, EffectType.CHARACTERISTIC, Characteristic.MOVEMENT_POINT, 1, "+#1{~1~2 à }#2 PM"),
            new ItemEffectTemplate(130, EffectType.WEAPON, null, 0, "Vole  #1{~1~2 à }#2 d'or"),
            new ItemEffectTemplate(138, EffectType.CHARACTERISTIC, Characteristic.PERCENT_DAMAGE, 1, "Augmente les dommages de #1{~1~2 à }#2%"),
            new ItemEffectTemplate(139, EffectType.USE, null, 0, "Rend #1{~1~2 à }#2 points d'énergie"),
            new ItemEffectTemplate(146, EffectType.SPECIAL, null, 0, "Change les paroles"),
            new ItemEffectTemplate(149, EffectType.USE, null, 0, "Change l'apparence"),
            new ItemEffectTemplate(152, EffectType.CHARACTERISTIC, Characteristic.LUCK, -1, "-#1{~1~2 à -}#2 en chance"),
            new ItemEffectTemplate(153, EffectType.CHARACTERISTIC, Characteristic.VITALITY, -1, "-#1{~1~2 à -}#2 en vitalité"),
            new ItemEffectTemplate(154, EffectType.CHARACTERISTIC, Characteristic.AGILITY, -1, "-#1{~1~2 à -}#2 en agilité"),
            new ItemEffectTemplate(155, EffectType.CHARACTERISTIC, Characteristic.INTELLIGENCE, -1, "-#1{~1~2 à -}#2 en intelligence"),
            new ItemEffectTemplate(156, EffectType.CHARACTERISTIC, Characteristic.WISDOM, -1, "-#1{~1~2 à -}#2 en sagesse"),
            new ItemEffectTemplate(157, EffectType.CHARACTERISTIC, Characteristic.STRENGTH, -1, "-#1{~1~2 à -}#2 en force"),
            new ItemEffectTemplate(158, EffectType.SPECIAL, null, 0, "Augmente le poids portable de #1{~1~2 à }#2 pods"),
            new ItemEffectTemplate(159, EffectType.SPECIAL, null, 0, "Réduit le poids portable de #1{~1~2 à }#2 pods"),
            new ItemEffectTemplate(160, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_ACTION_POINT, 1, "+#1{~1~2 à }#2 % de chance d'esquiver les pertes de PA"),
            new ItemEffectTemplate(161, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_MOVEMENT_POINT, 1, "+#1{~1~2 à }#2 % de chance d'esquiver les pertes de PM"),
            new ItemEffectTemplate(162, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_ACTION_POINT, -1, "-#1{~1~2 à }#2 % de chance d'esquiver les pertes de PA"),
            new ItemEffectTemplate(163, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_MOVEMENT_POINT, -1, "-#1{~1~2 à }#2 % de chance d'esquiver les pertes de PM"),
            new ItemEffectTemplate(164, EffectType.CHARACTERISTIC, Characteristic.FIXED_DAMAGE, -1, "Dommages réduits de #1%"),
            new ItemEffectTemplate(168, EffectType.CHARACTERISTIC, Characteristic.ACTION_POINT, -1, "-#1{~1~2 à -}#2 PA"),
            new ItemEffectTemplate(169, EffectType.CHARACTERISTIC, Characteristic.MOVEMENT_POINT, -1, "-#1{~1~2 à -}#2 PM"),
            new ItemEffectTemplate(171, EffectType.CHARACTERISTIC, Characteristic.CRITICAL_BONUS, -1, "-#1{~1~2 à }#2 aux coups critiques"),
            new ItemEffectTemplate(172, EffectType.SPECIAL, null, 0, "Réduction magique diminué de #1{~1~2 à }#2"),
            new ItemEffectTemplate(173, EffectType.SPECIAL, null, 0, "Réduction physique diminué de #1{~1~2 à }#2"),
            new ItemEffectTemplate(174, EffectType.SPECIAL, null, 0, "+#1{~1~2 à }#2 en initiative"),
            new ItemEffectTemplate(175, EffectType.SPECIAL, null, 0, "-#1{~1~2 à }#2 en initiative"),
            new ItemEffectTemplate(176, EffectType.SPECIAL, null, 0, "+#1{~1~2 à }#2 en prospection"),
            new ItemEffectTemplate(177, EffectType.SPECIAL, null, 0, "-#1{~1~2 à }#2 en prospection"),
            new ItemEffectTemplate(178, EffectType.CHARACTERISTIC, Characteristic.HEALTH_BOOST, 1, "+#1{~1~2 à }#2 de soins"),
            new ItemEffectTemplate(179, EffectType.CHARACTERISTIC, Characteristic.HEALTH_BOOST, -1, "-#1{~1~2 à }#2 de soins"),
            new ItemEffectTemplate(182, EffectType.CHARACTERISTIC, Characteristic.MAX_SUMMONED_CREATURES, 1, "+#1{~1~2 à }#2 créatures invocables"),
            new ItemEffectTemplate(183, EffectType.SPECIAL, null, 0, "Réduction magique de #1{~1~2 à }#2"),
            new ItemEffectTemplate(184, EffectType.SPECIAL, null, 0, "Réduction physique de #1{~1~2 à }#2"),
            new ItemEffectTemplate(193, EffectType.USE, null, 0, ""),
            new ItemEffectTemplate(194, EffectType.USE, null, 0, "Gagner #1{~1~2 à }#2 kamas"),
            new ItemEffectTemplate(197, EffectType.USE, null, 0, "Transforme en #1"),
            new ItemEffectTemplate(206, EffectType.USE, null, 0, "Ressuscite la cible"),
            new ItemEffectTemplate(210, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_EARTH, 1, "#1{~1~2 à }#2 % de résistance à la terre"),
            new ItemEffectTemplate(211, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_WATER, 1, "#1{~1~2 à }#2 % de résistance à l'eau"),
            new ItemEffectTemplate(212, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_AIR, 1, "#1{~1~2 à }#2 % de résistance à l'air"),
            new ItemEffectTemplate(213, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_FIRE, 1, "#1{~1~2 à }#2 % de résistance au feu"),
            new ItemEffectTemplate(214, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_NEUTRAL, 1, "#1{~1~2 à }#2 % de résistance neutre"),
            new ItemEffectTemplate(215, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_EARTH, -1, "#1{~1~2 à }#2 % de faiblesse face à la terre"),
            new ItemEffectTemplate(216, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_WATER, -1, "#1{~1~2 à }#2 % de faiblesse face à l'eau "),
            new ItemEffectTemplate(217, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_AIR, -1, "#1{~1~2 à }#2 % de faiblesse face à l'air"),
            new ItemEffectTemplate(218, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_FIRE, -1, "#1{~1~2 à }#2 % de faiblesse face au feu"),
            new ItemEffectTemplate(219, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_NEUTRAL, -1, "#1{~1~2 à }#2 % de faiblesse neutre"),
            new ItemEffectTemplate(220, EffectType.CHARACTERISTIC, Characteristic.COUNTER_DAMAGE, 1, "Renvoie #1 dommages"),
            new ItemEffectTemplate(225, EffectType.CHARACTERISTIC, Characteristic.TRAP_BOOST, 1, "+#1{~1~2 à }#2 de dommages aux pièges"),
            new ItemEffectTemplate(226, EffectType.CHARACTERISTIC, Characteristic.PERCENT_TRAP_BOOST, 1, "+#1{~1~2 à }#2% de dommages aux pièges"),
            new ItemEffectTemplate(240, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_EARTH, 1, "+#1{~1~2 à }#2 de résistance à la terre"),
            new ItemEffectTemplate(241, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_WATER, 1, "+#1{~1~2 à }#2 de résistance à l'eau"),
            new ItemEffectTemplate(242, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_AIR, 1, "+#1{~1~2 à }#2 de résistance à l'air"),
            new ItemEffectTemplate(243, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_FIRE, 1, "+#1{~1~2 à }#2 de résistance au feu"),
            new ItemEffectTemplate(244, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_NEUTRAL, 1, "+#1{~1~2 à }#2 de résistance neutre"),
            new ItemEffectTemplate(245, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_EARTH, -1, "-#1{~1~2 à }#2 de résistance à la terre"),
            new ItemEffectTemplate(246, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_WATER, -1, "-#1{~1~2 à }#2 de résistance à l'eau"),
            new ItemEffectTemplate(247, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_AIR, -1, "-#1{~1~2 à }#2 de résistance à l'air"),
            new ItemEffectTemplate(248, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_FIRE, -1, "-#1{~1~2 à }#2 de résistance au feu"),
            new ItemEffectTemplate(249, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_NEUTRAL, -1, "-#1{~1~2 à }#2 de résistance neutre"),
            new ItemEffectTemplate(250, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_EARTH, 1, "#1{~1~2 à }#2 % de res. terre face aux combattants "),
            new ItemEffectTemplate(251, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_WATER, 1, "#1{~1~2 à }#2 % de res. eau face aux combattants"),
            new ItemEffectTemplate(252, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_AIR, 1, "#1{~1~2 à }#2 % de res. air face aux combattants"),
            new ItemEffectTemplate(253, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_FIRE, 1, "#1{~1~2 à }#2 % de res. feu face aux combattants"),
            new ItemEffectTemplate(254, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_NEUTRAL, 1, "#1{~1~2 à }#2 % de res. neutre face aux combattants"),
            new ItemEffectTemplate(255, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_WATER, -1, "#1{~1~2 à }#2 % de faiblesse terre face aux combattants"),
            new ItemEffectTemplate(256, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_EARTH, -1, "#1{~1~2 à }#2 % de faiblesse eau face aux combattants"),
            new ItemEffectTemplate(257, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_AIR, -1, "#1{~1~2 à }#2 % de faiblesse air face aux combattants"),
            new ItemEffectTemplate(258, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_FIRE, -1, "#1{~1~2 à }#2 % de faiblesse feu face aux combattants"),
            new ItemEffectTemplate(259, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PERCENT_PVP_NEUTRAL, -1, "#1{~1~2 à }#2 % de faiblesse neutre face aux combattants"),
            new ItemEffectTemplate(260, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PVP_EARTH, 1, "+#1{~1~2 à }#2 de res. terre face aux combattants "),
            new ItemEffectTemplate(261, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PVP_WATER, 1, "+#1{~1~2 à }#2 de res. eau face aux combattants "),
            new ItemEffectTemplate(262, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PVP_AIR, 1, "+#1{~1~2 à }#2 de res. air face aux combattants"),
            new ItemEffectTemplate(263, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PVP_FIRE, 1, "+#1{~1~2 à }#2 de res. feu aux combattants"),
            new ItemEffectTemplate(264, EffectType.CHARACTERISTIC, Characteristic.RESISTANCE_PVP_NEUTRAL, 1, "+#1{~1~2 à }#2 de res. neutre aux combattants"),
            new ItemEffectTemplate(281, EffectType.SPECIAL, null, 0, "Augmente la portée du sort #1 de #3"),
            new ItemEffectTemplate(282, EffectType.SPECIAL, null, 0, "Rend la portée du sort #1 modifiable"),
            new ItemEffectTemplate(283, EffectType.SPECIAL, null, 0, "+#3 de dommages sur le sort #1"),
            new ItemEffectTemplate(284, EffectType.SPECIAL, null, 0, "+#3 de soins sur le sort #1"),
            new ItemEffectTemplate(285, EffectType.SPECIAL, null, 0, "Réduit de #3 le coût en PA du sort #1"),
            new ItemEffectTemplate(286, EffectType.SPECIAL, null, 0, "Réduit de #3 le délai de relance du sort #1"),
            new ItemEffectTemplate(287, EffectType.SPECIAL, null, 0, "+#3 aux CC sur le sort #1"),
            new ItemEffectTemplate(288, EffectType.SPECIAL, null, 0, "Désactive le lancer en ligne du sort #1"),
            new ItemEffectTemplate(289, EffectType.SPECIAL, null, 0, "Désactive la ligne de vue du sort #1"),
            new ItemEffectTemplate(290, EffectType.SPECIAL, null, 0, "Augmente de #3 le nombre de lancer maximal par tour du sort #1"),
            new ItemEffectTemplate(291, EffectType.SPECIAL, null, 0, "Augmente de #3 le nombre de lancer maximal par cible du sort #1"),
            new ItemEffectTemplate(292, EffectType.SPECIAL, null, 0, "Fixe à #3 le délai de relance du sort #1"),
            new ItemEffectTemplate(293, EffectType.SPECIAL, null, 0, "Augmente les dégâts de base du sort #1 de #3"),
            new ItemEffectTemplate(294, EffectType.SPECIAL, null, 0, "Diminue la portée du sort #1 de #3"),
            new ItemEffectTemplate(600, EffectType.USE, null, 0, "Téléporte au point de sauvegarde"),
            new ItemEffectTemplate(603, EffectType.USE, null, 0, "Apprend le métier #3"),
            new ItemEffectTemplate(604, EffectType.USE, null, 0, "Apprend le sort #3"),
            new ItemEffectTemplate(605, EffectType.USE, null, 0, "+#1{~1~2 à }#2 points d' XP"),
            new ItemEffectTemplate(606, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en sagesse"),
            new ItemEffectTemplate(607, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en force"),
            new ItemEffectTemplate(608, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en chance"),
            new ItemEffectTemplate(609, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en agilité"),
            new ItemEffectTemplate(610, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en vitalité"),
            new ItemEffectTemplate(611, EffectType.USE, null, 0, "+#1{~1~2 à }#2 en intelligence"),
            new ItemEffectTemplate(612, EffectType.USE, null, 0, "+#1{~1~2 à }#2 points de caractéristique"),
            new ItemEffectTemplate(613, EffectType.USE, null, 0, "+#1{~1~2 à }#2 points de sort"),
            new ItemEffectTemplate(614, EffectType.USE, null, 0, "+ #1 d'XP dans le métier #2"),
            new ItemEffectTemplate(615, EffectType.USE, null, 0, "Fait oublier le métier de #3"),
            new ItemEffectTemplate(616, EffectType.USE, null, 0, "Fait oublier un niveau du sort #3"),
            new ItemEffectTemplate(620, EffectType.USE, null, 0, "Consulter #3"),
            new ItemEffectTemplate(621, EffectType.USE, null, 0, "Invoque : #3 (grade #1)"),
            new ItemEffectTemplate(623, EffectType.SPECIAL, null, 0, "Invoque : #3"),
            new ItemEffectTemplate(654, EffectType.USE, null, 0, "null"),
            new ItemEffectTemplate(669, EffectType.SPECIAL, null, 0, "Incarnation de niveau #3"),
            new ItemEffectTemplate(700, EffectType.SPECIAL, null, 0, "Change l'élément de frappe"),
            new ItemEffectTemplate(702, EffectType.SPECIAL, null, 0, "+#1{~1~2 à }#2 point de durabilité"),
            new ItemEffectTemplate(705, EffectType.SPECIAL, null, 0, "#1% capture d'âme de puissance #3"),
            new ItemEffectTemplate(706, EffectType.SPECIAL, null, 0, "#1% de proba de capturer une monture"),
            new ItemEffectTemplate(710, EffectType.SPECIAL, null, 0, "Coût supplémentaire"),
            new ItemEffectTemplate(717, EffectType.SPECIAL, null, 0, "#1 : #3"),
            new ItemEffectTemplate(795, EffectType.SPECIAL, null, 0, "Arme de chasse"),
            new ItemEffectTemplate(800, EffectType.SPECIAL, null, 0, "Points de vie : #3"),
            new ItemEffectTemplate(805, EffectType.SPECIAL, null, 0, "Reçu le : #1"),
            new ItemEffectTemplate(806, EffectType.SPECIAL, null, 0, "Corpulence : #1"),
            new ItemEffectTemplate(807, EffectType.SPECIAL, null, 0, "Dernier repas : #1"),
            new ItemEffectTemplate(808, EffectType.SPECIAL, null, 0, "A mangé le : #1"),
            new ItemEffectTemplate(810, EffectType.SPECIAL, null, 0, "Taille : #3 poces"),
            new ItemEffectTemplate(811, EffectType.SPECIAL, null, 0, "Tour(s) restant(s) : #3"),
            new ItemEffectTemplate(812, EffectType.SPECIAL, null, 0, "Résistance : #2 / #3"),
            new ItemEffectTemplate(814, EffectType.SPECIAL, null, 0, "#1"),
            new ItemEffectTemplate(930, EffectType.SPECIAL, null, 0, "Augmente la sérénité, diminue l'agressivité"),
            new ItemEffectTemplate(931, EffectType.SPECIAL, null, 0, "Augmente l'agressivité, diminue la sérénité"),
            new ItemEffectTemplate(932, EffectType.SPECIAL, null, 0, "Augmente l'endurance"),
            new ItemEffectTemplate(933, EffectType.SPECIAL, null, 0, "Diminue l'endurance"),
            new ItemEffectTemplate(934, EffectType.SPECIAL, null, 0, "Augmente l'amour"),
            new ItemEffectTemplate(935, EffectType.SPECIAL, null, 0, "Diminue l'amour"),
            new ItemEffectTemplate(936, EffectType.SPECIAL, null, 0, "Accelère la maturité"),
            new ItemEffectTemplate(937, EffectType.SPECIAL, null, 0, "Ralentit la maturité"),
            new ItemEffectTemplate(939, EffectType.SPECIAL, null, 0, "Augmente les capacités d'un familier #3"),
            new ItemEffectTemplate(940, EffectType.SPECIAL, null, 0, "Capacités accrues"),
            new ItemEffectTemplate(815, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(222, EffectType.SPECIAL, null, 0, "Qu'y a-t-il là dedans ?"),
            new ItemEffectTemplate(948, EffectType.SPECIAL, null, 0, "Objet pour enclos"),
            new ItemEffectTemplate(970, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(971, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(972, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(973, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(974, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(984, EffectType.SPECIAL, null, 0, "null"),
            new ItemEffectTemplate(985, EffectType.SPECIAL, null, 0, "Modifié par : #4"),
            new ItemEffectTemplate(995, EffectType.SPECIAL, null, 0, "Consulter la fiche de la monture"),
            new ItemEffectTemplate(996, EffectType.SPECIAL, null, 0, "Appartient à : #4"),
            new ItemEffectTemplate(997, EffectType.SPECIAL, null, 0, "Nom : #4"),
            new ItemEffectTemplate(998, EffectType.SPECIAL, null, 0, "Validité : #1j #2h #3m")
        );
    }

    /**
     * The effects data service
     */
    public static ItemEffectTemplates templates() {
        return new ItemEffectTemplates(all());
    }
}
