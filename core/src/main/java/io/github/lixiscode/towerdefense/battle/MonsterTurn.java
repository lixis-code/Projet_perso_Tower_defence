package io.github.lixiscode.towerdefense.battle;

/** Comportement d'un monstre à chaque pas : avancer, se battre contre les défenseurs, soigner les siens. */
final class MonsterTurn {
    /** Distance, en plus de la demi-largeur du monstre, à laquelle un garde qui arrive l'arrête. */
    private static final float HOLD_DISTANCE = 40f;

    /** Partie en cours. */
    private final Battle battle;

    /**
     * Crée le comportement des monstres d'une partie.
     *
     * @param battle partie en cours
     */
    MonsterTurn(Battle battle) {
        this.battle = battle;
    }

    /**
     * Fait agir un monstre en vie.
     *
     * @param monster monstre
     * @param delta   temps écoulé, en secondes
     */
    void update(Monster monster, float delta) {
        monster.moving = false;
        monster.updateWeakness(delta);
        Defender foe = foeInContact(monster);
        boolean heals = monster.stats().healing() != null && hasWoundedNear(monster);
        if (monster.attack.advance(delta, foe != null || heals)) {
            if (heals) healNear(monster);
            else if (foe != null) strike(monster, foe);
        }
        if (foe != null) monster.face(foe.x());
        if (!isHeld(monster) && monster.attack.progress() < 0) advance(monster, delta);
    }

    /**
     * Avance le monstre sur le trajet et le fait sortir au bout.
     *
     * @param monster monstre
     * @param delta   temps écoulé, en secondes
     */
    private void advance(Monster monster, float delta) {
        monster.distance += monster.speed() * delta;
        battle.route().at(monster.distance, monster.lane, battle.scratch);
        monster.walkTo(battle.scratch.x, battle.scratch.y);
        if (monster.distance >= battle.route().length()) battle.escape(monster);
    }

    /**
     * Cherche le garde que le monstre peut frapper.
     *
     * @param monster monstre
     * @return le premier garde au contact, ou {@code null}
     */
    private static Defender foeInContact(Monster monster) {
        for (Defender defender : monster.opponents) {
            if (defender.inContact) return defender;
        }
        return null;
    }

    /**
     * Indique si un garde retient le monstre, au contact ou sur le point d'y être.
     *
     * @param monster monstre
     * @return vrai si le monstre doit s'arrêter
     */
    private static boolean isHeld(Monster monster) {
        float hold = HOLD_DISTANCE + monster.stats().radius();
        for (Defender defender : monster.opponents) {
            if (defender.inContact || defender.position.dst2(monster.position) <= hold * hold) return true;
        }
        return false;
    }

    /**
     * Porte un coup à un garde.
     *
     * @param monster monstre qui frappe
     * @param defender garde ou héros frappé
     */
    private static void strike(Monster monster, Defender defender) {
        MonsterStats stats = monster.stats();
        defender.hurt(DamageRule.reduce(stats.damage(), defender.stats().armor(), stats.penetration(), defender.durability()));
    }

    /**
     * Indique si un monstre blessé est à portée de soin.
     *
     * @param healer soigneur
     * @return vrai s'il y en a un, soigneur compris
     */
    private boolean hasWoundedNear(Monster healer) {
        for (Monster other : battle.monsters()) {
            if (other.healthRatio() < 1f && canHeal(healer, other)) return true;
        }
        return false;
    }

    /**
     * Soigne tous les monstres à portée.
     *
     * @param healer soigneur
     */
    private void healNear(Monster healer) {
        for (Monster other : battle.monsters()) {
            if (canHeal(healer, other)) other.heal(healer.stats().healing().amount());
        }
    }

    /**
     * Indique si un monstre est en vie et à portée de soin.
     *
     * @param healer soigneur
     * @param other  monstre à soigner
     * @return vrai s'il peut être soigné
     */
    private static boolean canHeal(Monster healer, Monster other) {
        float radius = healer.stats().healing().radius();
        return other.isAlive() && other.position.dst2(healer.position) <= radius * radius;
    }
}
