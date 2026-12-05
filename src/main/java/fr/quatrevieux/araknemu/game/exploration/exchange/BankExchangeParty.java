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

package fr.quatrevieux.araknemu.game.exploration.exchange;

import fr.quatrevieux.araknemu.core.event.ListenerAggregate;
import fr.quatrevieux.araknemu.game.account.bank.Bank;
import fr.quatrevieux.araknemu.game.account.bank.BankEntry;
import fr.quatrevieux.araknemu.game.exploration.ExplorationPlayer;

/**
 * Exchange party for store items into the bank
 */
public final class BankExchangeParty extends AbstractStorageExchangeParty<BankEntry> {
    private final Bank bank;

    public BankExchangeParty(ExplorationPlayer player, Bank bank) {
        super(player, bank);

        this.bank = bank;
    }

    @Override
    protected ListenerAggregate dispatcher() {
        return bank.dispatcher();
    }

    @Override
    protected void close() {
        bank.save();
    }
}
