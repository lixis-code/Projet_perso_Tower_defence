package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/** Rangée d'étoiles d'un niveau : pleines pour celles obtenues, vides pour les autres. */
public final class StarRow extends Table {
    /**
     * Construit la rangée.
     *
     * @param skin  style de l'interface
     * @param stars nombre d'étoiles obtenues
     * @param size  côté d'une étoile, en unités d'interface
     */
    public StarRow(Skin skin, int stars, float size) {
        for (int i = 0; i < LevelFlag.MAX_STARS; i++) {
            String star = i < stars ? UiSkin.DRAWABLE_STAR : UiSkin.DRAWABLE_STAR_EMPTY;
            add(new Image(skin.getDrawable(star))).size(size);
        }
    }
}
