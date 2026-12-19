package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.level.SpawnGroup;
import io.github.lixiscode.towerdefense.level.Wave;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Déroulement des vagues : la première attend le joueur, les suivantes partent après un compte à rebours
 * qu'il peut écourter. Deux vagues peuvent se chevaucher.
 */
final class WaveSchedule {
    /** Vagues du niveau. */
    private final List<Wave> waves;
    /** Secondes entre la fin d'une vague et la suivante. */
    private final float delay;
    /** Groupes dont il reste des monstres à faire apparaître. */
    private final List<Spawner> spawners = new ArrayList<>();
    /** Nombre de vagues lancées. */
    private int launched;
    /** Secondes avant la prochaine vague. */
    private float countdown;

    /**
     * Prépare les vagues d'un niveau.
     *
     * @param waves vagues, dans l'ordre
     * @param delay secondes entre la fin d'une vague et la suivante
     */
    WaveSchedule(List<Wave> waves, float delay) {
        this.waves = waves;
        this.delay = delay;
    }

    /**
     * Lance la vague suivante tout de suite.
     *
     * @return faux s'il n'en reste aucune
     */
    boolean launchNext() {
        if (!hasNext()) return false;
        for (SpawnGroup group : waves.get(launched).groups()) spawners.add(new Spawner(group));
        launched++;
        countdown = delay;
        return true;
    }

    /**
     * Fait apparaître les monstres prévus, puis avance le compte à rebours une fois la vague sortie.
     *
     * @param delta temps écoulé, en secondes
     * @param spawn appelé pour chaque monstre à faire apparaître
     */
    void update(float delta, Consumer<MonsterType> spawn) {
        if (launched == 0) return;
        for (Spawner spawner : spawners) spawner.update(delta, spawn);
        spawners.removeIf(spawner -> spawner.remaining == 0);
        if (!spawners.isEmpty() || !hasNext()) return;
        countdown -= delta;
        if (countdown <= 0) launchNext();
    }

    /**
     * Indique s'il reste une vague à lancer.
     *
     * @return vrai s'il en reste
     */
    boolean hasNext() {
        return launched < waves.size();
    }

    /**
     * Indique si tous les monstres de toutes les vagues sont sortis.
     *
     * @return vrai s'il n'y a plus rien à faire apparaître
     */
    boolean isOver() {
        return !hasNext() && spawners.isEmpty();
    }

    /**
     * Donne le nombre de vagues lancées.
     *
     * @return le nombre
     */
    int launched() {
        return launched;
    }

    /**
     * Donne le temps avant la prochaine vague.
     *
     * @return les secondes, ou -1 si aucun compte à rebours ne tourne
     */
    float countdown() {
        return launched > 0 && hasNext() && spawners.isEmpty() ? countdown : -1f;
    }

    /** Groupe de monstres en train d'apparaître. */
    private static final class Spawner {
        /** Groupe à faire apparaître. */
        private final SpawnGroup group;
        /** Monstres restants. */
        private int remaining;
        /** Secondes avant le prochain monstre. */
        private float timer;

        /**
         * Prépare un groupe.
         *
         * @param group groupe à faire apparaître
         */
        Spawner(SpawnGroup group) {
            this.group = group;
            this.remaining = group.count();
            this.timer = group.delay();
        }

        /**
         * Fait apparaître les monstres dont l'heure est venue.
         *
         * @param delta temps écoulé, en secondes
         * @param spawn appelé pour chaque monstre
         */
        void update(float delta, Consumer<MonsterType> spawn) {
            timer -= delta;
            while (remaining > 0 && timer <= 0) {
                spawn.accept(group.monster());
                remaining--;
                timer += group.interval();
            }
        }
    }
}
