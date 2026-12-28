package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import io.github.lixiscode.towerdefense.battle.BattleListener;
import io.github.lixiscode.towerdefense.battle.Fighter;
import io.github.lixiscode.towerdefense.battle.Guard;
import io.github.lixiscode.towerdefense.battle.Hero;
import io.github.lixiscode.towerdefense.battle.Monster;
import io.github.lixiscode.towerdefense.battle.Projectile;
import io.github.lixiscode.towerdefense.battle.Tower;
import io.github.lixiscode.towerdefense.battle.TowerType;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.Placement;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import java.util.Comparator;

/**
 * Tout ce qui tient debout sur la carte, dessiné du plus loin au plus proche, puis les projectiles et
 * les explosions par-dessus. Se tient à jour en écoutant la partie, sans jamais la modifier.
 */
public final class BattleView extends Group implements BattleListener {
    /** Ordre de dessin : le haut de la carte d'abord. */
    private static final Comparator<Actor> FAR_TO_NEAR = (a, b) -> Float.compare(b.getY(), a.getY());

    /** Images du niveau. */
    private final LevelImages images;
    /** Traces au sol, sous ce qui tient debout. */
    private final Group ground = new Group();
    /** Décors, tours et combattants. */
    private final Group standing = new Group();
    /** Projectiles et explosions. */
    private final Group sky = new Group();

    /**
     * Prépare l'affichage et pose les décors du niveau.
     *
     * @param map    carte du niveau
     * @param images images du niveau
     */
    public BattleView(LevelMap map, LevelImages images) {
        this.images = images;
        setTouchable(Touchable.disabled);
        for (Group layer : new Group[] {this, ground, standing, sky}) layer.setTransform(false);
        addActor(ground);
        addActor(standing);
        addActor(sky);
        for (Placement item : map.decor()) {
            standing.addActor(new StillView(images.sprite(item.image()), item.position(), 1f));
        }
        for (Placement flag : map.flags()) {
            standing.addActor(new StillView(images.sprite(flag.image()), flag.position(), map.flagScale()));
        }
    }

    /**
     * Met à jour les éléments, puis les range du plus loin au plus proche.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        standing.getChildren().sort(FAR_TO_NEAR);
    }

    /**
     * Donne l'image réduite d'une tour, pour un bouton ou la barre de description.
     *
     * @param type  type de tour
     * @param level niveau, à partir de 1
     * @return l'image de la tour
     */
    public TextureRegion thumbnail(TowerType type, int level) {
        return images.thumbnail(TowerView.imagePath(type, level));
    }

    /**
     * Donne l'image d'un combattant, pour la barre de description.
     *
     * @param fighter combattant
     * @return son image au repos
     */
    public TextureRegion portrait(Fighter fighter) {
        return FighterView.portrait(fighter, images);
    }

    @Override
    public void towerBuilt(Tower tower) {
        standing.addActor(new TowerView(tower, images));
    }

    @Override
    public void monsterArrived(Monster monster) {
        standing.addActor(new FighterView(monster, images));
    }

    @Override
    public void guardDeployed(Guard guard) {
        standing.addActor(new FighterView(guard, images));
    }

    @Override
    public void heroArrived(Hero hero) {
        standing.addActor(new FighterView(hero, images));
    }

    @Override
    public void heroStruck(float x, float y, float radius) {
        ground.addActor(new ExplosionView("effets/impact_heros_anim", x, y, radius, images));
    }

    @Override
    public void projectileLaunched(Projectile projectile) {
        sky.addActor(new ProjectileView(projectile, images));
    }

    @Override
    public void exploded(float x, float y, float radius) {
        sky.addActor(new ExplosionView("effets/explosion_mortier_anim", x, y, radius, images));
    }
}
