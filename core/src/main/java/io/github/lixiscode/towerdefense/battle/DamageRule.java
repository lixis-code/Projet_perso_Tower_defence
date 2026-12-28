package io.github.lixiscode.towerdefense.battle;

/** Règle unique des dégâts, pour les tours, les gardes, les héros et les monstres. */
final class DamageRule {
    /** Part maximale des dégâts qu'une protection peut arrêter, en pour cent. */
    private static final float MAX_PROTECTION = 90f;

    /** Classe utilitaire : aucune instance. */
    private DamageRule() {}

    /**
     * Calcule les dégâts reçus : chaque point de protection restant après la pénétration arrête 1 % du coup,
     * puis la durabilité réduit ce qui reste.
     *
     * @param damage      dégâts du coup
     * @param protection  armure ou résistance de la victime
     * @param penetration points de protection ignorés
     * @param durability  durabilité de la victime
     * @return les dégâts à retirer aux points de vie
     */
    static float reduce(float damage, float protection, float penetration, float durability) {
        return damage * passing(protection - penetration) * passing(durability);
    }

    /**
     * Calcule la part de dégâts qui traverse une protection.
     *
     * @param percent protection, en pour cent
     * @return la part, de 0,1 à 1
     */
    private static float passing(float percent) {
        return 1f - Math.max(0f, Math.min(MAX_PROTECTION, percent)) / 100f;
    }
}
