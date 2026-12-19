package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.battle.Projectile;
import io.github.lixiscode.towerdefense.battle.TowerType;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import io.github.lixiscode.towerdefense.ui.Sprite;

/** Projectile à l'écran : tourné dans le sens du vol, sauf le boulet dont le reflet ne doit pas tourner. */
final class ProjectileView extends Actor {
    /** Images par seconde d'un sort. */
    private static final float SPELL_RATE = 12f;

    /** Réduction d'une flèche, pour rester à l'échelle des archers. */
    private static final float ARROW_SCALE = 0.6f;

    /** Projectile affiché. */
    private final Projectile projectile;
    /** Image ou planche du projectile. */
    private final Sprite sprite;
    /** Temps écoulé, pour l'animation des sorts. */
    private float time;

    /**
     * Affiche un projectile.
     *
     * @param projectile projectile
     * @param images     images du niveau
     */
    ProjectileView(Projectile projectile, LevelImages images) {
        this.projectile = projectile;
        this.sprite = switch (projectile.source()) {
            case ARCHER, GUARD_POST -> images.sprite("projectiles/fleche");
            case MORTAR -> images.sprite("projectiles/boulet");
            case BLACK_MAGE -> images.sheet("projectiles/sort_noir_anim", Frames.COUNT, 1);
            case WHITE_MAGE -> images.sheet("projectiles/sort_blanc_anim", Frames.COUNT, 1);
        };
    }

    /**
     * Fait passer le temps et disparaît à l'arrivée du projectile.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        time += delta;
        if (projectile.hasLanded()) remove();
    }

    /**
     * Dessine le projectile.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(Color.WHITE);
        float angle = projectile.source() == TowerType.MORTAR ? 0f : projectile.angle();
        int column = sprite.columns() == 1 ? 0 : Frames.loop(time * SPELL_RATE);
        float scale = projectile.source() == TowerType.ARCHER ? ARROW_SCALE : 1f;
        sprite.drawRotated(batch, column, projectile.x(), projectile.y(), angle, scale);
    }
}
