package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.model.Currency;
import io.github.lixiscode.towerdefense.model.Wallet;
import io.github.lixiscode.towerdefense.ui.LevelFlag;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.EnumMap;
import java.util.Map;

/**
 * Menu principal : argent en haut à gauche, succès, paramètres et quitter en haut à droite,
 * boutique et défi en bas à gauche, amélioration, hall des héros et encyclopédie en bas à droite.
 * Au centre, le drapeau d'un niveau d'essai ; le fond est une carte du monde sur parchemin, provisoire.
 */
public class MainMenuScreen extends BaseScreen {
    /** Marge entre les bords de l'écran et les éléments, en unités d'interface. */
    private static final float MARGIN = 24f;
    /** Écart entre deux éléments voisins. */
    private static final float GAP = 12f;
    /** Largeur minimale d'une colonne du bas, pour un écart régulier malgré des noms de longueurs différentes. */
    private static final float MENU_COLUMN_WIDTH = 100f;
    /** Largeur du compteur d'or, plus large car l'or atteint de plus grands montants. */
    private static final float GOLD_PANEL_WIDTH = 180f;
    /** Largeur du compteur de gemmes. */
    private static final float GEMS_PANEL_WIDTH = 142f;

    /** Montant affiché pour chaque monnaie. */
    private final Map<Currency, Label> amounts = new EnumMap<>(Currency.class);

    /**
     * Construit le menu principal.
     *
     * @param game jeu auquel appartient l'écran
     */
    public MainMenuScreen(Main game) {
        super(game);
        addBackground();
        Table root = createRoot();
        root.pad(MARGIN);
        root.add(topBar()).growX().top();
        root.row();
        root.add(levelPreview()).grow();
        root.row();
        root.add(bottomBar()).growX().bottom();
        refreshWallet();
    }

    /**
     * Pose la carte du monde en fond : elle garde ses proportions et couvre tout l'écran, quitte à
     * rogner les bords. Sans image, le menu garde le fond uni.
     */
    private void addBackground() {
        if (!skin.has(UiSkin.DRAWABLE_MENU_BACKGROUND, Drawable.class)) return;
        Image background = new Image(skin.getDrawable(UiSkin.DRAWABLE_MENU_BACKGROUND), Scaling.fill);
        background.setFillParent(true);
        stage.addActor(background);
    }

    /**
     * Construit la barre du haut : compteurs d'argent à gauche, boutons ronds à droite.
     *
     * @return la barre
     */
    private Table topBar() {
        Table top = new Table();
        top.add(currencyPanel(Currency.GOLD, UiSkin.DRAWABLE_GOLD)).width(GOLD_PANEL_WIDTH).padRight(GAP);
        top.add(currencyPanel(Currency.GEMS, UiSkin.DRAWABLE_GEMS)).width(GEMS_PANEL_WIDTH);
        top.add().expandX();
        addTopButton(top, "bouton_succes", "Succès", () -> game.showPlaceholder("Succès")).padRight(GAP);
        addTopButton(top, "bouton_parametres", "Paramètres", () -> game.showPlaceholder("Paramètres")).padRight(GAP);
        addTopButton(top, "bouton_quitter", "Quitter", () -> Gdx.app.exit());
        return top;
    }

    /**
     * Pose au centre le drapeau d'un premier niveau pas encore gagné, pour juger l'image.
     * Provisoire : il ira sur la carte quand les niveaux existeront.
     *
     * @return le drapeau
     */
    private LevelFlag levelPreview() {
        return levelFlag(1, false, 0);
    }

    /**
     * Crée le drapeau d'un niveau ; le clic ouvre pour l'instant un écran d'attente.
     *
     * @param number numéro du niveau
     * @param won    vrai si le niveau est gagné
     * @param stars  étoiles obtenues
     * @return le drapeau
     */
    private LevelFlag levelFlag(int number, boolean won, int stars) {
        LevelFlag flag = new LevelFlag(skin, number, won, stars);
        String title = "Niveau " + number;
        onClick(flag.banner(), () -> game.showPlaceholder(title));
        return flag;
    }

    /**
     * Construit la barre du bas : boutique et défi à gauche, les trois sections de progression à droite.
     *
     * @return la barre
     */
    private Table bottomBar() {
        Table bottom = new Table();
        bottom.defaults().minWidth(MENU_COLUMN_WIDTH).bottom();
        bottom.add(menuButton("bouton_boutique", "Boutique")).padRight(GAP);
        bottom.add(menuButton("bouton_defis", "Défi"));
        bottom.add().expandX();
        bottom.add(menuButton("bouton_ameliorations", "Amélioration")).padRight(GAP);
        bottom.add(menuButton("bouton_hall_heros", "Hall des héros")).padRight(GAP);
        bottom.add(menuButton("bouton_encyclopedie", "Encyclopédie"));
        return bottom;
    }

    /** Met les compteurs à jour avec le contenu du porte-monnaie. */
    private void refreshWallet() {
        Wallet wallet = game.getWallet();
        for (Map.Entry<Currency, Label> entry : amounts.entrySet()) {
            entry.getValue().setText(Wallet.format(wallet.get(entry.getKey())));
        }
    }

    /**
     * Construit le compteur d'une monnaie : icône à gauche, montant aligné à droite, sur une plaque de fer.
     *
     * @param currency monnaie affichée
     * @param icon     nom de son icône dans le skin
     * @return le compteur
     */
    private Table currencyPanel(Currency currency, String icon) {
        Label amount = new Label("", skin, UiSkin.TEXT_AMOUNT);
        amount.setAlignment(Align.right);
        amounts.put(currency, amount);

        Table panel = new Table();
        panel.setBackground(skin.getDrawable(UiSkin.DRAWABLE_PLAQUE));
        panel.add(new Image(skin.getDrawable(icon))).size(UiSkin.CURRENCY_ICON_SIZE).padRight(9f);
        panel.add(amount).growX();
        panel.setName(icon);
        return panel;
    }

    /**
     * Ajoute un bouton rond à la barre du haut, à la taille des boutons du haut.
     *
     * @param top    barre du haut
     * @param style  nom du style du bouton dans le skin
     * @param name   nom du bouton, pour le journal et les tests
     * @param action action du clic
     * @return la cellule du bouton, pour régler ses marges
     */
    private Cell<Button> addTopButton(Table top, String style, String name, Runnable action) {
        return top.add(imageButton(style, name, action)).size(UiSkin.TOP_BUTTON_SIZE);
    }

    /**
     * Crée un bouton fait d'une seule image.
     *
     * @param style  nom du style du bouton dans le skin
     * @param name   nom du bouton, pour le journal et les tests
     * @param action action du clic
     * @return le bouton
     */
    private Button imageButton(String style, String name, Runnable action) {
        Button button = new Button(skin, style);
        button.setName(name);
        onClick(button, action);
        return button;
    }

    /**
     * Crée un bouton rond du bas avec son nom écrit dessous ; il ouvre la section du même nom.
     *
     * @param style nom du style du bouton dans le skin
     * @param title nom de la section, écrit sous le bouton
     * @return la colonne bouton et nom
     */
    private Table menuButton(String style, String title) {
        Table column = new Table();
        column.add(imageButton(style, title, () -> game.showPlaceholder(title))).size(UiSkin.MENU_BUTTON_SIZE).row();
        column.add(new Label(title, skin, UiSkin.TEXT_CAPTION)).padTop(3f);
        return column;
    }
}
