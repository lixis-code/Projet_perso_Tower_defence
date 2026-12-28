package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.data.DataNode;
import io.github.lixiscode.towerdefense.level.Point;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Transforme {@code tours.json}, {@code monstres.json} et {@code heros.json} en statistiques contrôlées. */
final class StatsReader {
    /** Pied d'une tour dans son image de 64 x 96, compté depuis le haut : les tireurs sont placés par rapport à lui. */
    private static final Point TOWER_FOOT = new Point(32, 90);

    /** Classe utilitaire : aucune instance. */
    private StatsReader() {}

    /**
     * Lit les fichiers de statistiques.
     *
     * @param towers   contenu de {@code tours.json}
     * @param monsters contenu de {@code monstres.json}
     * @param heroes   contenu de {@code heros.json}
     * @return le catalogue
     * @throws IllegalArgumentException si une tour, un monstre, un héros ou une valeur manque ou est incorrecte
     */
    static Catalog read(String towers, String monsters, String heroes) {
        return new Catalog(
            readAll(TowerType.class, TowerType::id, DataNode.parse(towers, "tours.json"), StatsReader::tower),
            readAll(MonsterType.class, MonsterType::id, DataNode.parse(monsters, "monstres.json"), StatsReader::monster),
            readAll(HeroType.class, HeroType::id, DataNode.parse(heroes, "heros.json"), StatsReader::hero));
    }

    /**
     * Lit une description pour chaque valeur d'une énumération : aucune ne peut être oubliée.
     *
     * @param types  énumération
     * @param id     nom d'une valeur dans le fichier
     * @param root   racine du fichier
     * @param reader lecture d'une description
     * @param <K>    type de l'énumération
     * @param <V>    type des descriptions
     * @return les descriptions
     */
    private static <K extends Enum<K>, V> Map<K, V> readAll(Class<K> types, Function<K, String> id, DataNode root,
                                                           BiFunction<K, DataNode, V> reader) {
        Map<K, V> all = new EnumMap<>(types);
        for (K type : types.getEnumConstants()) {
            all.put(type, reader.apply(type, root.child(id.apply(type))));
        }
        return all;
    }

    /**
     * Lit la description d'une tour.
     *
     * @param type type de tour
     * @param node objet de la tour
     * @return la description
     */
    private static TowerModel tower(TowerType type, DataNode node) {
        boolean guards = type == TowerType.GUARD_POST;
        Point launch = guards ? new Point(0, 0) : new Point(node.child("launch").number("x"), node.child("launch").number("y"));
        List<TowerStats> levels = node.list("levels", 1, level -> new TowerStats(
            level.count("cost"), level.positive("attackSpeed"), level.positive("range"),
            guards ? null : attack(node, level),
            guards ? guard(level.child("guard")) : null,
            level.list("crew", guards ? 0 : 1, StatsReader::crewMember)));
        return new TowerModel(type, node.text("name"), node.text("description"), launch, levels);
    }

    /**
     * Lit la place d'un tireur et la compte depuis le pied de la tour, y vers le haut.
     *
     * @param node objet avec {@code x} et {@code y}, dans l'image de la tour
     * @return la place
     */
    private static Point crewMember(DataNode node) {
        return new Point(node.number("x") - TOWER_FOOT.x(), TOWER_FOOT.y() - node.number("y"));
    }

    /**
     * Lit l'attaque d'une tour.
     *
     * @param tower valeurs communes à tous les niveaux
     * @param level valeurs du niveau
     * @return l'attaque
     */
    private static Attack attack(DataNode tower, DataNode level) {
        return new Attack(tower.choice("damageType", DamageType.values(), DamageType::id),
            level.nonNegative("damage"), level.nonNegative("penetration"), level.nonNegative("splash", 0),
            tower.flag("hitsFlying"), level.optional("weakness", StatsReader::weakness),
            tower.positive("projectileSpeed"), tower.nonNegative("arc"));
    }

    /**
     * Lit un affaiblissement.
     *
     * @param node objet de l'affaiblissement
     * @return l'affaiblissement
     */
    private static Weakness weakness(DataNode node) {
        return new Weakness(node.percent("slow"), node.nonNegative("armor"), node.nonNegative("resistance"),
            node.positive("duration"));
    }

    /**
     * Lit les statistiques des gardes.
     *
     * @param node objet des gardes
     * @return les statistiques
     */
    private static GuardStats guard(DataNode node) {
        int count = node.count("count");
        if (count < 1 || count > Tower.MAX_GUARDS) throw node.invalid("count", "de 1 à " + Tower.MAX_GUARDS + " gardes attendus");
        return new GuardStats(count, defender(node));
    }

    /**
     * Lit les statistiques de combat d'un garde ou d'un héros.
     *
     * @param node objet qui les contient
     * @return les statistiques
     */
    private static DefenderStats defender(DataNode node) {
        return new DefenderStats(node.nonNegative("damage"), node.positive("health"), node.nonNegative("regeneration"),
            node.percent("armor"), node.percent("durability"), node.positive("attackSpeed"), node.positive("moveSpeed"),
            node.nonNegative("penetration"), node.positive("aggroRadius"));
    }

    /**
     * Lit la description d'un héros.
     *
     * @param type héros
     * @param node objet du héros
     * @return la description
     */
    private static HeroStats hero(HeroType type, DataNode node) {
        return new HeroStats(type, node.text("name"), node.text("title"), node.text("description"), defender(node),
            node.positive("respawn"), node.positive("radius"), node.positive("height"), node.positive("stride"),
            skill(node.child("skill")), ultimate(node.child("ultimate")));
    }

    /**
     * Lit la compétence d'un héros.
     *
     * @param node objet de la compétence
     * @return la compétence
     */
    private static SkillStats skill(DataNode node) {
        return new SkillStats(node.text("name"), node.text("description"), node.positive("cooldown"),
            node.nonNegative("damage"), node.positive("range"), node.positive("radius"), node.percent("execute"));
    }

    /**
     * Lit la capacité ultime d'un héros.
     *
     * @param node objet de la capacité
     * @return la capacité
     */
    private static UltimateStats ultimate(DataNode node) {
        return new UltimateStats(node.text("name"), node.text("description"), node.positive("charge"),
            node.positive("duration"), node.nonNegative("damage"), node.nonNegative("penetration"), node.positive("radius"),
            node.percent("regeneration"), node.percent("durability"), node.nonNegative("durabilityTime"));
    }

    /**
     * Lit les statistiques d'un monstre.
     *
     * @param type type de monstre
     * @param node objet du monstre
     * @return les statistiques
     */
    private static MonsterStats monster(MonsterType type, DataNode node) {
        return new MonsterStats(type, node.text("name"), node.positive("moveSpeed"), node.positive("attackSpeed"),
            node.nonNegative("damage"), node.positive("health"), node.percent("armor"), node.percent("resistance"),
            node.percent("durability"), node.nonNegative("penetration"), node.flag("flying"),
            node.optional("healing", heal -> new Healing(heal.positive("amount"), heal.positive("radius"))),
            node.count("reward"), node.count("lives"), node.positive("radius"), node.positive("height"),
            node.positive("stride"));
    }
}
