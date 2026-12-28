package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.battle.Catalog;
import io.github.lixiscode.towerdefense.battle.DefenderStats;
import io.github.lixiscode.towerdefense.battle.HeroStats;
import io.github.lixiscode.towerdefense.battle.HeroType;
import io.github.lixiscode.towerdefense.battle.SkillStats;
import io.github.lixiscode.towerdefense.battle.UltimateStats;
import io.github.lixiscode.towerdefense.hud.StatSheet;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.Numbers;
import io.github.lixiscode.towerdefense.ui.StatLine;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.EnumMap;
import java.util.Map;

/** Hall des héros : présente chaque héros et permet d'en choisir un pour les niveaux. */
public class HeroHallScreen extends BaseScreen {
    /** Marge entre les bords de l'écran et les éléments. */
    private static final float MARGIN = 24f;
    /** Côté du portrait. */
    private static final float PORTRAIT_SIZE = 230f;
    /** Côté des icônes de pouvoir. */
    private static final float POWER_SIZE = 72f;
    /** Largeur des textes, au-delà de laquelle ils passent à la ligne. */
    private static final float TEXT_WIDTH = 640f;
    /** Écart entre deux parties d'une fiche. */
    private static final float GAP = 18f;

    /** Bouton de sélection de chaque héros. */
    private final Map<HeroType, TextButton> buttons = new EnumMap<>(HeroType.class);

    /**
     * Ouvre le hall.
     *
     * @param game jeu auquel appartient l'écran
     * @throws RuntimeException si les statistiques des héros manquent ou sont incorrectes
     */
    public HeroHallScreen(Main game) {
        this(game, Catalog.load());
    }

    /**
     * Construit l'écran à partir de statistiques déjà lues, avant toute ressource graphique.
     *
     * @param game    jeu auquel appartient l'écran
     * @param catalog statistiques
     */
    private HeroHallScreen(Main game, Catalog catalog) {
        super(game);
        Table root = createRoot();
        root.pad(MARGIN);
        root.add().size(UiSkin.TOP_BUTTON_SIZE);
        root.add(new Label("Hall des héros", skin, UiSkin.TEXT_TITLE)).expandX();
        root.add(Clicks.imageButton(skin, UiSkin.STYLE_BACK, "Retour", this::onBack)).size(UiSkin.TOP_BUTTON_SIZE).row();
        Table cards = new Table();
        for (HeroStats hero : catalog.heroes().values()) cards.add(card(hero)).pad(GAP);
        root.add(cards).colspan(3).expandY();
        refreshButtons();
    }

    /**
     * Construit la fiche d'un héros : portrait et bouton à gauche, texte, statistiques et pouvoirs à droite.
     *
     * @param hero héros
     * @return la fiche
     */
    private Table card(HeroStats hero) {
        Table card = new Table();
        card.setBackground(skin.getDrawable(UiSkin.DRAWABLE_PANEL));
        card.pad(MARGIN);
        Table left = new Table();
        left.add(new Image(skin.getDrawable(UiSkin.portrait(hero.type())), Scaling.fit)).size(PORTRAIT_SIZE).row();
        left.add(selectButton(hero.type())).size(PORTRAIT_SIZE, 60f).padTop(GAP);
        card.add(left).top().padRight(MARGIN * 1.5f);
        Table right = new Table();
        right.defaults().left();
        right.add(new Label(hero.name(), skin, UiSkin.TEXT_TITLE)).row();
        right.add(new Label(hero.title(), skin, UiSkin.TEXT_CAPTION)).row();
        right.add(text(hero.description(), UiSkin.TEXT_MUTED)).width(TEXT_WIDTH).padTop(6f).row();
        right.add(stats(hero.unit())).width(TEXT_WIDTH).padTop(GAP).row();
        SkillStats skill = hero.skill();
        right.add(power(UiSkin.skillIcon(hero.type()), "Compétence : " + skill.name(), skill.description() + " "
            + Numbers.brief(skill.damage()) + " dégâts bruts, et exécute les ennemis touchés sous "
            + Numbers.brief(skill.execute()) + " % de vie. Recharge : " + Numbers.brief(skill.cooldown()) + " s."))
            .padTop(GAP).row();
        UltimateStats ultimate = hero.ultimate();
        right.add(power(UiSkin.ultimateIcon(hero.type()), "Ultime : " + ultimate.name(), ultimate.description() + " "
            + Numbers.brief(ultimate.damage()) + " dégâts et " + Numbers.brief(ultimate.regeneration())
            + " % de vie rendue par seconde pendant " + Numbers.brief(ultimate.duration()) + " s. +"
            + Numbers.brief(ultimate.durability()) + " % de durabilité pendant " + Numbers.brief(ultimate.durabilityTime())
            + " s, aussi pour les gardes proches. Se charge en infligeant " + Numbers.brief(ultimate.charge()) + " dégâts."))
            .padTop(GAP);
        card.add(right).top();
        return card;
    }

    /**
     * Écrit les statistiques de combat.
     *
     * @param unit statistiques
     * @return la ligne
     */
    private StatLine stats(DefenderStats unit) {
        StatLine line = new StatLine(skin, Align.left);
        line.show(StatSheet.of(unit));
        return line;
    }

    /**
     * Construit la ligne d'un pouvoir : icône, nom et effet.
     *
     * @param icon        nom de l'icône dans le skin
     * @param name        nom du pouvoir
     * @param description effet
     * @return la ligne
     */
    private Table power(String icon, String name, String description) {
        Table line = new Table();
        line.add(new Image(skin.getDrawable(icon), Scaling.fit)).size(POWER_SIZE).padRight(GAP);
        Table words = new Table();
        words.add(new Label(name, skin, UiSkin.TEXT_CAPTION)).left().row();
        words.add(text(description, UiSkin.TEXT_MUTED)).width(TEXT_WIDTH - POWER_SIZE - GAP);
        line.add(words);
        return line;
    }

    /**
     * Crée un texte qui passe à la ligne.
     *
     * @param words texte
     * @param style nom du style
     * @return le texte
     */
    private Label text(String words, String style) {
        Label label = new Label(words, skin, style);
        label.setWrap(true);
        return label;
    }

    /**
     * Crée le bouton qui sélectionne ou désélectionne un héros.
     *
     * @param hero héros
     * @return le bouton
     */
    private TextButton selectButton(HeroType hero) {
        TextButton button = new TextButton("", skin);
        button.setName("Sélection : " + hero.id());
        Clicks.onClick(button, () -> {
            game.getHeroChoice().toggle(hero);
            refreshButtons();
        });
        buttons.put(hero, button);
        return button;
    }

    /** Écrit sur chaque bouton ce que fera le prochain clic : un seul héros peut être sélectionné. */
    private void refreshButtons() {
        buttons.forEach((hero, button) ->
            button.setText(hero == game.getHeroChoice().selected() ? "Désélectionner" : "Sélectionner"));
    }

    /** Revient au menu principal. */
    @Override
    protected void onBack() {
        game.showMainMenu();
    }
}
