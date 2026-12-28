package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Hero;
import io.github.lixiscode.towerdefense.battle.HeroStats;
import io.github.lixiscode.towerdefense.ui.Palette;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Boutons du héros : compétence à gauche, portrait au milieu, capacité ultime à droite. */
public final class HeroBar extends Table {
    /** Diamètre des boutons de pouvoir. */
    private static final float POWER_SIZE = 70f;
    /** Diamètre du portrait. */
    private static final float PORTRAIT_SIZE = 90f;
    /** Écart entre deux boutons. */
    private static final float GAP = 6f;

    /** Partie suivie. */
    private final Battle battle;
    /** Sélection du héros sur la carte. */
    private final FighterControls controls;
    /** Barre de description, pour expliquer un refus. */
    private final InfoBar info;
    /** Image de la compétence. */
    private final Drawable skillPicture;
    /** Bouton de la compétence. */
    private final GaugeButton skill;
    /** Bouton du héros. */
    private final GaugeButton portrait;
    /** Bouton de la capacité ultime. */
    private final GaugeButton ultimate;

    /**
     * Crée les boutons du héros de la partie.
     *
     * @param skin     style de l'interface
     * @param battle   partie, avec un héros
     * @param controls sélection du héros sur la carte
     * @param towers   commandes des tours, refermées quand on choisit le héros
     * @param info     barre de description
     */
    public HeroBar(Skin skin, Battle battle, FighterControls controls, TowerControls towers, InfoBar info) {
        this.battle = battle;
        this.controls = controls;
        this.info = info;
        HeroStats model = battle.hero().model();
        skillPicture = skin.getDrawable(UiSkin.skillIcon(model.type()));
        skill = new GaugeButton(skin, skillPicture, POWER_SIZE, model.skill().name(),
            this::useSkill);
        portrait = new GaugeButton(skin, skin.getDrawable(UiSkin.portrait(model.type())), PORTRAIT_SIZE, model.name(), () -> {
            towers.close();
            controls.toggleHero();
        });
        ultimate = new GaugeButton(skin, skin.getDrawable(UiSkin.ultimateIcon(model.type())), POWER_SIZE,
            model.ultimate().name(), battle::useUltimate);
        defaults().bottom();
        add(skill).size(POWER_SIZE).padRight(GAP);
        add(portrait).size(PORTRAIT_SIZE).padRight(GAP);
        add(ultimate).size(POWER_SIZE);
    }

    /** Utilise la compétence, ou explique pourquoi elle ne part pas. */
    private void useSkill() {
        Hero hero = battle.hero();
        boolean ready = hero.isAlive() && hero.cooldownLeft() == 0f && !battle.isOver();
        if (!battle.useSkill() && ready && !battle.hasSkillTarget()) {
            info.flash(skillPicture, hero.model().skill().name(), "Aucun ennemi à portée.");
        }
    }

    /**
     * Suit la recharge des pouvoirs, le retour du héros et sa sélection.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        Hero hero = battle.hero();
        HeroStats model = hero.model();
        boolean alive = hero.isAlive();
        skill.refresh(hero.cooldownLeft() / model.skill().cooldown(), seconds(hero.cooldownLeft()),
            alive && battle.hasSkillTarget());
        ultimate.refresh(1f - hero.chargeRatio(), "", alive);
        portrait.refresh(hero.respawnLeft() / model.respawn(), seconds(hero.respawnLeft()), alive);
        portrait.tint(controls.isHeroSelected() ? Palette.TITLE : Color.WHITE);
    }

    /**
     * Écrit un temps restant.
     *
     * @param left secondes restantes
     * @return les secondes entières, arrondies au-dessus, ou un texte vide à zéro
     */
    private static String seconds(float left) {
        return left > 0 ? String.valueOf(MathUtils.ceil(left)) : "";
    }
}
