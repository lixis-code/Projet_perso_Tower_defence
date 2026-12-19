package io.github.lixiscode.towerdefense.data;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.SerializationException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Élément d'un fichier de données JSON, lu avec contrôle : toute valeur absente ou du mauvais type
 * lève une {@link IllegalArgumentException} qui nomme le fichier et le champ fautif.
 */
public final class DataNode {
    /** Emplacement de l'élément, par exemple {@code niveau_1.json > path[2]}, pour les messages d'erreur. */
    private final String location;
    /** Valeur lue, jamais {@code null}. */
    private final JsonValue value;

    /**
     * Enveloppe une valeur déjà lue.
     *
     * @param location emplacement de la valeur
     * @param value    valeur
     */
    private DataNode(String location, JsonValue value) {
        this.location = location;
        this.value = value;
    }

    /**
     * Lit un texte JSON dont la racine est un objet.
     *
     * @param json texte à lire
     * @param file nom du fichier, pour les messages d'erreur
     * @return la racine
     * @throws IllegalArgumentException si le texte est illisible ou si la racine n'est pas un objet
     */
    public static DataNode parse(String json, String file) {
        JsonValue root;
        try {
            root = new JsonReader().parse(json);
        } catch (SerializationException e) {
            throw new IllegalArgumentException(file + " : JSON illisible", e);
        }
        if (root == null || !root.isObject()) throw new IllegalArgumentException(file + " : objet JSON attendu");
        return new DataNode(file, root);
    }

    /**
     * Lit un texte non vide.
     *
     * @param field nom du champ
     * @return le texte
     */
    public String text(String field) {
        JsonValue child = value.get(field);
        if (child == null || !child.isString() || child.asString().isBlank()) throw invalid(field, "texte attendu");
        return child.asString();
    }

    /**
     * Lit un nombre.
     *
     * @param field nom du champ
     * @return le nombre
     */
    public float number(String field) {
        JsonValue child = value.get(field);
        if (child == null || !child.isNumber() || !Float.isFinite(child.asFloat())) throw invalid(field, "nombre attendu");
        return child.asFloat();
    }

    /**
     * Lit un nombre strictement positif.
     *
     * @param field nom du champ
     * @return le nombre
     */
    public float positive(String field) {
        float number = number(field);
        if (number <= 0) throw invalid(field, "nombre positif attendu");
        return number;
    }

    /**
     * Lit un nombre positif ou nul.
     *
     * @param field nom du champ
     * @return le nombre
     */
    public float nonNegative(String field) {
        float number = number(field);
        if (number < 0) throw invalid(field, "nombre positif ou nul attendu");
        return number;
    }

    /**
     * Lit un nombre positif ou nul, facultatif.
     *
     * @param field    nom du champ
     * @param fallback valeur si le champ est absent
     * @return le nombre
     */
    public float nonNegative(String field, float fallback) {
        return value.has(field) ? nonNegative(field) : fallback;
    }

    /**
     * Lit un pourcentage, de 0 à 100.
     *
     * @param field nom du champ
     * @return le pourcentage
     */
    public float percent(String field) {
        float number = nonNegative(field);
        if (number > 100) throw invalid(field, "pourcentage de 0 à 100 attendu");
        return number;
    }

    /**
     * Lit un entier positif ou nul.
     *
     * @param field nom du champ
     * @return l'entier
     */
    public int count(String field) {
        float number = nonNegative(field);
        if (number != (int) number) throw invalid(field, "nombre entier attendu");
        return (int) number;
    }

    /**
     * Lit un oui ou non, facultatif.
     *
     * @param field nom du champ
     * @return la valeur, ou faux si le champ est absent
     */
    public boolean flag(String field) {
        JsonValue child = value.get(field);
        if (child == null) return false;
        if (!child.isBoolean()) throw invalid(field, "true ou false attendu");
        return child.asBoolean();
    }

    /**
     * Lit un choix parmi des valeurs connues.
     *
     * @param field   nom du champ
     * @param choices valeurs possibles
     * @param id      nom d'une valeur dans le fichier
     * @param <T>     type des valeurs
     * @return la valeur choisie
     */
    public <T> T choice(String field, T[] choices, Function<T, String> id) {
        String name = text(field);
        for (T choice : choices) {
            if (id.apply(choice).equals(name)) return choice;
        }
        throw invalid(field, "valeur inconnue « " + name + " »");
    }

    /**
     * Donne un objet contenu dans cet élément.
     *
     * @param field nom du champ
     * @return l'objet
     */
    public DataNode child(String field) {
        JsonValue child = value.get(field);
        if (child == null) throw invalid(field, "objet attendu");
        return object(field, child);
    }

    /**
     * Lit un objet facultatif.
     *
     * @param field  nom du champ
     * @param reader lecture de l'objet
     * @param <T>    type lu
     * @return l'objet lu, ou {@code null} si le champ est absent
     */
    public <T> T optional(String field, Function<DataNode, T> reader) {
        return value.has(field) ? reader.apply(child(field)) : null;
    }

    /**
     * Lit une liste d'objets.
     *
     * @param field   nom du champ
     * @param minimum nombre minimal d'éléments
     * @param reader  lecture d'un élément
     * @param <T>     type des éléments lus
     * @return les éléments, dans l'ordre du fichier
     */
    public <T> List<T> list(String field, int minimum, Function<DataNode, T> reader) {
        JsonValue array = value.get(field);
        if (array == null || !array.isArray()) throw invalid(field, "liste attendue");
        if (array.size < minimum) throw invalid(field, "au moins " + minimum + " élément(s) attendu(s)");
        List<T> items = new ArrayList<>(array.size);
        for (JsonValue item = array.child; item != null; item = item.next) {
            items.add(reader.apply(object(field + "[" + items.size() + "]", item)));
        }
        return items;
    }

    /**
     * Lit tous les champs de l'élément, chacun étant un objet.
     *
     * @param reader lecture d'un champ
     * @param <T>    type des valeurs lues
     * @return les valeurs par nom de champ
     */
    public <T> Map<String, T> entries(Function<DataNode, T> reader) {
        Map<String, T> entries = new LinkedHashMap<>();
        for (JsonValue item = value.child; item != null; item = item.next) {
            entries.put(item.name, reader.apply(object(item.name, item)));
        }
        return entries;
    }

    /**
     * Enveloppe un objet contenu dans cet élément.
     *
     * @param field nom ou rang de l'objet
     * @param child valeur, qui doit être un objet
     * @return l'élément
     */
    private DataNode object(String field, JsonValue child) {
        if (!child.isObject()) throw invalid(field, "objet attendu");
        return new DataNode(location + " > " + field, child);
    }

    /**
     * Prépare l'erreur d'un champ fautif.
     *
     * @param field   nom du champ
     * @param problem ce qui était attendu
     * @return l'erreur à lever
     */
    public IllegalArgumentException invalid(String field, String problem) {
        return new IllegalArgumentException(location + " > " + field + " : " + problem);
    }
}
