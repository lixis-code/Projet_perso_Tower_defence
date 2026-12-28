package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.view.MapViewport;

/** Zone transparente qui couvre la carte et confie chaque clic aux tours ou aux combattants. */
public final class MapClicks extends Actor {
    /** Partie en cours. */
    private final Battle battle;
    /** Commandes des tours. */
    private final TowerControls towers;
    /** Commandes des combattants. */
    private final FighterControls fighters;

    /**
     * Crée la zone.
     *
     * @param battle   partie en cours
     * @param viewport vue sur la carte, à déplacer quand on la fait glisser
     * @param towers   commandes des tours
     * @param fighters commandes des combattants
     */
    public MapClicks(Battle battle, MapViewport viewport, TowerControls towers, FighterControls fighters) {
        this.battle = battle;
        this.towers = towers;
        this.fighters = fighters;
        setSize(LevelMap.WIDTH, LevelMap.HEIGHT);
        addListener(new MapTouch(viewport) {
            @Override
            protected void tapped(float x, float y) {
                click(x, y);
            }
        });
    }

    /**
     * Traite un clic : placer les gardes, choisir le héros, ouvrir une tour, sinon s'adresser aux combattants.
     *
     * @param x abscisse
     * @param y ordonnée
     */
    private void click(float x, float y) {
        if (battle.isOver() || towers.rallyAt(x, y)) return;
        if (fighters.isHeroAt(x, y)) {
            towers.close();
            fighters.toggleHero();
        } else if (towers.isSpotAt(x, y)) {
            fighters.deselect();
            towers.openAt(x, y);
        } else {
            towers.close();
            fighters.click(x, y);
        }
    }
}
