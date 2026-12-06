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

package fr.quatrevieux.araknemu.game.condition;

import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parse the player conditions, using the Dofus syntax
 *
 * A condition is a list of terms separated by "&" (and) or "|" (or), "&" having the priority.
 * Parenthesis are not supported.
 * Each term is a two letters token, followed by an operator ("=", "!", ">" or "<") and a value.
 * For example "PL>9&QF=179" means "the player level is higher than 9, and the quest 179 is finished".
 *
 * An empty condition, "0" or "-1" are always satisfied.
 * A term with an unknown token is ignored (always satisfied), to keep the existing data working.
 */
public final class ConditionParser {
    private final Logger logger;
    private final Map<String, Factory> factories = new ConcurrentHashMap<>();

    public ConditionParser(Logger logger) {
        this.logger = logger;
    }

    /**
     * Register a condition token
     *
     * @param token The two letters token, like "PL"
     * @param factory Create the condition from the operator and the value
     */
    public ConditionParser register(String token, Factory factory) {
        factories.put(token, factory);

        return this;
    }

    /**
     * Parse a condition
     */
    public PlayerCondition parse(@Nullable String condition) {
        if (condition == null) {
            return PlayerCondition.TRUE;
        }

        final String value = condition.trim();

        if (value.isEmpty() || "0".equals(value) || "-1".equals(value)) {
            return PlayerCondition.TRUE;
        }

        final List<PlayerCondition> alternatives = new ArrayList<>();

        for (String alternative : value.split("\\|")) {
            final List<PlayerCondition> terms = new ArrayList<>();

            for (String term : alternative.split("&")) {
                final PlayerCondition parsed = term(term.trim(), condition);

                if (parsed != null) {
                    terms.add(parsed);
                }
            }

            alternatives.add(player -> terms.stream().allMatch(term -> term.check(player)));
        }

        return player -> alternatives.stream().anyMatch(alternative -> alternative.check(player));
    }

    private @Nullable PlayerCondition term(String term, String condition) {
        if (term.length() < 3) {
            return null;
        }

        final Factory factory = factories.get(term.substring(0, 2));

        if (factory == null) {
            logger.warn("Unsupported condition {} in \"{}\" : ignored", term, condition);
            return null;
        }

        try {
            return factory.create(term.charAt(2), term.substring(3).trim());
        } catch (RuntimeException e) {
            logger.warn("Invalid condition {} in \"{}\" : ignored", term, condition);
            return null;
        }
    }

    /**
     * Compare two numbers using the condition operator
     *
     * @param operator The operator : "=", "!", ">" or "<"
     * @param actual The value of the player
     * @param expected The value of the condition
     */
    public static boolean compare(char operator, long actual, long expected) {
        switch (operator) {
            case '=':
                return actual == expected;

            case '!':
                return actual != expected;

            case '>':
                return actual > expected;

            case '<':
                return actual < expected;

            default:
                throw new IllegalArgumentException("Invalid operator " + operator);
        }
    }

    /**
     * Apply a boolean condition with the "=" (true) or "!" (false) operator
     */
    public static boolean is(char operator, boolean value) {
        switch (operator) {
            case '=':
                return value;

            case '!':
                return !value;

            default:
                throw new IllegalArgumentException("Invalid operator " + operator);
        }
    }

    /**
     * Create a condition from a token operator and value
     */
    @FunctionalInterface
    public static interface Factory {
        /**
         * @param operator The operator : "=", "!", ">" or "<"
         * @param value The raw value
         *
         * @throws IllegalArgumentException When the operator or the value is not valid
         */
        public PlayerCondition create(char operator, String value);
    }
}
