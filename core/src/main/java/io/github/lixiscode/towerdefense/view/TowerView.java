package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.battle.Tower;
import io.github.lixiscode.towerdefense.battle.TowerType;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import io.github.lixiscode.towerdefense.ui.Sprite;

/** Tour à l'écran : le bâtiment de son niveau, ses tireurs animés, puis le parapet qui passe devant eux. */
final class TowerView extends Actor {
    /** Images par seconde des tireurs qui attendent. */
    private static final float IDLE_RATE = 5f;

    /** Tour affichée. */
    private final Tower tower;
    /** Images du niveau. */
    private final LevelImages images;
    /** Temps écoulé, pour l'attente des tireurs. */
    private float time;

    /**
     * Affiche une tour.
     *
     * @param tower  tour
     * @param images images du niveau
     */
    TowerView(Tower tower, LevelImages images) {
        this.tower = tower;
        this.images = images;
        setPosition(tower.position().x(), tower.position().y());
    }

    /**
     * Fait passer le temps et disparaît quand la tour est vendue.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        time += delta;
        if (tower.isSold()) remove();
    }

    /**
     * Dessine la tour et ses occupants.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(Color.WHITE);
        TowerType type = tower.model().type();
        String path = imagePath(type, tower.level());
        float attack = tower.attack().progress();
        if (type == TowerType.MORTAR && attack >= 0) {
            images.sheet(path + "_tir", Frames.COUNT, 1).draw(batch, 0, Frames.once(attack), getX(), getY(), false);
            return;
        }
        images.sprite(path).draw(batch, getX(), getY(), 1f);
        String crew = crewPath(type);
        if (crew == null) return;
        drawCrew(batch, images.sheet(crew, Frames.COUNT, Frames.ATTACK_ROW + 1), attack);
        images.sprite(path + "_avant").draw(batch, getX(), getY(), 1f);
    }

    /**
     * Dessine les tireurs à leur place.
     *
     * @param batch  pinceau
     * @param sheet  planche du tireur
     * @param attack avancement du tir, négatif en attente
     */
    private void drawCrew(Batch batch, Sprite sheet, float attack) {
        int row = attack >= 0 ? Frames.ATTACK_ROW : Frames.MOVE_ROW;
        int column = attack >= 0 ? Frames.once(attack) : Frames.loop(time * IDLE_RATE);
        for (Point place : tower.stats().crew()) {
            sheet.draw(batch, row, column, getX() + place.x(), getY() + place.y(), tower.facesLeft());
        }
    }

    /**
     * Donne l'image d'un bâtiment.
     *
     * @param type  type de tour
     * @param level niveau, à partir de 1
     * @return le chemin de l'image
     */
    static String imagePath(TowerType type, int level) {
        return "tours/" + type.id() + "_n" + level;
    }

    /**
     * Donne la planche des tireurs d'un type de tour.
     *
     * @param type type de tour
     * @return le chemin de la planche, ou {@code null} si la tour n'a pas de tireur visible
     */
    private static String crewPath(TowerType type) {
        return switch (type) {
            case ARCHER -> "unites/archer_anim";
            case BLACK_MAGE -> "unites/mage_noir_anim";
            case WHITE_MAGE -> "unites/mage_blanc_anim";
            case MORTAR, GUARD_POST -> null;
        };
    }
}
