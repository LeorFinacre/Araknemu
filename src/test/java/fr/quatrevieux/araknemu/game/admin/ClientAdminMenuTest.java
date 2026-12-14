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
 * Copyright (c) 2017-2020 Vincent Quatrevieux
 */

package fr.quatrevieux.araknemu.game.admin;

import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.admin.executor.argument.ArgumentsHydrator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Check that all the commands of the client admin menu (resources/client/menuadmin.xml) are valid Araknemu commands
 */
class ClientAdminMenuTest extends GameBaseCase {
    private AdminUser user;
    private CommandParser parser;
    private ArgumentsHydrator hydrator;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushMaps().pushSubAreas().pushAreas();
        user = container.get(AdminSessionService.class).user(gamePlayer(true));
        parser = container.get(CommandParser.class);
        hydrator = container.get(ArgumentsHydrator.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void allCommandsShouldBeValid() throws Exception {
        final List<String> commands = commands();
        final List<String> errors = new ArrayList<>();

        assertFalse(commands.isEmpty());

        for (String command : commands) {
            final String line = command
                .replace("%p", user.player().name())
                .replace("%n", user.player().name())
                .replace("%m", "10300")
                .replace("%c", "200")
            ;

            try {
                final CommandParser.Arguments arguments = parser.parse(user, line);
                final Command<Object> resolved = (Command<Object>) arguments.context().command(arguments.command());

                hydrator.hydrate(resolved, resolved.createArguments(), arguments);
            } catch (Exception e) {
                errors.add(line + " : " + e);
            }
        }

        assertEquals(List.of(), errors);
    }

    private List<String> commands() throws Exception {
        final NodeList items = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(new File("resources/client/menuadmin.xml"))
            .getElementsByTagName("item")
        ;

        final List<String> commands = new ArrayList<>();

        for (int i = 0; i < items.getLength(); ++i) {
            final Element item = (Element) items.item(i);

            if ("sendCommand".equals(item.getAttribute("type"))) {
                commands.add(item.getAttribute("command"));
            }
        }

        return commands;
    }
}
