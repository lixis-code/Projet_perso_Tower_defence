package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.Objects;

/**
 * Drapeau d'un niveau sur la carte du monde : les étoiles obtenues au-dessus (seulement si le niveau
 * est gagné), la bannière cliquable, et le numéro du niveau dessous.
 * <p>
 * Rouge tant que le niveau n'est pas gagné, aux couleurs du royaume une fois gagné.
 */
public class LevelFlag extends Table {
    /** Nombre d'étoiles qu'un niveau peut rapporter. */
    public static final int MAX_STARS = 3;
    /** Côté de la bannière, en unités d'interface (dessinée en 96, affichée un peu plus petite). */
    private static final float FLAG_SIZE = 72f;
    /** Côté d'une étoile, en unités d'interface. */
    private static final float STAR_SIZE = 22f;
    /** Chevauchement des étoiles sur le haut de la bannière, pour qu'elles fassent corps avec elle. */
    private static final float STAR_OVERLAP = 6f;

    /** Bannière, seule partie cliquable. */
    private final Button banner;

    /**
     * Construit le drapeau d'un niveau.
     *
     * @param skin   skin de l'interface
     * @param number numéro du niveau, écrit sous la bannière (1 ou plus)
     * @param won    vrai si le niveau a déjà été gagné
     * @param stars  étoiles obtenues, de 0 à {@value #MAX_STARS} ; ignoré si le niveau n'est pas gagné
     * @throws IllegalArgumentException si le numéro ou le nombre d'étoiles est hors limites
     */
    public LevelFlag(Skin skin, int number, boolean won, int stars) {
        Objects.requireNonNull(skin, "skin");
        if (number < 1) throw new IllegalArgumentException("Numéro de niveau invalide : " + number);
        if (stars < 0 || stars > MAX_STARS) throw new IllegalArgumentException("Nombre d'étoiles invalide : " + stars);

        banner = new Button(skin, won ? UiSkin.STYLE_LEVEL_WON : UiSkin.STYLE_LEVEL_TO_PLAY);
        banner.setName("Niveau " + number);
        if (won) {
            add(starRow(skin, stars)).padBottom(-STAR_OVERLAP).row();
        } else {
            add().height(STAR_SIZE - STAR_OVERLAP).row(); // garde les bannières alignées
        }
        add(banner).size(FLAG_SIZE).row();
        add(new Label(String.valueOf(number), skin, UiSkin.TEXT_CAPTION));
    }

    /**
     * Donne la bannière, pour y brancher l'action du clic.
     *
     * @return la bannière cliquable
     */
    public Button banner() {
        return banner;
    }

    /**
     * Construit la rangée d'étoiles : pleines pour celles obtenues, vides pour les autres.
     *
     * @param skin  skin de l'interface
     * @param stars nombre d'étoiles obtenues
     * @return la rangée
     */
    private static Table starRow(Skin skin, int stars) {
        Table row = new Table();
        for (int i = 0; i < MAX_STARS; i++) {
            String star = i < stars ? UiSkin.DRAWABLE_STAR : UiSkin.DRAWABLE_STAR_EMPTY;
            row.add(new Image(skin.getDrawable(star))).size(STAR_SIZE);
        }
        return row;
    }
}
