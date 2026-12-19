package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Phase;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/**
 * Bouton posé à l'entrée du chemin, qui lance la vague suivante : visible avant la première vague, puis
 * pendant chaque compte à rebours pour l'écourter.
 */
public final class WaveButton extends Table {
    /** Diamètre du bouton. */
    private static final float SIZE = 56f;

    /** Partie suivie. */
    private final Battle battle;
    /** Compte à rebours ou invitation, sous le bouton. */
    private final Label label;

    /**
     * Crée le bouton.
     *
     * @param skin   style de l'interface
     * @param battle partie à suivre
     */
    public WaveButton(Skin skin, Battle battle) {
        this.battle = battle;
        label = new Label("", skin, UiSkin.TEXT_PRICE);
        add(Clicks.imageButton(skin, UiSkin.STYLE_WAVE, "Vague suivante", battle::launchWave)).size(SIZE).row();
        add(label).padTop(2f);
    }

    /**
     * Met à jour le texte et la visibilité.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        boolean first = battle.phase() == Phase.PREPARING;
        float countdown = battle.waveCountdown();
        setVisible(!battle.isOver() && (first || countdown >= 0));
        String text = first ? "Lancer" : MathUtils.ceil(countdown) + " s";
        if (!label.textEquals(text)) label.setText(text);
    }
}
