package io.github.lixiscode.towerdefense.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests du porte-monnaie : soldes, débits, limites et mise en forme des montants. */
class WalletTest {

    /** Un porte-monnaie neuf est vide dans chaque monnaie. */
    @Test
    void startsEmpty() {
        Wallet wallet = new Wallet();
        for (Currency currency : Currency.values()) {
            assertEquals(0, wallet.get(currency));
        }
    }

    /** Créditer une monnaie ne touche pas les autres. */
    @Test
    void currenciesAreSeparate() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GOLD, 100);
        assertEquals(100, wallet.get(Currency.GOLD));
        assertEquals(0, wallet.get(Currency.GEMS));
    }

    /** Un débit couvert par le solde est accepté. */
    @Test
    void spendDebitsWhenEnough() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GOLD, 100);
        assertTrue(wallet.spend(Currency.GOLD, 100));
        assertEquals(0, wallet.get(Currency.GOLD));
    }

    /** Un débit trop grand est refusé sans changer le solde. */
    @Test
    void spendRefusesWithoutChangingWhenShort() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GEMS, 5);
        assertFalse(wallet.spend(Currency.GEMS, 6));
        assertEquals(5, wallet.get(Currency.GEMS));
    }

    /** Les montants négatifs sont refusés. */
    @Test
    void negativeAmountsAreRejected() {
        Wallet wallet = new Wallet();
        assertThrows(IllegalArgumentException.class, () -> wallet.add(Currency.GOLD, -1));
        assertThrows(IllegalArgumentException.class, () -> wallet.spend(Currency.GOLD, -1));
    }

    /** Un solde au maximum y reste au lieu de déborder. */
    @Test
    void addSaturatesInsteadOfOverflowing() {
        Wallet wallet = new Wallet();
        wallet.add(Currency.GOLD, Long.MAX_VALUE);
        wallet.add(Currency.GOLD, 10);
        assertEquals(Long.MAX_VALUE, wallet.get(Currency.GOLD));
    }

    /** Une monnaie absente est refusée. */
    @Test
    void nullCurrencyIsRejected() {
        Wallet wallet = new Wallet();
        assertThrows(NullPointerException.class, () -> wallet.get(null));
        assertThrows(NullPointerException.class, () -> wallet.add(null, 1));
    }

    /** Les montants sont groupés par trois chiffres, signe et extrêmes compris. */
    @Test
    void formatGroupsThousands() {
        assertEquals("0", Wallet.format(0));
        assertEquals("999", Wallet.format(999));
        assertEquals("1 000", Wallet.format(1000));
        assertEquals("12 450", Wallet.format(12450));
        assertEquals("1 250 000", Wallet.format(1_250_000));
        assertEquals("-1 000", Wallet.format(-1000));
        assertEquals("-9 223 372 036 854 775 808", Wallet.format(Long.MIN_VALUE));
    }
}
