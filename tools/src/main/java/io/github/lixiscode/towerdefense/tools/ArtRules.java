package io.github.lixiscode.towerdefense.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Règles de la charte qui se vérifient par programme : la palette (art/palette.txt) et les tailles
 * permises par catégorie (art/formats.txt).
 * <p>
 * Une ligne mal écrite arrête l'outil au lieu d'être ignorée : une faute de frappe dans ces
 * fichiers laisserait sinon passer, ou refuser, des textures sans que personne ne comprenne pourquoi.
 */
public final class ArtRules {
    /** Ligne de palette : nom, couleur #rrggbb, puis commentaire libre jusqu'au bout de la ligne. */
    private static final Pattern COLOR_LINE = Pattern.compile("^(\\S+)\\s+(#[0-9a-fA-F]{6})\\b.*$");
    /** Format en unités du jeu : « 64x96 » pour une image, « 48x48*6x2 » pour une planche de 6 colonnes et 2 lignes. */
    private static final Pattern FORMAT = Pattern.compile("^(\\d+)x(\\d+)(?:\\*(\\d+)x(\\d+))?$");
    /** Nom de catégorie : il sert de nom de dossier, donc ni séparateur ni « .. ». */
    private static final Pattern CATEGORY = Pattern.compile("[a-z0-9_-]+");

    /** Couleur en minuscules (#rrggbb) vers son nom dans la palette. */
    private final Map<String, String> palette;
    /** Catégorie vers ses formats permis, dans l'ordre du fichier (l'ordre des rendus en dépend). */
    private final Map<String, List<Format>> formats;

    /**
     * Taille d'une texture en unités du jeu (le PNG produit fait le double).
     *
     * @param width largeur
     * @param height hauteur
     */
    record Size(int width, int height) {
        /** Écrit la taille comme dans art/formats.txt, pour les messages. */
        @Override
        public String toString() {
            return width + "x" + height;
        }
    }

    /**
     * Format permis : une image seule, ou une planche d'animation découpée en cases égales.
     *
     * @param size taille totale du fichier
     * @param frame taille d'une case, égale à size pour une image seule
     */
    private record Format(Size size, Size frame) {
        /** Écrit le format pour les messages : « 64x96 », ou « 288x96 (6x2 cases de 48x48) ». */
        @Override
        public String toString() {
            if (size.equals(frame)) return size.toString();
            return size + " (" + size.width() / frame.width() + "x" + size.height() / frame.height()
                + " cases de " + frame + ")";
        }
    }

    /**
     * Ligne utile d'un fichier de règles, avec son numéro pour pointer l'erreur à l'utilisateur.
     *
     * @param number numéro de ligne, à partir de 1
     * @param text contenu sans les espaces de début et de fin
     */
    private record Line(int number, String text) {
    }

    /**
     * Fichier de règles mal écrit. Le message nomme le fichier et la ligne : l'outil l'affiche tel
     * quel et s'arrête, sans trace de pile.
     */
    public static final class InvalidRulesException extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;

        /**
         * @param message description complète de l'erreur, fichier et ligne compris
         */
        InvalidRulesException(String message) {
            super(message);
        }
    }

    /**
     * Construit les règles à partir de tables déjà validées par {@link #parse}.
     *
     * @param palette couleur en minuscules vers son nom
     * @param formats catégorie vers ses formats permis
     */
    private ArtRules(Map<String, String> palette, Map<String, List<Format>> formats) {
        this.palette = Collections.unmodifiableMap(new LinkedHashMap<>(palette));
        this.formats = Collections.unmodifiableMap(new LinkedHashMap<>(formats));
    }

    /**
     * Lit les deux fichiers de règles (UTF-8).
     *
     * @param paletteFile fichier de palette, en général art/palette.txt
     * @param formatsFile fichier des tailles, en général art/formats.txt
     * @return les règles lues
     * @throws IOException si un fichier est absent ou illisible ; le message le nomme
     * @throws InvalidRulesException si un fichier est mal écrit ; le message nomme le fichier et la ligne
     */
    public static ArtRules load(Path paletteFile, Path formatsFile) throws IOException {
        return parse(readLines(paletteFile), FileErrors.display(paletteFile),
            readLines(formatsFile), FileErrors.display(formatsFile));
    }

    /**
     * Lit des règles déjà chargées en mémoire (utile aux tests). Les messages d'erreur nomment
     * « palette » ou « formats » faute de nom de fichier.
     *
     * @param paletteLines lignes au format de art/palette.txt
     * @param formatLines lignes au format de art/formats.txt
     * @return les règles lues
     * @throws InvalidRulesException si une ligne est mal écrite, ou si un fichier ne définit rien
     */
    public static ArtRules parse(List<String> paletteLines, List<String> formatLines) {
        return parse(paletteLines, "palette", formatLines, "formats");
    }

    /**
     * Lit les deux listes de lignes en nommant leur source dans les messages d'erreur.
     *
     * @param paletteLines lignes de palette
     * @param paletteSource nom de la source de la palette, pour les messages
     * @param formatLines lignes de formats
     * @param formatSource nom de la source des formats, pour les messages
     * @return les règles lues
     */
    private static ArtRules parse(List<String> paletteLines, String paletteSource,
                                  List<String> formatLines, String formatSource) {
        return new ArtRules(parsePalette(paletteLines, paletteSource), parseFormats(formatLines, formatSource));
    }

    /**
     * Lit un fichier texte en UTF-8 en traduisant l'erreur éventuelle en message qui le nomme.
     *
     * @param file fichier à lire
     * @return ses lignes
     * @throws IOException si le fichier est absent, illisible ou mal encodé
     */
    private static List<String> readLines(Path file) throws IOException {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw FileErrors.wrap(file, "lecture", e);
        }
    }

    /**
     * Lit la palette. Une même couleur ne peut avoir qu'un nom, sinon la charte serait ambiguë.
     *
     * @param lines lignes « nom #rrggbb commentaire »
     * @param source nom de la source, pour les messages
     * @return couleur en minuscules vers son nom
     * @throws InvalidRulesException si une ligne est illisible, une couleur en double ou la palette vide
     */
    private static Map<String, String> parsePalette(List<String> lines, String source) {
        Map<String, String> palette = new LinkedHashMap<>();
        for (Line line : meaningfulLines(lines, source)) {
            Matcher m = COLOR_LINE.matcher(line.text());
            if (!m.matches()) throw invalid(source, line, "ligne de palette illisible, attendu « nom #rrggbb »");
            String previous = palette.put(m.group(2).toLowerCase(Locale.ROOT), m.group(1));
            if (previous != null) throw invalid(source, line, "couleur en double dans la palette (déjà nommée " + previous + ")");
        }
        // Une palette vide refuserait toutes les couleurs : c'est forcément un fichier vidé par erreur.
        if (palette.isEmpty()) throw new InvalidRulesException(source + " : aucune couleur définie");
        return palette;
    }

    /**
     * Lit les formats permis par catégorie.
     *
     * @param lines lignes « catégorie taille [taille ...] »
     * @param source nom de la source, pour les messages
     * @return catégorie vers ses formats, dans l'ordre du fichier
     * @throws InvalidRulesException si une ligne est illisible, une catégorie en double ou aucune définie
     */
    private static Map<String, List<Format>> parseFormats(List<String> lines, String source) {
        Map<String, List<Format>> formats = new LinkedHashMap<>();
        for (Line line : meaningfulLines(lines, source)) {
            String[] parts = line.text().split("\\s+");
            if (parts.length < 2) throw invalid(source, line, "ligne de format illisible, attendu « catégorie taille [taille ...] »");
            String category = parts[0];
            if (!CATEGORY.matcher(category).matches()) {
                throw invalid(source, line, "nom de catégorie en minuscules, chiffres, _ ou - (c'est un nom de dossier)");
            }
            if (formats.containsKey(category)) throw invalid(source, line, "catégorie " + category + " déjà définie");
            List<Format> allowed = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) allowed.add(parseFormat(parts[i], source, line));
            formats.put(category, List.copyOf(allowed));
        }
        if (formats.isEmpty()) throw new InvalidRulesException(source + " : aucune catégorie définie");
        return formats;
    }

    /**
     * Lit un format « largeurxhauteur » ou « largeurxhauteur*colonnesxlignes ». Une taille nulle est refusée : elle ne donnerait aucune image.
     *
     * @param text format écrit, par exemple 64x96 ou 48x48*6x2
     * @param source nom de la source, pour les messages
     * @param line ligne lue, pour les messages
     * @return le format
     * @throws InvalidRulesException si la taille est illisible, nulle ou trop grande pour un int
     */
    private static Format parseFormat(String text, String source, Line line) {
        Matcher m = FORMAT.matcher(text);
        if (!m.matches()) throw invalid(source, line, "taille illisible : " + text + " (ex. 64x96, ou 48x48*6x2 pour une planche)");
        Size frame;
        Size size;
        try {
            frame = new Size(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
            int columns = m.group(3) == null ? 1 : Integer.parseInt(m.group(3));
            int rows = m.group(4) == null ? 1 : Integer.parseInt(m.group(4));
            size = new Size(Math.multiplyExact(frame.width(), columns), Math.multiplyExact(frame.height(), rows));
        } catch (NumberFormatException | ArithmeticException e) {
            throw invalid(source, line, "taille trop grande : " + text);
        }
        if (size.width() == 0 || size.height() == 0) throw invalid(source, line, "taille nulle : " + text);
        return new Format(size, frame);
    }

    /**
     * Garde les lignes qui portent une règle : sans les lignes vides ni les commentaires (« # »).
     *
     * @param lines lignes brutes du fichier
     * @param source nom de la source, pour le message si la liste manque
     * @return les lignes utiles, numérotées comme dans le fichier
     */
    private static List<Line> meaningfulLines(List<String> lines, String source) {
        Objects.requireNonNull(lines, () -> source + " : lignes absentes");
        List<Line> meaningful = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i) == null ? "" : lines.get(i).strip();
            if (!text.isEmpty() && !text.startsWith("#")) meaningful.add(new Line(i + 1, text));
        }
        return meaningful;
    }

    /**
     * Prépare l'erreur d'une ligne mal écrite, avec de quoi la retrouver dans le fichier.
     *
     * @param source nom de la source
     * @param line ligne fautive
     * @param problem ce qui ne va pas
     * @return l'exception à lever
     */
    private static InvalidRulesException invalid(String source, Line line, String problem) {
        return new InvalidRulesException(source + ", ligne " + line.number() + " (« " + line.text() + " ») : " + problem);
    }

    /**
     * Dit si une couleur appartient à la palette, sans tenir compte de la casse.
     *
     * @param hex couleur #rrggbb
     * @return vrai si elle est dans la palette ; faux pour null
     */
    public boolean isPaletteColor(String hex) {
        return hex != null && palette.containsKey(hex.toLowerCase(Locale.ROOT));
    }

    /**
     * Catégories connues, dans l'ordre de art/formats.txt (c'est aussi l'ordre de traitement).
     *
     * @return vue non modifiable des catégories
     */
    public Set<String> categories() {
        return formats.keySet();
    }

    /**
     * Dit si une taille est permise pour une catégorie.
     *
     * @param category catégorie, nom du dossier sous art/svg
     * @param width largeur en unités du jeu
     * @param height hauteur en unités du jeu
     * @return vrai si la taille est listée pour cette catégorie ; faux pour une catégorie inconnue
     */
    public boolean isAllowedSize(String category, int width, int height) {
        return frameSize(category, width, height) != null;
    }

    /**
     * Donne la taille d'une case pour une texture de cette taille totale.
     *
     * @param category catégorie
     * @param width largeur totale en unités du jeu
     * @param height hauteur totale en unités du jeu
     * @return la taille d'une case (la taille totale pour une image seule), ou null si la taille n'est pas permise
     */
    Size frameSize(String category, int width, int height) {
        Size size = new Size(width, height);
        for (Format format : formatsOf(category)) {
            if (format.size().equals(size)) return format.frame();
        }
        return null;
    }

    /**
     * Tailles permises d'une catégorie, écrites pour un message d'erreur.
     *
     * @param category catégorie
     * @return par exemple « 64x96, 32x32 », ou « aucune » pour une catégorie inconnue
     */
    public String allowedSizes(String category) {
        List<Format> allowed = formatsOf(category);
        if (allowed.isEmpty()) return "aucune";
        return allowed.stream().map(Format::toString).collect(Collectors.joining(", "));
    }

    /**
     * Formats d'une catégorie, vide si elle est inconnue ou null.
     *
     * @param category catégorie
     * @return liste non modifiable des formats
     */
    private List<Format> formatsOf(String category) {
        return category == null ? List.of() : formats.getOrDefault(category, List.of());
    }
}
