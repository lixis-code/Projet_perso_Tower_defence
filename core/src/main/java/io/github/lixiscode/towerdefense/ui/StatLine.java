package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import java.util.List;

/** Statistiques côte à côte, chacune avec son icône ; elles passent à la ligne si la largeur manque. */
public final class StatLine extends HorizontalGroup {
    /** Côté des icônes. */
    private static final float ICON_SIZE = 24f;
    /** Écart entre deux statistiques. */
    private static final float GAP = 12f;
    /** Écart entre deux lignes. */
    private static final float ROW_GAP = 4f;

    /** Style de l'interface. */
    private final Skin skin;
    /** Statistiques affichées. */
    private List<Stat> shown = List.of();

    /**
     * Crée une ligne vide.
     *
     * @param skin  style de l'interface
     * @param align alignement des lignes, voir {@link Align}
     */
    public StatLine(Skin skin, int align) {
        this.skin = skin;
        wrap(true).align(align).rowAlign(align).space(GAP).wrapSpace(ROW_GAP);
    }

    /**
     * Remplace les statistiques affichées. Sans effet si elles n'ont pas changé : peut être appelé à chaque image.
     *
     * @param stats statistiques, dans l'ordre
     */
    public void show(List<Stat> stats) {
        if (stats.equals(shown)) return;
        shown = List.copyOf(stats);
        clearChildren();
        for (Stat stat : shown) {
            Table pair = new Table();
            pair.add(new Image(skin.getDrawable(stat.icon()))).size(ICON_SIZE).padRight(5f);
            pair.add(new Label(stat.text(), skin, UiSkin.TEXT_DEFAULT));
            addActor(pair);
        }
    }
}
