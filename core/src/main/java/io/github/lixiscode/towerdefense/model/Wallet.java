package io.github.lixiscode.towerdefense.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Argent du joueur, une réserve par monnaie. Un solde n'est jamais négatif ; s'il devait dépasser
 * la valeur maximale d'un {@code long}, il y reste bloqué au lieu de déborder.
 */
public class Wallet {
    /** Solde de chaque monnaie ; toutes les monnaies y figurent dès la création. */
    private final Map<Currency, Long> balances = new EnumMap<>(Currency.class);

    /** Crée un porte-monnaie vide : zéro dans chaque monnaie. */
    public Wallet() {
        for (Currency currency : Currency.values()) {
            balances.put(currency, 0L);
        }
    }

    /**
     * Donne le solde d'une monnaie.
     *
     * @param currency monnaie voulue
     * @return le solde, positif ou nul
     * @throws NullPointerException si la monnaie est {@code null}
     */
    public long get(Currency currency) {
        return balances.get(requireCurrency(currency));
    }

    /**
     * Ajoute un montant. Au-delà de la valeur maximale d'un {@code long}, le solde reste à ce maximum.
     *
     * @param currency monnaie à créditer
     * @param amount   montant positif ou nul
     * @throws IllegalArgumentException si le montant est négatif
     * @throws NullPointerException     si la monnaie est {@code null}
     */
    public void add(Currency currency, long amount) {
        requirePositive(amount);
        long balance = get(currency);
        balances.put(currency, amount > Long.MAX_VALUE - balance ? Long.MAX_VALUE : balance + amount);
    }

    /**
     * Débite un montant si le solde suffit.
     *
     * @param currency monnaie à débiter
     * @param amount   montant positif ou nul
     * @return vrai si le montant a été débité ; faux, sans rien changer, si le solde est insuffisant
     * @throws IllegalArgumentException si le montant est négatif
     * @throws NullPointerException     si la monnaie est {@code null}
     */
    public boolean spend(Currency currency, long amount) {
        requirePositive(amount);
        long balance = get(currency);
        if (balance < amount) return false;
        balances.put(currency, balance - amount);
        return true;
    }

    /**
     * Écrit un montant avec une espace tous les trois chiffres : 1250000 devient « 1 250 000 ».
     *
     * @param amount montant à écrire, négatif compris
     * @return le montant mis en forme
     */
    public static String format(long amount) {
        String digits = Long.toString(amount);
        // Le signe est mis à part : Math.abs(Long.MIN_VALUE) resterait négatif.
        boolean negative = digits.charAt(0) == '-';
        if (negative) digits = digits.substring(1);
        StringBuilder out = new StringBuilder(digits.length() + digits.length() / 3 + 1);
        if (negative) out.append('-');
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) out.append(' ');
            out.append(digits.charAt(i));
        }
        return out.toString();
    }

    /**
     * Vérifie qu'une monnaie est fournie.
     *
     * @param currency monnaie à vérifier
     * @return la même monnaie, pour enchaîner
     * @throws NullPointerException si elle est {@code null}
     */
    private static Currency requireCurrency(Currency currency) {
        return Objects.requireNonNull(currency, "Monnaie manquante");
    }

    /**
     * Refuse un montant négatif.
     *
     * @param amount montant à vérifier
     * @throws IllegalArgumentException s'il est négatif
     */
    private static void requirePositive(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Montant négatif : " + amount);
    }
}
