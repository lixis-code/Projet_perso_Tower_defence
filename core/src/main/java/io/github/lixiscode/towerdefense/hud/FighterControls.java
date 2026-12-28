package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Fighter;
import io.github.lixiscode.towerdefense.battle.Hero;
import io.github.lixiscode.towerdefense.battle.Monster;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.List;
import java.util.function.Function;

/**
 * Sélection d'un monstre, d'un garde ou du héros sur la carte, et déplacement de ce dernier. C'est aussi
 * le disque affiché aux pieds du combattant sélectionné, à poser entre le sol et ce qui tient debout.
 */
public final class FighterControls extends Image {
    /** Bas de la zone cliquable, sous les pieds. */
    private static final float BOTTOM = 8f;
    /** Demi-largeur de la zone cliquable et rayon du disque, par rapport à la hauteur du corps. */
    private static final float WIDTH_RATIO = 0.45f;
    /** Demi-largeur minimale, pour que les petits monstres restent faciles à toucher au doigt. */
    private static final float MIN_HALF_WIDTH = 18f;
    /** Hauteur du disque par rapport à sa largeur, pour qu'il paraisse posé au sol. */
    private static final float DISC_FLATNESS = 0.55f;
    /** Espace entre le corps et le bord du disque. */
    private static final float DISC_MARGIN = 6f;
    /** Variation du rayon pendant la pulsation. */
    private static final float PULSE = 3f;
    /** Vitesse de la pulsation. */
    private static final float PULSE_RATE = 5f;
    /** Teinte du disque d'un allié. */
    private static final Color ALLY_COLOR = Color.valueOf("4aa8ff");
    /** Teinte du disque d'un monstre. */
    private static final Color MONSTER_COLOR = Color.valueOf("ff5a4a");
    /** Nom affiché des gardes. */
    private static final String GUARD_NAME = "Garde";

    /** Style de l'interface. */
    private final Skin skin;
    /** Partie pilotée. */
    private final Battle battle;
    /** Barre de description. */
    private final InfoBar info;
    /** Donne l'image d'un combattant. */
    private final Function<Fighter, TextureRegion> portraits;
    /** Combattant sélectionné, ou {@code null}. */
    private Fighter selected;
    /** Temps écoulé, pour la pulsation. */
    private float time;

    /**
     * Crée les commandes, sans sélection.
     *
     * @param skin      style de l'interface
     * @param battle    partie à piloter, avec ou sans héros
     * @param info      barre de description
     * @param portraits donne l'image d'un combattant
     * @param disc      disque blanc à teinter
     */
    public FighterControls(Skin skin, Battle battle, InfoBar info, Function<Fighter, TextureRegion> portraits,
                           TextureRegion disc) {
        super(disc);
        this.skin = skin;
        this.battle = battle;
        this.info = info;
        this.portraits = portraits;
        setTouchable(Touchable.disabled);
        setVisible(false);
    }

    /**
     * Suit le combattant sélectionné et l'oublie s'il meurt ou quitte la carte.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        if (selected == null) return;
        if (!isPresent(selected)) {
            deselect();
            return;
        }
        time += delta;
        float radius = halfWidth(selected) + DISC_MARGIN + PULSE * MathUtils.sin(time * PULSE_RATE);
        float height = radius * DISC_FLATNESS;
        setBounds(selected.x() - radius, selected.y() - height, radius * 2, height * 2);
    }

    /**
     * Sélectionne un combattant et le décrit, ou le désélectionne s'il l'est déjà.
     *
     * @param fighter combattant ; sans effet s'il est mort ou parti
     */
    private void toggle(Fighter fighter) {
        boolean wasSelected = selected == fighter;
        deselect();
        if (wasSelected || !isPresent(fighter) || battle.isOver()) return;
        selected = fighter;
        setColor(fighter instanceof Monster ? MONSTER_COLOR : ALLY_COLOR);
        setVisible(true);
        act(0);
        info.show(picture(fighter), name(fighter), () -> StatSheet.of(fighter));
    }

    /** Sélectionne le héros, ou le désélectionne s'il l'est déjà. Sans effet s'il est absent ou mort. */
    public void toggleHero() {
        if (battle.hero() != null) toggle(battle.hero());
    }

    /**
     * Désélectionne le combattant et vide la barre.
     *
     * @return vrai s'il y en avait un
     */
    public boolean deselect() {
        if (selected == null) return false;
        selected = null;
        setVisible(false);
        info.clearInfo();
        return true;
    }

    /**
     * Indique si le héros est sélectionné.
     *
     * @return vrai si le prochain clic sur la carte le déplace
     */
    public boolean isHeroSelected() {
        return selected != null && selected == battle.hero();
    }

    /**
     * Indique si un point est sur le héros.
     *
     * @param x abscisse
     * @param y ordonnée
     * @return vrai s'il est en vie et sous ce point
     */
    boolean isHeroAt(float x, float y) {
        return battle.hero() != null && isAt(battle.hero(), x, y);
    }

    /**
     * Traite un clic hors du héros et des tours : déplace le héros s'il est sélectionné (il le reste, pour
     * enchaîner les ordres), sinon sélectionne le monstre ou le garde cliqué.
     *
     * @param x abscisse
     * @param y ordonnée
     */
    void click(float x, float y) {
        if (isHeroSelected()) {
            battle.sendHero(x, y);
            return;
        }
        Fighter clicked = nearest(battle.monsters(), x, y, nearest(battle.guards(), x, y, null));
        if (clicked == null) deselect();
        else toggle(clicked);
    }

    /**
     * Cherche sous un point le combattant au premier plan.
     *
     * @param fighters combattants à essayer
     * @param x        abscisse
     * @param y        ordonnée
     * @param best     combattant déjà trouvé, ou {@code null}
     * @return celui du premier plan, ou {@code null}
     */
    private static Fighter nearest(List<? extends Fighter> fighters, float x, float y, Fighter best) {
        for (Fighter fighter : fighters) {
            if (isAt(fighter, x, y) && (best == null || fighter.y() < best.y())) best = fighter;
        }
        return best;
    }

    /**
     * Indique si un point est sur un combattant.
     *
     * @param fighter combattant
     * @param x       abscisse
     * @param y       ordonnée
     * @return vrai s'il est présent et sous ce point
     */
    private static boolean isAt(Fighter fighter, float x, float y) {
        return isPresent(fighter) && Math.abs(x - fighter.x()) <= halfWidth(fighter)
            && y >= fighter.y() - BOTTOM && y <= fighter.y() + fighter.height();
    }

    /**
     * Donne la demi-largeur cliquable d'un combattant.
     *
     * @param fighter combattant
     * @return la demi-largeur, en unités
     */
    private static float halfWidth(Fighter fighter) {
        return Math.max(MIN_HALF_WIDTH, fighter.height() * WIDTH_RATIO);
    }

    /**
     * Indique si un combattant est vivant et sur la carte.
     *
     * @param fighter combattant
     * @return vrai s'il peut être sélectionné
     */
    private static boolean isPresent(Fighter fighter) {
        return fighter.isAlive() && !fighter.isGone();
    }

    /**
     * Donne l'image affichée dans la barre.
     *
     * @param fighter combattant
     * @return le portrait du héros, ou l'image de l'unité
     */
    private Drawable picture(Fighter fighter) {
        if (fighter instanceof Hero hero) return skin.getDrawable(UiSkin.portrait(hero.model().type()));
        return new TextureRegionDrawable(portraits.apply(fighter));
    }

    /**
     * Donne le nom affiché d'un combattant.
     *
     * @param fighter combattant
     * @return le nom
     */
    private static String name(Fighter fighter) {
        if (fighter instanceof Hero hero) return hero.model().name();
        return fighter instanceof Monster monster ? monster.stats().name() : GUARD_NAME;
    }
}
