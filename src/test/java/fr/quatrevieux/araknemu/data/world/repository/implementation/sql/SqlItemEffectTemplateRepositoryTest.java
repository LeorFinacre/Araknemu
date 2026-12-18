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

package fr.quatrevieux.araknemu.data.world.repository.implementation.sql;

import fr.quatrevieux.araknemu.core.dbal.executor.ConnectionPoolExecutor;
import fr.quatrevieux.araknemu.core.dbal.repository.EntityNotFoundException;
import fr.quatrevieux.araknemu.data.constant.Characteristic;
import fr.quatrevieux.araknemu.data.constant.EffectType;
import fr.quatrevieux.araknemu.data.world.entity.item.ItemEffectTemplate;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlItemEffectTemplateRepositoryTest extends GameBaseCase {
    private SqlItemEffectTemplateRepository repository;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        repository = new SqlItemEffectTemplateRepository(
            new ConnectionPoolExecutor(app.database().get("game"))
        );
    }

    @Test
    void getNotFound() {
        assertThrows(EntityNotFoundException.class, () -> repository.get(effect(404)));
    }

    @Test
    void getCharacteristic() {
        ItemEffectTemplate template = repository.get(effect(157));

        assertEquals(157, template.id());
        assertEquals(EffectType.CHARACTERISTIC, template.type());
        assertEquals(Characteristic.STRENGTH, template.characteristic());
        assertEquals(-1, template.multiplier());
        assertEquals("-#1{~1~2 à -}#2 en force", template.description());
    }

    @Test
    void getOther() {
        ItemEffectTemplate template = repository.get(effect(800));

        assertEquals(EffectType.SPECIAL, template.type());
        assertNull(template.characteristic());
        assertEquals(0, template.multiplier());
    }

    @Test
    void has() {
        assertTrue(repository.has(effect(111)));
        assertFalse(repository.has(effect(404)));
    }

    @Test
    void load() {
        assertEquals(179, repository.load().size());
    }

    private static ItemEffectTemplate effect(int id) {
        return new ItemEffectTemplate(id, EffectType.NONE, null, 0, "");
    }
}
