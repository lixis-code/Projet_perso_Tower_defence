package io.github.lixiscode.towerdefense.battle;

/** Règle unique des dégâts, pour les tours, les gardes et les monstres. */
final class DamageRule {
    /** Part maximale des dégâts qu'une protection peut arrêter, en pour cent. */
    private static final float MAX_PROTECTION = 90f;

    /** Classe utilitaire : aucune instance. */
    private DamageRule() {}

    /**
     * Calcule les dégâts reçus : chaque point de protection restant après la pénétration arrête 1 % du coup.
     *
     * @param damage      dégâts du coup
     * @param protection  armure ou résistance de la victime
     * @param penetration points de protection ignorés
     * @return les dégâts à retirer aux points de vie
     */
    static float reduce(float damage, float protection, float penetration) {
        float left = Math.max(0f, Math.min(MAX_PROTECTION, protection - penetration));
        return damage * (1f - left / 100f);
    }
}
