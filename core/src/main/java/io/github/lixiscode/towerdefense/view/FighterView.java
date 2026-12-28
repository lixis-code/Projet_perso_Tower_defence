package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.battle.Defender;
import io.github.lixiscode.towerdefense.battle.Fighter;
import io.github.lixiscode.towerdefense.battle.Guard;
import io.github.lixiscode.towerdefense.battle.Hero;
import io.github.lixiscode.towerdefense.battle.HeroAction;
import io.github.lixiscode.towerdefense.battle.Monster;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import io.github.lixiscode.towerdefense.ui.Sprite;

/** Monstre, garde ou héros à l'écran : animation de son action du moment et barre de vie s'il est blessé. */
final class FighterView extends Actor {
    /** Durée de la chute, en secondes ; le corps s'efface ensuite. */
    private static final float FALL_TIME = 0.6f;
    /** Moment où le corps commence à s'effacer, en secondes après la mort. */
    private static final float FADE_START = 1f;
    /** Images par seconde d'un monstre volant qui fait du surplace. */
    private static final float HOVER_RATE = 8f;
    /** Images par seconde de la capacité ultime d'un héros : un peu plus de deux tours par seconde. */
    private static final float SPIN_RATE = 14f;
    /** Largeur de la barre de vie. */
    private static final float BAR_WIDTH = 26f;
    /** Hauteur de la barre de vie. */
    private static final float BAR_HEIGHT = 4f;
    /** Fond de la barre de vie. */
    private static final Color BAR_BACK = Color.valueOf("2b1f1a");
    /** Couleur de la barre d'un garde ou d'un héros. */
    private static final Color DEFENDER_BAR = Color.valueOf("7ed957");
    /** Couleur de la barre d'un monstre. */
    private static final Color MONSTER_BAR = Color.valueOf("d9443a");
    /** Teinte d'un monstre affaibli. */
    private static final Color WEAKENED = new Color(0.62f, 0.82f, 1f, 1f);
    /** Teinte d'un défenseur à la durabilité augmentée. */
    private static final Color PROTECTED = new Color(1f, 0.9f, 0.55f, 1f);
    /** Espace ajouté à la hauteur du corps dans un portrait. */
    private static final float PORTRAIT_SPACE = 6f;

    /** Combattant affiché. */
    private final Fighter fighter;
    /** Images du niveau. */
    private final LevelImages images;
    /** Temps écoulé, pour le surplace. */
    private float time;

    /**
     * Affiche un combattant.
     *
     * @param fighter combattant
     * @param images  images du niveau
     */
    FighterView(Fighter fighter, LevelImages images) {
        this.fighter = fighter;
        this.images = images;
        setPosition(fighter.x(), fighter.y());
    }

    /**
     * Suit le combattant et disparaît avec lui.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        time += delta;
        setPosition(fighter.x(), fighter.y());
        if (fighter.isGone()) remove();
    }

    /**
     * Dessine l'image de l'action en cours, puis la barre de vie.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        Sprite sheet = sheet(fighter, images);
        float fade = (Fighter.CORPSE_TIME - fighter.deathAge()) / (Fighter.CORPSE_TIME - FADE_START);
        Color tint = tint();
        batch.setColor(tint.r, tint.g, tint.b, Math.max(0f, Math.min(1f, fade)));
        float attack = fighter.attack().progress();
        if (!fighter.isAlive()) drawFrame(batch, sheet, Frames.DEATH_ROW, Frames.once(fighter.deathAge() / FALL_TIME));
        else if (heroAction() == HeroAction.SKILL) drawFrame(batch, sheet, Frames.SKILL_ROW, Frames.once(((Hero) fighter).skillProgress()));
        else if (heroAction() == HeroAction.ULTIMATE) drawFrame(batch, sheet, Frames.ULTIMATE_ROW, Frames.loop(time * SPIN_RATE));
        else if (attack >= 0) drawFrame(batch, sheet, Frames.ATTACK_ROW, Frames.once(attack));
        else if (isFlying()) drawFrame(batch, sheet, Frames.MOVE_ROW, Frames.loop(time * HOVER_RATE));
        else if (fighter.isMoving()) drawFrame(batch, sheet, Frames.MOVE_ROW, Frames.loop(fighter.walked() / fighter.stride()));
        else drawFrame(batch, sheet, Frames.ATTACK_ROW, 0);
        batch.setColor(Color.WHITE);
        if (fighter.isAlive() && fighter.healthRatio() < 1f) drawHealthBar(batch);
    }

    /**
     * Dessine une image de la planche, tournée du côté où regarde le combattant.
     *
     * @param batch  pinceau
     * @param sheet  planche
     * @param row    ligne
     * @param column colonne
     */
    private void drawFrame(Batch batch, Sprite sheet, int row, int column) {
        sheet.draw(batch, row, column, getX(), getY(), fighter.facesLeft());
    }

    /**
     * Dessine la barre de vie au-dessus de la tête.
     *
     * @param batch pinceau
     */
    private void drawHealthBar(Batch batch) {
        TextureRegion pixel = images.pixel();
        float x = getX() - BAR_WIDTH / 2f, y = getY() + fighter.height() + 4f;
        batch.setColor(BAR_BACK);
        batch.draw(pixel, x - 1, y - 1, BAR_WIDTH + 2, BAR_HEIGHT + 2);
        batch.setColor(fighter instanceof Defender ? DEFENDER_BAR : MONSTER_BAR);
        batch.draw(pixel, x, y, BAR_WIDTH * fighter.healthRatio(), BAR_HEIGHT);
        batch.setColor(Color.WHITE);
    }

    /**
     * Donne l'image d'un combattant au repos, cadrée sur son corps.
     *
     * @param fighter combattant
     * @param images  images du niveau
     * @return l'image
     */
    static TextureRegion portrait(Fighter fighter, LevelImages images) {
        return sheet(fighter, images).portrait(Frames.ATTACK_ROW, 0, fighter.height() + PORTRAIT_SPACE);
    }

    /**
     * Donne la planche d'animation d'un combattant.
     *
     * @param fighter combattant
     * @param images  images du niveau
     * @return la planche
     */
    private static Sprite sheet(Fighter fighter, LevelImages images) {
        int rows = fighter instanceof Hero ? Frames.ULTIMATE_ROW + 1 : Frames.DEATH_ROW + 1;
        return images.sheet(sheetPath(fighter), Frames.COUNT, rows);
    }

    /**
     * Donne le chemin de la planche d'un combattant ; celle d'un garde suit le niveau de son poste.
     *
     * @param fighter combattant
     * @return le chemin de la planche
     */
    private static String sheetPath(Fighter fighter) {
        if (fighter instanceof Guard guard) return "unites/garde_n" + guard.level() + "_anim";
        if (fighter instanceof Hero hero) return "heros/" + hero.model().type().id() + "_anim";
        return "monstres/" + ((Monster) fighter).stats().type().id() + "_anim";
    }

    /**
     * Indique si le combattant vole.
     *
     * @return vrai pour un monstre volant
     */
    private boolean isFlying() {
        return fighter instanceof Monster monster && monster.stats().flying();
    }

    /**
     * Donne la teinte qui signale un effet en cours.
     *
     * @return bleu pour un monstre affaibli, or pour un défenseur protégé, sinon blanc
     */
    private Color tint() {
        if (!fighter.isAlive()) return Color.WHITE;
        if (fighter instanceof Monster monster && monster.isWeakened()) return WEAKENED;
        if (fighter instanceof Defender defender && defender.isProtected()) return PROTECTED;
        return Color.WHITE;
    }

    /**
     * Donne le pouvoir en cours.
     *
     * @return le pouvoir, ou {@link HeroAction#NONE} si le combattant n'est pas un héros
     */
    private HeroAction heroAction() {
        return fighter instanceof Hero hero ? hero.action() : HeroAction.NONE;
    }
}
