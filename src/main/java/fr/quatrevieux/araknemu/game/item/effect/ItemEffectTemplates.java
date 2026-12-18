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

import fr.quatrevieux.araknemu.data.constant.Effect;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Data of the items effects known by the server, loaded from the ITEM_EFFECT table
 *
 * Only the effects of the {@link Effect} enum are kept: the other ones are known by the client only.
 * The data are loaded on the first use.
 */
public final class ItemEffectTemplates {
    private final Supplier<Collection<ItemEffectTemplate>> loader;
    private volatile @MonotonicNonNull Map<Effect, ItemEffectTemplate> templates;

    /**
     * @param loader Load the effects data, called once on the first use
     */
    public ItemEffectTemplates(Supplier<Collection<ItemEffectTemplate>> loader) {
        this.loader = loader;
    }

    public ItemEffectTemplates(Collection<ItemEffectTemplate> templates) {
        this(() -> templates);
    }

    /**
     * Get the effect data
     *
     * @return The data, or null if the effect is not in the ITEM_EFFECT table
     */
    public @Nullable ItemEffectTemplate get(Effect effect) {
        return templates().get(effect);
    }

    /**
     * Get how the effect is handled
     * An effect missing from the ITEM_EFFECT table is ignored ({@link EffectType#NONE})
     */
    public EffectType type(Effect effect) {
        final ItemEffectTemplate template = templates().get(effect);

        return template == null ? EffectType.NONE : template.type();
    }

    /**
     * Get the data of all the effects of the given type
     */
    public Collection<ItemEffectTemplate> byType(EffectType type) {
        return templates().values().stream().filter(template -> template.type() == type).collect(Collectors.toList());
    }

    /**
     * Get the effects of the enum missing from the ITEM_EFFECT table
     * Those effects are ignored: the database must be patched
     */
    public Set<Effect> missing() {
        final Set<Effect> missing = EnumSet.allOf(Effect.class);

        missing.remove(Effect.NONE);
        missing.removeAll(templates().keySet());

        return missing;
    }

    private Map<Effect, ItemEffectTemplate> templates() {
        Map<Effect, ItemEffectTemplate> templates = this.templates;

        if (templates != null) {
            return templates;
        }

        synchronized (this) {
            templates = this.templates;

            if (templates == null) {
                templates = new EnumMap<>(Effect.class);

                for (ItemEffectTemplate template : loader.get()) {
                    final Effect effect = Effect.byIdOrNull(template.id());

                    if (effect != null) {
                        templates.put(effect, template);
                    }
                }

                this.templates = templates;
            }

            return templates;
        }
    }
}
