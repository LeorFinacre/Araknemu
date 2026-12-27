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

package fr.quatrevieux.araknemu.game.conquest.attack;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.core.event.Listener;
import fr.quatrevieux.araknemu.core.network.util.DummyChannel;
import fr.quatrevieux.araknemu.data.constant.Alignment;
import fr.quatrevieux.araknemu.data.living.entity.conquest.ConquestVillageOwner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prisoner;
import fr.quatrevieux.araknemu.data.living.entity.conquest.Prism;
import fr.quatrevieux.araknemu.data.value.Position;
import fr.quatrevieux.araknemu.data.world.entity.conquest.ConquestVillage;
import fr.quatrevieux.araknemu.data.world.entity.environment.area.SubArea;
import fr.quatrevieux.araknemu.game.GameBaseCase;
import fr.quatrevieux.araknemu.game.conquest.ConquestService;
import fr.quatrevieux.araknemu.game.conquest.GamePrism;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttackFinished;
import fr.quatrevieux.araknemu.game.conquest.event.PrismAttacked;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;
import fr.quatrevieux.araknemu.game.exploration.area.AreaService;
import fr.quatrevieux.araknemu.game.exploration.area.ExplorationSubArea;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMap;
import fr.quatrevieux.araknemu.game.exploration.map.ExplorationMapService;
import fr.quatrevieux.araknemu.game.fight.Fight;
import fr.quatrevieux.araknemu.game.fight.fighter.monster.MonsterFighter;
import fr.quatrevieux.araknemu.game.fight.state.ActiveState;
import fr.quatrevieux.araknemu.game.fight.state.PlacementState;
import fr.quatrevieux.araknemu.game.fight.team.PrismTeam;
import fr.quatrevieux.araknemu.game.fight.team.SimpleTeam;
import fr.quatrevieux.araknemu.game.fight.type.PrismType;
import fr.quatrevieux.araknemu.game.player.GamePlayer;
import fr.quatrevieux.araknemu.game.player.experience.PlayerExperienceService;
import fr.quatrevieux.araknemu.network.game.GameSession;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackMessage;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismAttackers;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenders;
import fr.quatrevieux.araknemu.network.game.out.alignment.PrismDefenseInformation;
import fr.quatrevieux.araknemu.network.game.out.info.Error;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Base test case for the prism attacks
 *
 * A brakmarian prism is placed on the map 10340 of the subarea 449, next to the bontarian subarea 3
 * The bontarian attacker is on the same map. The brakmarian defender is on the map 10342 of the same subarea.
 */
public abstract class PrismAttackTestCase extends GameBaseCase {
    protected PrismAttackService service;
    protected ConquestService conquestService;
    protected ExplorationMapService mapService;
    protected ExplorationSubArea subArea;
    protected GamePrism prism;
    protected ExplorationPlayer attacker;
    protected ExplorationPlayer defender;
    protected List<Object> events;

    @Override
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();

        dataSet.pushExperience().pushAreas().pushPrismMonsters();
        dataSet.pushSubArea(new SubArea(1, 0, "Port de Madrestam", true, Alignment.NONE));
        dataSet.pushSubArea(new SubArea(3, 0, "Le champ des Ingalsses", true, Alignment.BONTARIAN));
        dataSet.pushSubArea(new SubArea(449, 45, "Cimetière", true, Alignment.NONE, new int[] {3, 454}));
        dataSet.pushSubArea(new SubArea(454, 46, "Plaines herbeuses", true, Alignment.NONE));
        dataSet.pushMaps().use(Prism.class, ConquestVillage.class, ConquestVillageOwner.class, Prisoner.class);

        setConfigValue("conquest.prism.attackPreparation", "0.1s");
        setConfigValue("conquest.prism.defendersPlacement", "0.1s");
        setConfigValue("conquest.prism.protection", "0");

        container.get(PlayerExperienceService.class).init(container.get(Logger.class));
        container.get(AreaService.class).preload(container.get(Logger.class));
        conquestService = container.get(ConquestService.class);
        conquestService.preload(container.get(Logger.class));
        service = container.get(PrismAttackService.class);
        mapService = container.get(ExplorationMapService.class);
        subArea = container.get(AreaService.class).get(449);

        events = new ArrayList<>();
        container.get(ListenerAggregate.class).add(new RecordEvent<PrismAttacked>(PrismAttacked.class) {});
        container.get(ListenerAggregate.class).add(new RecordEvent<PrismAttackFinished>(PrismAttackFinished.class) {});

        conquestService.place(subArea, Alignment.BRAKMARIAN, new Position(10340, 123), 1);
        prism = conquestService.gamePrism(subArea);

        attacker = explorationPlayer();
        attacker.player().properties().alignment().change(Alignment.BONTARIAN);
        attacker.player().properties().alignment().enablePvp();
        attacker.leave();
        attacker.changeMap(mapService.load(10340), 200);

        defender = makeOtherExplorationPlayer();
        defender.player().properties().alignment().change(Alignment.BRAKMARIAN);
        defender.leave();
        defender.changeMap(mapService.load(10342), 200);

        requestStack.clear();
    }

    protected static PrismTeam prismTeam(Fight fight) {
        return (PrismTeam) fight.teams().stream().filter(team -> team instanceof PrismTeam).findFirst().get();
    }

    protected SendingRequestStack stackOf(GamePlayer player) throws Exception {
        final Field field = GamePlayer.class.getDeclaredField("session");
        field.setAccessible(true);

        return new SendingRequestStack((DummyChannel) ((GameSession) field.get(player)).channel());
    }

    protected static void waitUntil(BooleanSupplier condition) throws InterruptedException {
        for (int i = 0; i < 100 && !condition.getAsBoolean(); ++i) {
            Thread.sleep(50);
        }

        assertTrue(condition.getAsBoolean(), "Condition not reached");
    }

    protected static void waitUntilActive(Fight fight) throws InterruptedException {
        waitUntil(() -> fight.state() instanceof ActiveState && fight.active() && fight.turnList().current().isPresent());
        Thread.sleep(100);
    }

    protected class RecordEvent<E> implements Listener<E> {
        private final Class<E> type;

        RecordEvent(Class<E> type) {
            this.type = type;
        }

        @Override
        public void on(E event) {
            events.add(event);
        }

        @Override
        public Class<E> event() {
            return type;
        }
    }
}
