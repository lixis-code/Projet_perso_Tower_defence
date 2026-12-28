package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import io.github.lixiscode.towerdefense.ui.Stat;
import io.github.lixiscode.towerdefense.ui.StatLine;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.List;
import java.util.function.Supplier;

/**
 * Barre du bas : l'image de la sélection à gauche, son nom et ses statistiques à droite. Les
 * statistiques sont relues à chaque image. Cachée quand rien n'est choisi.
 */
public final class InfoBar extends Table {
    /** Hauteur de la barre, et côté de la case de l'image. */
    private static final float HEIGHT = 104f;
    /** Largeur de la case du nom et des statistiques. */
    private static final float TEXT_WIDTH = 630f;
    /** Côté de l'image. */
    private static final float PICTURE_SIZE = 76f;
    /** Durée d'affichage d'un message passager, en secondes. */
    private static final float FLASH_TIME = 2f;

    /** Image de la sélection. */
    private final Image picture = new Image();
    /** Nom de la sélection. */
    private final Label name;
    /** Statistiques de la sélection. */
    private final StatLine line;
    /** Phrase affichée à la place des statistiques. */
    private final Label sentence;
    /** Contenu choisi, ou {@code null}. */
    private Content current;
    /** Secondes restantes du message passager. */
    private float flashLeft;

    /**
     * Ce que la barre affiche.
     *
     * @param picture  image
     * @param name     nom
     * @param stats    donne les statistiques du moment
     * @param sentence phrase affichée à leur place, ou texte vide
     */
    private record Content(Drawable picture, String name, Supplier<List<Stat>> stats, String sentence) {}

    /**
     * Crée la barre, cachée.
     *
     * @param skin style de l'interface
     */
    public InfoBar(Skin skin) {
        name = new Label("", skin, UiSkin.TEXT_AMOUNT);
        sentence = new Label("", skin, UiSkin.TEXT_MUTED);
        line = new StatLine(skin, Align.center);
        picture.setScaling(Scaling.fit);
        Table frame = cell(skin);
        frame.add(picture).size(PICTURE_SIZE);
        Table words = cell(skin);
        words.add(name).expandX().row();
        words.stack(line, centered(sentence)).grow();
        add(frame).size(HEIGHT);
        add(words).size(TEXT_WIDTH, HEIGHT);
        setTouchable(Touchable.disabled);
        setVisible(false);
    }

    /**
     * Crée une case en fer.
     *
     * @param skin style de l'interface
     * @return la case, vide
     */
    private static Table cell(Skin skin) {
        Table cell = new Table();
        cell.setBackground(skin.getDrawable(UiSkin.DRAWABLE_PLAQUE));
        return cell;
    }

    /**
     * Centre un texte dans la place disponible.
     *
     * @param label texte
     * @return une table qui le contient
     */
    private static Table centered(Label label) {
        Table table = new Table();
        table.add(label);
        return table;
    }

    /** Vide et cache la barre. */
    public void clearInfo() {
        flashLeft = 0f;
        current = null;
        setVisible(false);
    }

    /**
     * Affiche une sélection et ses statistiques, tenues à jour.
     *
     * @param picture image
     * @param name    nom
     * @param stats   donne les statistiques du moment
     */
    public void show(Drawable picture, String name, Supplier<List<Stat>> stats) {
        choose(new Content(picture, name, stats, ""));
    }

    /**
     * Affiche une phrase d'explication.
     *
     * @param picture image de l'action
     * @param title   titre
     * @param text    phrase
     */
    public void show(Drawable picture, String title, String text) {
        choose(new Content(picture, title, List::of, text));
    }

    /**
     * Affiche une phrase qui laisse ensuite la place à la sélection.
     *
     * @param picture image de l'action
     * @param title   titre
     * @param text    phrase
     */
    public void flash(Drawable picture, String title, String text) {
        display(new Content(picture, title, List::of, text));
        flashLeft = FLASH_TIME;
    }

    /**
     * Change la sélection affichée.
     *
     * @param content nouveau contenu
     */
    private void choose(Content content) {
        current = content;
        flashLeft = 0f;
        display(content);
    }

    /**
     * Écrit un contenu dans la barre.
     *
     * @param content contenu
     */
    private void display(Content content) {
        picture.setDrawable(content.picture());
        name.setText(content.name());
        sentence.setText(content.sentence());
        line.show(content.stats().get());
        setVisible(true);
    }

    /**
     * Relit les statistiques, ou fait passer le temps du message passager.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        if (flashLeft > 0) {
            flashLeft -= delta;
            if (flashLeft > 0) return;
            if (current == null) clearInfo();
            else display(current);
        } else if (current != null) {
            line.show(current.stats().get());
        }
    }
}
