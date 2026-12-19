package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.model.Wallet;
import io.github.lixiscode.towerdefense.ui.Counter;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Compteurs de la partie : vies, or et vagues. */
public final class BattleHud extends Table {
    /** Écart entre deux compteurs. */
    private static final float GAP = 8f;

    /** Partie suivie. */
    private final Battle battle;
    /** Nombre total de vagues. */
    private final int waveCount;
    /** Vies restantes. */
    private final Counter lives;
    /** Or de la partie. */
    private final Counter gold;
    /** Vague en cours sur le total. */
    private final Counter waves;

    /**
     * Crée les compteurs.
     *
     * @param skin      style de l'interface
     * @param battle    partie à suivre
     * @param waveCount nombre total de vagues
     */
    public BattleHud(Skin skin, Battle battle, int waveCount) {
        this.battle = battle;
        this.waveCount = waveCount;
        lives = new Counter(skin, UiSkin.ICON_LIVES);
        gold = new Counter(skin, UiSkin.DRAWABLE_GOLD);
        waves = new Counter(skin, UiSkin.ICON_WAVE);
        add(lives).width(104f).padRight(GAP);
        add(gold).width(150f).padRight(GAP);
        add(waves).width(120f);
    }

    /**
     * Met les compteurs à jour.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        lives.setText(String.valueOf(battle.lives()));
        gold.setText(Wallet.format(battle.gold()));
        waves.setText(battle.wavesLaunched() + " / " + waveCount);
    }
}
