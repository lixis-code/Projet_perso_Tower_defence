package io.github.lixiscode.towerdefense.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WalletTest {

    @Test
    void startsEmpty() {
        Wallet wallet = new Wallet();
        for (Currency currency : Currency.values()) {
            assertEquals(0, wallet.get(currency));
        }
    }

    @Test
    void currenciesAreSeparate() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GOLD, 100);
        assertEquals(100, wallet.get(Currency.GOLD));
        assertEquals(0, wallet.get(Currency.GEMS));
    }

    @Test
    void spendDebitsWhenEnough() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GOLD, 100);
        assertTrue(wallet.spend(Currency.GOLD, 100));
        assertEquals(0, wallet.get(Currency.GOLD));
    }

    @Test
    void spendRefusesWithoutChangingWhenShort() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GEMS, 5);
        assertFalse(wallet.spend(Currency.GEMS, 6));
        assertEquals(5, wallet.get(Currency.GEMS));
    }

    @Test
    void negativeAmountsAreRejected() {
        Wallet wallet = new Wallet();
        assertThrows(IllegalArgumentException.class, () -> wallet.add(Currency.GOLD, -1));
        assertThrows(IllegalArgumentException.class, () -> wallet.spend(Currency.GOLD, -1));
    }

    @Test
    void formatGroupsThousands() {
        assertEquals("0", Wallet.format(0));
        assertEquals("999", Wallet.format(999));
        assertEquals("1 000", Wallet.format(1000));
        assertEquals("12 450", Wallet.format(12450));
        assertEquals("1 250 000", Wallet.format(1_250_000));
        assertEquals("-1 000", Wallet.format(-1000));
    }
}
