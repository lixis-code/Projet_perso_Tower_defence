package io.github.lixiscode.towerdefense.battle;

import static io.github.lixiscode.towerdefense.battle.BattleFixture.CATALOG;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lixiscode.towerdefense.hud.StatSheet;
import io.github.lixiscode.towerdefense.ui.Stat;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Vérifie les statistiques affichées. Placé ici pour pouvoir blesser et affaiblir des combattants. */
class StatSheetTest {
    /** Un poste de garde ne montre que son temps de remplacement. */
    @Test
    void posteDeGarde() {
        List<Stat> stats = StatSheet.of(tower(TowerType.GUARD_POST));
        assertEquals(1, stats.size());
        assertEquals(UiSkin.ICON_RATE, stats.get(0).icon());
    }

    /** L'icône des dégâts et de la pénétration suit la nature de l'attaque. */
    @Test
    void natureDesDegats() {
        assertTrue(shows(StatSheet.of(tower(TowerType.MORTAR)), UiSkin.ICON_DAMAGE));
        assertTrue(shows(StatSheet.of(tower(TowerType.MORTAR)), UiSkin.ICON_BROKEN_ARMOR));
        List<Stat> mage = StatSheet.of(tower(TowerType.BLACK_MAGE));
        assertTrue(shows(mage, UiSkin.ICON_MAGIC_DAMAGE));
        assertFalse(shows(mage, UiSkin.ICON_DAMAGE));
    }

    /** Les valeurs d'un monstre suivent son état, et chaque effet donne sa durée restante. */
    @Test
    void monstreEnTempsReel() {
        Monster orc = new Monster(CATALOG.monsters().get(MonsterType.ORC), 0);
        assertFalse(shows(StatSheet.of(orc), UiSkin.ICON_DURABILITY), "statistique à 0");
        orc.hurt(10);
        orc.weaken(new Weakness(30, 5, 0, 2));
        orc.updateWeakness(0.5f);
        List<Stat> stats = StatSheet.of(orc);
        int health = Math.round(orc.maxHealth());
        assertTrue(stats.contains(new Stat(UiSkin.ICON_LIVES, (health - 10) + " / " + health)));
        assertTrue(stats.contains(new Stat(UiSkin.ICON_ARMOR, Math.round(orc.stats().armor() - 5) + " %")));
        assertTrue(stats.contains(new Stat(UiSkin.ICON_SLOW, "-30 % – 1,5 s")));
        assertTrue(stats.contains(new Stat(UiSkin.ICON_BROKEN_ARMOR, "-5 % – 1,5 s")));
        assertFalse(shows(stats, UiSkin.ICON_BROKEN_RESISTANCE), "effet nul");
    }

    /**
     * Donne le dernier niveau d'une tour.
     *
     * @param type type de tour
     * @return ses statistiques
     */
    private static TowerStats tower(TowerType type) {
        return CATALOG.towers().get(type).levels().get(2);
    }

    /**
     * Indique si une icône est affichée.
     *
     * @param stats statistiques affichées
     * @param icon  icône cherchée
     * @return vrai si elle y est
     */
    private static boolean shows(List<Stat> stats, String icon) {
        return stats.stream().anyMatch(stat -> stat.icon().equals(icon));
    }
}
