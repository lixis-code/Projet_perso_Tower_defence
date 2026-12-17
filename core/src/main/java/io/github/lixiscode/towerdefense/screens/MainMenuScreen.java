package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.model.Currency;
import io.github.lixiscode.towerdefense.model.Wallet;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/**
 * Menu principal : argent en haut à gauche, succès, paramètres et quitter en haut à droite,
 * boutique et défi en bas à gauche, amélioration, hall des héros et encyclopédie en bas à droite.
 * Le centre est libre, sans fond pour l'instant.
 */
public class MainMenuScreen extends BaseScreen {
    private static final float MARGIN = 24f;
    private static final float GAP = 12f;
    private static final float MENU_COLUMN_WIDTH = 100f;

    private final Label goldAmount;
    private final Label gemsAmount;

    public MainMenuScreen(Main game) {
        super(game);
        goldAmount = new Label("", skin, "amount");
        gemsAmount = new Label("", skin, "amount");

        Table root = new Table();
        root.setFillParent(true);
        root.pad(MARGIN);
        stage.addActor(root);

        Table top = new Table();
        top.add(currencyPanel("gold", goldAmount)).width(180f).padRight(GAP);
        top.add(currencyPanel("gems", gemsAmount)).width(142f);
        top.add().expandX();
        top.add(imageButton("bouton_succes", "Succès", () -> game.showPlaceholder("Succès"))).size(UiSkin.TOP_BUTTON_SIZE).padRight(GAP);
        top.add(imageButton("bouton_parametres", "Paramètres", () -> game.showPlaceholder("Paramètres"))).size(UiSkin.TOP_BUTTON_SIZE).padRight(GAP);
        top.add(imageButton("bouton_quitter", "Quitter", () -> Gdx.app.exit())).size(UiSkin.TOP_BUTTON_SIZE);
        root.add(top).growX().top();

        root.row();
        root.add().grow();

        Table bottom = new Table();
        // Colonnes de largeur égale, pour un écart régulier malgré des noms de longueurs différentes.
        bottom.defaults().minWidth(MENU_COLUMN_WIDTH).bottom();
        bottom.add(menuButton("bouton_boutique", "Boutique")).padRight(GAP);
        bottom.add(menuButton("bouton_defis", "Défi"));
        bottom.add().expandX();
        bottom.add(menuButton("bouton_ameliorations", "Amélioration")).padRight(GAP);
        bottom.add(menuButton("bouton_hall_heros", "Hall des héros")).padRight(GAP);
        bottom.add(menuButton("bouton_encyclopedie", "Encyclopédie"));
        root.row();
        root.add(bottom).growX().bottom();

        refreshWallet();
    }

    private void refreshWallet() {
        Wallet wallet = game.getWallet();
        goldAmount.setText(Wallet.format(wallet.get(Currency.GOLD)));
        gemsAmount.setText(Wallet.format(wallet.get(Currency.GEMS)));
    }

    private Table currencyPanel(String icon, Label amount) {
        Table panel = new Table();
        panel.setBackground(skin.getDrawable("plaque"));
        panel.add(new Image(skin.getDrawable(icon))).size(UiSkin.CURRENCY_ICON_SIZE).padRight(9f);
        amount.setAlignment(Align.right);
        panel.add(amount).growX();
        panel.setName(icon);
        return panel;
    }

    private Button imageButton(String style, String name, Runnable action) {
        Button button = new Button(skin, style);
        button.setName(name);
        onClick(button, action);
        return button;
    }

    /** Bouton rond avec son nom écrit dessous. */
    private Table menuButton(String style, String title) {
        Table column = new Table();
        column.add(imageButton(style, title, () -> game.showPlaceholder(title))).size(UiSkin.MENU_BUTTON_SIZE).row();
        column.add(new Label(title, skin, "caption")).padTop(3f);
        return column;
    }

    private static void onClick(Button button, Runnable action) {
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
    }
}
