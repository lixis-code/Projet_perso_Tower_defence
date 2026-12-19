package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.lixiscode.towerdefense.battle.Attack;
import io.github.lixiscode.towerdefense.battle.GuardStats;
import io.github.lixiscode.towerdefense.battle.TowerStats;
import io.github.lixiscode.towerdefense.battle.Weakness;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.Locale;

/** Barre du bas qui décrit la tour ou l'action choisie. Cachée quand rien n'est choisi. */
public final class InfoBar extends Table {
    /** Côté des icônes de statistiques. */
    private static final float ICON_SIZE = 24f;

    /** Style de l'interface. */
    private final Skin skin;

    /**
     * Crée la barre, cachée.
     *
     * @param skin style de l'interface
     */
    public InfoBar(Skin skin) {
        this.skin = skin;
        setBackground(skin.getDrawable(UiSkin.DRAWABLE_PANEL));
        setTouchable(Touchable.disabled);
        setVisible(false);
    }

    /** Cache la barre. */
    public void clearInfo() {
        setVisible(false);
    }

    /**
     * Affiche un titre et une phrase.
     *
     * @param title titre
     * @param text  phrase d'explication
     */
    public void show(String title, String text) {
        clearChildren();
        add(new Label(title, skin, UiSkin.TEXT_AMOUNT)).padRight(18f);
        add(new Label(text, skin, UiSkin.TEXT_MUTED));
        setVisible(true);
    }

    /**
     * Affiche une tour : titre, phrase, puis statistiques.
     *
     * @param title titre
     * @param text  rôle de la tour
     * @param stats statistiques du niveau décrit
     */
    public void show(String title, String text, TowerStats stats) {
        show(title, text);
        row();
        Table line = new Table();
        if (stats.attack() != null) addAttack(line, stats);
        else addGuards(line, stats);
        add(line).colspan(2).left().padTop(4f);
    }

    /**
     * Écrit les statistiques d'une tour qui tire.
     *
     * @param line  ligne à remplir
     * @param stats statistiques
     */
    private void addAttack(Table line, TowerStats stats) {
        Attack attack = stats.attack();
        int shots = stats.crew().size();
        addStat(line, UiSkin.ICON_DAMAGE, (shots > 1 ? shots + " x " : "") + number(attack.damage()) + " " + attack.type().id());
        if (attack.penetration() > 0) addStat(line, UiSkin.ICON_ARMOR, "perce " + number(attack.penetration()));
        addStat(line, UiSkin.ICON_RATE, number(stats.attackSpeed()) + " / s");
        addStat(line, UiSkin.ICON_RANGE, number(stats.range()));
        Weakness weakness = attack.weakness();
        if (weakness == null) return;
        addText(line, "ralentit de " + number(weakness.slow()) + " %, protections -" + number(weakness.armor())
            + " pendant " + number(weakness.duration()) + " s");
    }

    /**
     * Écrit les statistiques d'un poste de garde.
     *
     * @param line  ligne à remplir
     * @param stats statistiques
     */
    private void addGuards(Table line, TowerStats stats) {
        GuardStats guard = stats.guard();
        addText(line, guard.count() + " gardes");
        addStat(line, UiSkin.ICON_LIVES, number(guard.health()));
        addStat(line, UiSkin.ICON_DAMAGE, number(guard.damage()));
        addStat(line, UiSkin.ICON_ARMOR, number(guard.armor()) + " %");
        addStat(line, UiSkin.ICON_RATE, "retour en " + number(1f / stats.attackSpeed()) + " s");
        addStat(line, UiSkin.ICON_RANGE, number(stats.range()));
    }

    /**
     * Ajoute une icône et sa valeur.
     *
     * @param line ligne à remplir
     * @param icon nom de l'icône dans le skin
     * @param text valeur
     */
    private void addStat(Table line, String icon, String text) {
        line.add(new Image(skin.getDrawable(icon))).size(ICON_SIZE).padRight(5f);
        addText(line, text);
    }

    /**
     * Ajoute un texte à la ligne de statistiques.
     *
     * @param line ligne à remplir
     * @param text texte
     */
    private void addText(Table line, String text) {
        line.add(new Label(text, skin, UiSkin.TEXT_DEFAULT)).padRight(18f);
    }

    /**
     * Écrit un nombre court : « 12 », « 1,2 », ou « 0,35 » en dessous de 1.
     *
     * @param value nombre
     * @return le texte
     */
    private static String number(float value) {
        if (Math.abs(value - Math.round(value)) < 0.05f) return String.valueOf(Math.round(value));
        return String.format(Locale.FRANCE, value < 1 ? "%.2f" : "%.1f", value);
    }
}
