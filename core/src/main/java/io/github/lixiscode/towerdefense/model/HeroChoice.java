package io.github.lixiscode.towerdefense.model;

import io.github.lixiscode.towerdefense.battle.HeroType;

/** Héros que le joueur emmène dans les niveaux : un seul à la fois, ou aucun. */
public final class HeroChoice {
    /** Héros sélectionné, ou {@code null}. */
    private HeroType selected;

    /**
     * Sélectionne un héros à la place du précédent, ou le désélectionne s'il l'est déjà.
     *
     * @param hero héros
     */
    public void toggle(HeroType hero) {
        selected = selected == hero ? null : hero;
    }

    /**
     * Donne le héros sélectionné.
     *
     * @return le héros, ou {@code null} si aucun ne l'est
     */
    public HeroType selected() {
        return selected;
    }
}
