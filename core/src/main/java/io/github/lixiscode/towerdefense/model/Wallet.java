package io.github.lixiscode.towerdefense.model;

import java.util.EnumMap;
import java.util.Map;

/** Argent du joueur, une réserve par monnaie. Un solde n'est jamais négatif. */
public class Wallet {
    private final Map<Currency, Long> balances = new EnumMap<>(Currency.class);

    public Wallet() {
        for (Currency currency : Currency.values()) {
            balances.put(currency, 0L);
        }
    }

    public long get(Currency currency) {
        return balances.get(currency);
    }

    public void add(Currency currency, long amount) {
        if (amount < 0) throw new IllegalArgumentException("Montant négatif : " + amount);
        balances.put(currency, Math.addExact(get(currency), amount));
    }

    /** Débite si le solde suffit. Renvoie false sans rien changer sinon. */
    public boolean spend(Currency currency, long amount) {
        if (amount < 0) throw new IllegalArgumentException("Montant négatif : " + amount);
        long balance = get(currency);
        if (balance < amount) return false;
        balances.put(currency, balance - amount);
        return true;
    }

    /** Écrit un montant avec un espace tous les trois chiffres : 1250000 devient "1 250 000". */
    public static String format(long amount) {
        String digits = Long.toString(Math.abs(amount));
        StringBuilder out = new StringBuilder(digits.length() + digits.length() / 3 + 1);
        if (amount < 0) out.append('-');
        for (int i = 0; i < digits.length(); i++) {
            if (i > 0 && (digits.length() - i) % 3 == 0) out.append(' ');
            out.append(digits.charAt(i));
        }
        return out.toString();
    }
}
