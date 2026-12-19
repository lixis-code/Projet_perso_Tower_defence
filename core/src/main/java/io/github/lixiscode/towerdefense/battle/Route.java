package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;
import io.github.lixiscode.towerdefense.level.Point;
import java.util.Arrays;
import java.util.List;

/**
 * Trajet des monstres : courbe lisse passant par les points du niveau, parcourue à la distance.
 * C'est la même courbe que celle du chemin dessiné sur le fond.
 */
public final class Route {
    /** Segments droits par morceau de courbe, assez pour que les virages paraissent ronds. */
    private static final int STEPS = 24;

    /** Abscisses des points de la courbe. */
    private final float[] xs;
    /** Ordonnées des points de la courbe. */
    private final float[] ys;
    /** Distance parcourue à chaque point. */
    private final float[] distances;

    /**
     * Calcule la courbe.
     *
     * @param points points de passage, au moins deux
     */
    public Route(List<Point> points) {
        if (points.size() < 2) throw new IllegalArgumentException("Un trajet demande au moins deux points");
        int count = (points.size() - 1) * STEPS + 1;
        xs = new float[count];
        ys = new float[count];
        distances = new float[count];
        for (int i = 0; i < count; i++) {
            int piece = Math.min(i / STEPS, points.size() - 2);
            float t = (i - piece * STEPS) / (float) STEPS;
            Point before = points.get(Math.max(piece - 1, 0)), from = points.get(piece);
            Point to = points.get(piece + 1), after = points.get(Math.min(piece + 2, points.size() - 1));
            xs[i] = curve(before.x(), from.x(), to.x(), after.x(), t);
            ys[i] = curve(before.y(), from.y(), to.y(), after.y(), t);
            if (i > 0) distances[i] = distances[i - 1] + Vector2.dst(xs[i - 1], ys[i - 1], xs[i], ys[i]);
        }
    }

    /**
     * Calcule une coordonnée sur une courbe de Catmull-Rom.
     *
     * @param before point précédent
     * @param from   point de départ du morceau
     * @param to     point d'arrivée du morceau
     * @param after  point suivant
     * @param t      avancement dans le morceau, de 0 à 1
     * @return la coordonnée
     */
    private static float curve(float before, float from, float to, float after, float t) {
        return 0.5f * (2 * from + (to - before) * t + (2 * before - 5 * from + 4 * to - after) * t * t
            + (3 * from - before - 3 * to + after) * t * t * t);
    }

    /**
     * Donne la longueur du trajet.
     *
     * @return la longueur, en unités
     */
    public float length() {
        return distances[distances.length - 1];
    }

    /**
     * Donne la position à une distance de l'entrée.
     *
     * @param distance distance parcourue, ramenée entre 0 et la longueur
     * @param lane     écart sur le côté du chemin, en unités
     * @param out      reçoit la position
     * @return {@code out}
     */
    public Vector2 at(float distance, float lane, Vector2 out) {
        float wanted = Math.max(0f, Math.min(length(), distance));
        int found = Arrays.binarySearch(distances, wanted);
        int next = Math.max(1, Math.min(distances.length - 1, found >= 0 ? found : -found - 1));
        float dx = xs[next] - xs[next - 1], dy = ys[next] - ys[next - 1];
        float segment = distances[next] - distances[next - 1];
        if (segment == 0) return out.set(xs[next], ys[next]);
        float t = (wanted - distances[next - 1]) / segment;
        return out.set(xs[next - 1] + dx * t - dy / segment * lane, ys[next - 1] + dy * t + dx / segment * lane);
    }

    /**
     * Donne l'abscisse du trajet à la première hauteur voulue, pour poser un élément à son entrée.
     *
     * @param y hauteur voulue
     * @return l'abscisse du point de la courbe le plus proche de cette hauteur
     */
    public float xAtHeight(float y) {
        int best = 0;
        for (int i = 1; i < ys.length; i++) {
            if (Math.abs(ys[i] - y) < Math.abs(ys[best] - y)) best = i;
        }
        return xs[best];
    }

    /**
     * Donne le point du chemin le plus proche d'une position.
     *
     * @param x   abscisse
     * @param y   ordonnée
     * @param out reçoit le point
     * @return {@code out}
     */
    public Vector2 nearest(float x, float y, Vector2 out) {
        int best = 0;
        for (int i = 1; i < xs.length; i++) {
            if (Vector2.dst2(x, y, xs[i], ys[i]) < Vector2.dst2(x, y, xs[best], ys[best])) best = i;
        }
        return out.set(xs[best], ys[best]);
    }
}
