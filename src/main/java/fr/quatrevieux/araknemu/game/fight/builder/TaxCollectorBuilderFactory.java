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

package fr.quatrevieux.araknemu.game.fight.builder;

import fr.arakne.utils.value.helper.RandomUtil;
import fr.quatrevieux.araknemu.game.fight.FightService;
import fr.quatrevieux.araknemu.game.fight.fighter.FighterFactory;
import fr.quatrevieux.araknemu.game.fight.type.TaxCollectorType;
import fr.quatrevieux.araknemu.game.spell.SpellService;

/**
 * Factory for {@link TaxCollectorBuilder}
 */
public final class TaxCollectorBuilderFactory implements FightBuilderFactory<TaxCollectorBuilder> {
    private final FighterFactory fighterFactory;
    private final SpellService spellService;
    private final RandomUtil random;
    private final TaxCollectorType type;

    public TaxCollectorBuilderFactory(FighterFactory fighterFactory, SpellService spellService, TaxCollectorType type) {
        this.fighterFactory = fighterFactory;
        this.spellService = spellService;
        this.random = new RandomUtil();
        this.type = type;
    }

    @Override
    public Class<TaxCollectorBuilder> type() {
        return TaxCollectorBuilder.class;
    }

    @Override
    public TaxCollectorBuilder create(FightService service) {
        return new TaxCollectorBuilder(service, fighterFactory, spellService, random, type);
    }
}
