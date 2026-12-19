package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.Palette;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.function.Consumer;

/**
 * Bouton rond d'un menu en cercle, avec son prix dessous. Une fois choisi, il devient une encoche verte
 * à cliquer pour valider ; s'il n'est pas disponible, il reste grisé et ne se valide pas.
 */
final class OptionButton extends Group {
    /** Diamètre du bouton. */
    private static final float SIZE = 54f;
    /** Côté de l'image posée sur le bouton. */
    private static final float PICTURE_SIZE = 40f;
    /** Distance entre le centre du bouton et celui de l'étiquette de prix. */
    private static final float TAG_OFFSET = 30f;
    /** Teinte d'un choix indisponible. */
    private static final Color UNAVAILABLE = new Color(0.5f, 0.5f, 0.5f, 1f);

    /** Choix représenté. */
    private final MenuOption option;
    /** Bouton au repos. */
    private final Button button;
    /** Encoche verte de validation. */
    private final Button check;
    /** Image posée sur le bouton, ou {@code null}. */
    private final Image picture;
    /** Prix, ou {@code null}. */
    private final Label price;
    /** Vrai si le choix est présenté et attend d'être validé. */
    private boolean selected;

    /**
     * Crée le bouton d'un choix, centré sur sa position.
     *
     * @param skin     style de l'interface
     * @param option   choix représenté
     * @param onSelect prévenu quand ce choix est présenté
     */
    OptionButton(Skin skin, MenuOption option, Consumer<OptionButton> onSelect) {
        this.option = option;
        button = addButton(skin, option.style(), option.name(), () -> {
            onSelect.accept(this);
            option.preview().run();
        });
        check = addButton(skin, UiSkin.STYLE_CONFIRM, "Valider : " + option.name(), option.confirm());
        picture = option.picture() == null ? null : new Image(option.picture());
        if (picture != null) {
            picture.setScaling(Scaling.fit);
            picture.setBounds(-PICTURE_SIZE / 2f, -PICTURE_SIZE / 2f, PICTURE_SIZE, PICTURE_SIZE);
            picture.setTouchable(Touchable.disabled);
            addActor(picture);
        }
        price = option.price() == null ? null : addTag(skin, option.price());
        refresh();
    }

    /**
     * Ajoute un bouton rond centré.
     *
     * @param skin   style de l'interface
     * @param style  nom du style
     * @param name   nom du bouton
     * @param action action du clic
     * @return le bouton
     */
    private Button addButton(Skin skin, String style, String name, Runnable action) {
        Button added = Clicks.imageButton(skin, style, name, action);
        added.setBounds(-SIZE / 2f, -SIZE / 2f, SIZE, SIZE);
        addActor(added);
        return added;
    }

    /**
     * Ajoute l'étiquette de prix sous le bouton.
     *
     * @param skin style de l'interface
     * @param text prix
     * @return l'étiquette
     */
    private Label addTag(Skin skin, String text) {
        Label tag = new Label(text, skin, UiSkin.TEXT_PRICE);
        tag.setAlignment(Align.center);
        tag.pack();
        tag.setPosition(0, -TAG_OFFSET, Align.center);
        tag.setTouchable(Touchable.disabled);
        addActor(tag);
        return tag;
    }

    /**
     * Présente ce choix, ou revient au repos.
     *
     * @param selected vrai s'il attend d'être validé
     */
    void setSelected(boolean selected) {
        this.selected = selected;
        refresh();
    }

    /**
     * Suit la disponibilité du choix : l'or change pendant que le menu est ouvert.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        refresh();
    }

    /** Montre l'encoche si le choix peut être validé, sinon le bouton normal ou grisé. */
    private void refresh() {
        boolean available = option.available().getAsBoolean();
        boolean confirming = selected && available;
        check.setVisible(confirming);
        button.setVisible(!confirming);
        Color tint = available ? Color.WHITE : UNAVAILABLE;
        button.setColor(tint);
        if (picture != null) {
            picture.setVisible(!confirming);
            picture.setColor(tint);
        }
        if (price != null) price.setColor(available ? Palette.TITLE : Palette.REFUSED);
    }
}
