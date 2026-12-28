package io.github.lixiscode.towerdefense.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.lixiscode.towerdefense.battle.HeroType;
import org.junit.jupiter.api.Test;

/** Vérifie le choix du héros. */
class HeroChoiceTest {
    /** Aucun héros au départ ; un clic sélectionne, le suivant désélectionne. */
    @Test
    void selectionneEtDeselectionne() {
        HeroChoice choice = new HeroChoice();
        assertNull(choice.selected());
        choice.toggle(HeroType.GAREN);
        assertEquals(HeroType.GAREN, choice.selected());
        choice.toggle(HeroType.GAREN);
        assertNull(choice.selected());
    }
}
