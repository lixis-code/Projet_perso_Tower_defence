package io.github.lixiscode.towerdefense.battle;

/** État d'une partie. */
public enum Phase {
    /** Aucune vague lancée : le joueur prépare sa défense. */
    PREPARING,
    /** Les vagues sont en cours. */
    FIGHTING,
    /** Toutes les vagues sont vaincues. */
    WON,
    /** Plus aucune vie. */
    LOST
}
