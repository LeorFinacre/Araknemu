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

package fr.quatrevieux.araknemu.data.living.transformer;

import fr.quatrevieux.araknemu.data.living.entity.account.AccountSettings;
import fr.quatrevieux.araknemu.data.transformer.TransformerException;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountSettingsTransformerTest {
    private final AccountSettingsTransformer transformer = new AccountSettingsTransformer();

    @Test
    void serialize() {
        assertNull(transformer.serialize(null));
        assertEquals("{}", transformer.serialize(new AccountSettings()));
        assertEquals("{\"notifyOnConnect\":false}", transformer.serialize(new AccountSettings(Collections.singletonMap("notifyOnConnect", false))));
    }

    @Test
    void unserialize() {
        assertTrue(transformer.unserialize(null).values().isEmpty());
        assertTrue(transformer.unserialize("").values().isEmpty());
        assertTrue(transformer.unserialize("{}").values().isEmpty());
        assertFalse(transformer.unserialize("{\"notifyOnConnect\":false}").getBoolean("notifyOnConnect", true));
    }

    @Test
    void unserializeInvalidJson() {
        assertThrows(TransformerException.class, () -> transformer.unserialize("{invalid"));
        assertThrows(TransformerException.class, () -> transformer.unserialize("[1, 2]"));
    }
}
