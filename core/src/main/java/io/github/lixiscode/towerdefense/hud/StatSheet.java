package io.github.lixiscode.towerdefense.hud;

import io.github.lixiscode.towerdefense.battle.Attack;
import io.github.lixiscode.towerdefense.battle.DamageType;
import io.github.lixiscode.towerdefense.battle.Defender;
import io.github.lixiscode.towerdefense.battle.DefenderStats;
import io.github.lixiscode.towerdefense.battle.Fighter;
import io.github.lixiscode.towerdefense.battle.Monster;
import io.github.lixiscode.towerdefense.battle.MonsterStats;
import io.github.lixiscode.towerdefense.battle.TowerStats;
import io.github.lixiscode.towerdefense.battle.Weakness;
import io.github.lixiscode.towerdefense.ui.Numbers;
import io.github.lixiscode.towerdefense.ui.Stat;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.ArrayList;
import java.util.List;

/**
 * Choisit les statistiques à montrer et leur icône. Une valeur nulle n'est jamais montrée ; un effet
 * temporaire est suivi de sa durée.
 */
public final class StatSheet {
    /** Statistiques retenues. */
    private final List<Stat> stats = new ArrayList<>();

    /** Commence une liste vide ; passer par les méthodes {@code of}. */
    private StatSheet() {}

    /**
     * Décrit un niveau de tour. D'un poste de garde, seul le temps de remplacement est montré.
     *
     * @param tower statistiques du niveau
     * @return les statistiques à afficher
     */
    public static List<Stat> of(TowerStats tower) {
        StatSheet sheet = new StatSheet();
        Attack attack = tower.attack();
        if (attack == null) {
            sheet.add(UiSkin.ICON_RATE, 1f / tower.attackSpeed(), " s");
            return sheet.stats;
        }
        int shots = tower.crew().size();
        boolean physical = attack.type() == DamageType.PHYSICAL;
        if (attack.damage() > 0) {
            sheet.stats.add(new Stat(physical ? UiSkin.ICON_DAMAGE : UiSkin.ICON_MAGIC_DAMAGE,
                (shots > 1 ? shots + " x " : "") + Numbers.brief(attack.damage())));
        }
        sheet.add(UiSkin.ICON_RATE, tower.attackSpeed(), " / s");
        sheet.add(physical ? UiSkin.ICON_BROKEN_ARMOR : UiSkin.ICON_BROKEN_RESISTANCE, attack.penetration(), "");
        if (attack.weakness() != null) sheet.addWeakness(attack.weakness(), attack.weakness().duration());
        return sheet.stats;
    }

    /**
     * Décrit un combattant à cet instant, effets temporaires compris.
     *
     * @param fighter monstre, garde ou héros
     * @return les statistiques à afficher
     */
    public static List<Stat> of(Fighter fighter) {
        StatSheet sheet = new StatSheet();
        sheet.stats.add(new Stat(UiSkin.ICON_LIVES,
            (int) Math.ceil(fighter.health()) + " / " + Numbers.brief(fighter.maxHealth())));
        if (fighter instanceof Monster monster) sheet.addMonster(monster);
        else if (fighter instanceof Defender defender) sheet.addDefender(defender.stats(), defender.durability());
        if (fighter instanceof Defender defender && defender.isProtected()) {
            sheet.addEffect(UiSkin.ICON_DURABILITY, "+", defender.bonusDurability(), " %", defender.bonusLeft());
        }
        return sheet.stats;
    }

    /**
     * Décrit un garde ou un héros au repos, hors d'une partie.
     *
     * @param unit statistiques de base
     * @return les statistiques à afficher
     */
    public static List<Stat> of(DefenderStats unit) {
        StatSheet sheet = new StatSheet();
        sheet.add(UiSkin.ICON_LIVES, unit.health(), "");
        sheet.addDefender(unit, unit.durability());
        return sheet.stats;
    }

    /**
     * Ajoute les statistiques actuelles d'un monstre, puis son affaiblissement.
     *
     * @param monster monstre
     */
    private void addMonster(Monster monster) {
        MonsterStats base = monster.stats();
        addFight(base.damage(), base.attackSpeed(), monster.protection(DamageType.PHYSICAL),
            monster.protection(DamageType.MAGIC), monster.durability(), base.penetration(), monster.speed());
        if (base.healing() != null) add(UiSkin.ICON_HEALING, base.healing().amount(), "");
        if (monster.isWeakened()) addWeakness(monster.weakness(), monster.weaknessLeft());
    }

    /**
     * Ajoute les statistiques d'un garde ou d'un héros, sauf ses points de vie.
     *
     * @param unit       statistiques de base
     * @param durability durabilité actuelle
     */
    private void addDefender(DefenderStats unit, float durability) {
        addFight(unit.damage(), unit.attackSpeed(), unit.armor(), 0f, durability, unit.penetration(), unit.moveSpeed());
        add(UiSkin.ICON_HEALING, unit.regeneration(), " / s");
    }

    /**
     * Ajoute les statistiques communes à tous les combattants, dont les dégâts sont physiques.
     *
     * @param damage      dégâts d'un coup
     * @param attackSpeed coups par seconde
     * @param armor       armure, en pour cent
     * @param resistance  résistance, en pour cent
     * @param durability  durabilité, en pour cent
     * @param penetration points d'armure ignorés
     * @param speed       vitesse de déplacement
     */
    private void addFight(float damage, float attackSpeed, float armor, float resistance, float durability,
                          float penetration, float speed) {
        add(UiSkin.ICON_DAMAGE, damage, "");
        add(UiSkin.ICON_RATE, attackSpeed, " / s");
        add(UiSkin.ICON_ARMOR, armor, " %");
        add(UiSkin.ICON_RESISTANCE, resistance, " %");
        add(UiSkin.ICON_DURABILITY, durability, " %");
        add(UiSkin.ICON_BROKEN_ARMOR, penetration, "");
        add(UiSkin.ICON_SPEED, speed, "");
    }

    /**
     * Ajoute les effets d'un affaiblissement.
     *
     * @param weakness affaiblissement
     * @param seconds  durée, totale ou restante
     */
    private void addWeakness(Weakness weakness, float seconds) {
        addEffect(UiSkin.ICON_SLOW, "-", weakness.slow(), " %", seconds);
        addEffect(UiSkin.ICON_BROKEN_ARMOR, "-", weakness.armor(), " %", seconds);
        addEffect(UiSkin.ICON_BROKEN_RESISTANCE, "-", weakness.resistance(), " %", seconds);
    }

    /**
     * Ajoute une valeur suivie de la durée de l'effet, sauf si la valeur est nulle.
     *
     * @param icon    icône
     * @param sign    signe de l'effet
     * @param value   force de l'effet
     * @param unit    unité de la force
     * @param seconds durée, en secondes
     */
    private void addEffect(String icon, String sign, float value, String unit, float seconds) {
        if (value > 0) stats.add(new Stat(icon, sign + Numbers.brief(value) + unit + " – " + Numbers.tenths(seconds) + " s"));
    }

    /**
     * Ajoute une valeur, sauf si elle est nulle ou négative.
     *
     * @param icon  icône
     * @param value valeur
     * @param unit  unité
     */
    private void add(String icon, float value, String unit) {
        if (value > 0) stats.add(new Stat(icon, Numbers.brief(value) + unit));
    }
}
