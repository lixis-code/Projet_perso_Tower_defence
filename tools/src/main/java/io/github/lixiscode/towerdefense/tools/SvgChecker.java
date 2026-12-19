package io.github.lixiscode.towerdefense.tools;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * Vérifie qu'un SVG respecte la charte (art/STYLE.md) : éléments permis, couleurs de la palette,
 * taille de la catégorie. Ne dit rien de l'esthétique, seulement de ce qui se contrôle.
 * <p>
 * Toutes les erreurs d'un fichier sont relevées d'un coup, pour qu'un dessinateur corrige tout
 * en une passe au lieu de relancer l'outil à chaque faute.
 */
public final class SvgChecker {
    /** Espace de noms SVG, exigé sur la racine pour que le moteur de rendu reconnaisse le fichier. */
    public static final String SVG_NS = "http://www.w3.org/2000/svg";

    /** Seuls éléments permis : des formes pleines, sans dégradé, filtre, texte ni image externe. */
    private static final Set<String> ALLOWED_ELEMENTS = Set.of(
        "svg", "g", "path", "circle", "ellipse", "rect", "polygon", "polyline", "line",
        "defs", "clipPath", "use", "title", "desc");
    /** Formes dont le remplissage par défaut serait noir si fill manque. */
    private static final Set<String> FILLED_SHAPES = Set.of(
        "path", "circle", "ellipse", "rect", "polygon", "polyline");
    /** Attributs qui portent une couleur, tous contrôlés contre la palette. */
    private static final Set<String> COLOR_ATTRIBUTES = Set.of(
        "fill", "stroke", "color", "stop-color", "flood-color", "lighting-color");
    /** Attributs qui permettraient de contourner le contrôle des couleurs ou d'ajouter des effets. */
    private static final Set<String> FORBIDDEN_ATTRIBUTES = Set.of("style", "class", "filter", "mask");
    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final Pattern INTEGER = Pattern.compile("\\d+");
    /** viewBox attendu « 0 0 largeur hauteur », séparé par espaces ou virgules. */
    private static final Pattern VIEW_BOX = Pattern.compile("\\s*0\\s*[ ,]\\s*0\\s*[ ,]\\s*(\\d+)\\s*[ ,]\\s*(\\d+)\\s*");
    /** Noir pur : réservé à l'ombre portée au sol, toujours translucide. */
    private static final String SHADOW = "#000000";
    /** Au-delà, le noir ne se lit plus comme une ombre mais comme un aplat. */
    private static final double SHADOW_MAX_OPACITY = 0.5;
    /** Taille renvoyée quand celle du fichier est illisible. */
    private static final ArtRules.Size NO_SIZE = new ArtRules.Size(0, 0);

    /** Palette et tailles contre lesquelles vérifier. */
    private final ArtRules rules;

    /**
     * @param rules règles de la charte
     * @throws NullPointerException si rules est null
     */
    public SvgChecker(ArtRules rules) {
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    /** Résultat : taille lue (0 si illisible) et liste des erreurs, vide si le fichier est conforme. */
    public static final class Result {
        /** Largeur lue en unités du jeu, 0 si illisible. */
        public final int width;
        /** Hauteur lue en unités du jeu, 0 si illisible. */
        public final int height;
        /** Erreurs, chacune prête à afficher après le nom du fichier ; liste non modifiable. */
        public final List<String> errors;

        /**
         * @param size taille lue
         * @param errors erreurs relevées
         */
        Result(ArtRules.Size size, List<String> errors) {
            this.width = size.width();
            this.height = size.height();
            this.errors = List.copyOf(errors);
        }

        /**
         * @return vrai si aucune erreur n'a été relevée
         */
        public boolean ok() {
            return errors.isEmpty();
        }
    }

    /**
     * Vérifie un SVG pour une catégorie. Ne lève pas d'exception pour un fichier fautif :
     * tout problème du fichier, XML cassé compris, devient une erreur du résultat.
     *
     * @param svg contenu du fichier
     * @param category catégorie, qui fixe les tailles permises
     * @return la taille lue et les erreurs
     * @throws NullPointerException si svg ou category est null (erreur de programmation)
     */
    public Result check(String svg, String category) {
        Objects.requireNonNull(svg, "svg");
        Objects.requireNonNull(category, "category");
        List<String> errors = new ArrayList<>();
        Document document;
        try {
            document = parse(svg);
        } catch (ParserConfigurationException | SAXException | IOException e) {
            errors.add("XML illisible : " + messageOf(e));
            return new Result(NO_SIZE, errors);
        }
        Element root = document.getDocumentElement();
        if (!"svg".equals(root.getLocalName()) || !SVG_NS.equals(root.getNamespaceURI())) {
            errors.add("la racine doit être <svg xmlns=\"" + SVG_NS + "\">");
            return new Result(NO_SIZE, errors);
        }

        ArtRules.Size size = readSize(root, category, errors);
        if (!hasTitle(root)) {
            errors.add("ajouter en premier enfant <title>description en français</title>"
                + " (ex. « Tour d'archer, niveau 1 ») : c'est le catalogue des textures");
        }
        checkElement(root, errors, false);
        return new Result(size, errors);
    }

    /**
     * Lit width, height et viewBox de la racine et vérifie que la taille est permise.
     * Les trois doivent concorder : le moteur de rendu se fie au viewBox, le jeu à width et height.
     *
     * @param root racine svg
     * @param category catégorie du fichier
     * @param errors liste où ajouter les erreurs
     * @return la taille lue, ou 0x0 si width, height ou viewBox est illisible
     */
    private ArtRules.Size readSize(Element root, String category, List<String> errors) {
        String w = root.getAttribute("width").strip();
        String h = root.getAttribute("height").strip();
        if (!INTEGER.matcher(w).matches() || !INTEGER.matcher(h).matches()) {
            errors.add("width et height doivent être des entiers sans unité (ex. width=\"64\")");
            return NO_SIZE;
        }
        Matcher viewBox = VIEW_BOX.matcher(root.getAttribute("viewBox"));
        if (!viewBox.matches()) {
            errors.add("viewBox doit valoir \"0 0 " + w + " " + h + "\"");
            return NO_SIZE;
        }
        int width = toInt(w);
        int height = toInt(h);
        if (width < 0 || height < 0) {
            errors.add("width et height bien trop grands : " + w + "x" + h);
            return NO_SIZE;
        }
        ArtRules.Size size = new ArtRules.Size(width, height);
        if (toInt(viewBox.group(1)) != width || toInt(viewBox.group(2)) != height) {
            errors.add("viewBox doit valoir \"0 0 " + w + " " + h + "\", comme width et height");
        } else if (!rules.isAllowedSize(category, width, height)) {
            errors.add("taille " + size + " non permise pour " + category
                + " (permises : " + rules.allowedSizes(category) + ")");
        }
        return size;
    }

    /**
     * Vérifie un élément puis ses enfants : élément permis, attributs, couleur obligatoire.
     *
     * @param element élément à vérifier
     * @param errors liste où ajouter les erreurs
     * @param insideDefinitions vrai sous defs ou clipPath, où les formes ne sont pas dessinées telles quelles
     */
    private void checkElement(Element element, List<String> errors, boolean insideDefinitions) {
        String name = element.getLocalName();
        if (!SVG_NS.equals(element.getNamespaceURI()) || !ALLOWED_ELEMENTS.contains(name)) {
            errors.add("élément <" + element.getTagName() + "> interdit" + forbiddenElementHint(name));
            return;
        }
        checkAttributes(element, errors);

        boolean definitions = insideDefinitions || "defs".equals(name) || "clipPath".equals(name);
        if (!definitions) checkPaintIsSet(element, errors);

        for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) checkElement((Element) child, errors, definitions);
        }
    }

    /**
     * Précise pourquoi un élément est interdit quand c'est un piège courant (dégradé, filtre, texte).
     *
     * @param name nom local de l'élément, éventuellement null
     * @return l'explication à ajouter au message, ou une chaîne vide
     */
    private static String forbiddenElementHint(String name) {
        boolean common = name != null && (name.contains("Gradient") || name.equals("filter") || name.equals("text"));
        return common ? " (pas de dégradé, filtre ni texte : voir art/STYLE.md)" : "";
    }

    /**
     * Vérifie les attributs d'un élément : ni style ni classe, couleurs de la palette, liens internes.
     *
     * @param element élément à vérifier
     * @param errors liste où ajouter les erreurs
     */
    private void checkAttributes(Element element, List<String> errors) {
        String name = element.getLocalName();
        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Attr attribute = (Attr) attributes.item(i);
            String attributeName = attribute.getLocalName() != null ? attribute.getLocalName() : attribute.getName();
            String value = attribute.getValue().strip();
            if (FORBIDDEN_ATTRIBUTES.contains(attributeName)) {
                errors.add("<" + name + "> : attribut " + attributeName + " interdit, utiliser fill et stroke");
            } else if (COLOR_ATTRIBUTES.contains(attributeName)) {
                checkColor(element, attributeName, value, errors);
            } else if ("href".equals(attributeName) && !value.startsWith("#")) {
                // Un lien vers un autre fichier rendrait la texture dépendante du disque.
                errors.add("<" + name + "> : href doit viser un élément du fichier (#id), pas " + value);
            }
        }
    }

    /**
     * Exige une couleur explicite là où SVG en choisirait une par défaut : noir pour une forme
     * sans fill, rien du tout pour une ligne sans stroke.
     *
     * @param element élément dessiné (hors defs et clipPath)
     * @param errors liste où ajouter les erreurs
     */
    private static void checkPaintIsSet(Element element, List<String> errors) {
        String name = element.getLocalName();
        if (FILLED_SHAPES.contains(name) && inherited(element, "fill") == null) {
            errors.add("<" + name + describeId(element) + "> sans fill : ajouter fill=\"#...\" ou fill=\"none\""
                + " (sinon il serait noir)");
        }
        if ("line".equals(name) && inherited(element, "stroke") == null) {
            errors.add("<line" + describeId(element) + "> sans stroke : elle serait invisible");
        }
    }

    /**
     * Vérifie une couleur : « none », ou une couleur de la palette en #rrggbb ; le noir doit rester translucide.
     *
     * @param element élément qui porte la couleur
     * @param attribute nom de l'attribut (fill, stroke...)
     * @param value valeur sans espaces autour
     * @param errors liste où ajouter les erreurs
     */
    private void checkColor(Element element, String attribute, String value, List<String> errors) {
        if ("none".equals(value)) return;
        String where = "<" + element.getLocalName() + describeId(element) + "> " + attribute + "=\"" + value + "\"";
        if (!HEX.matcher(value).matches()) {
            errors.add(where + " : écrire une couleur de la palette en #rrggbb");
        } else if (!rules.isPaletteColor(value)) {
            errors.add(where + " : couleur hors de art/palette.txt");
        } else if (SHADOW.equalsIgnoreCase(value) && effectiveOpacity(element, attribute) > SHADOW_MAX_OPACITY) {
            errors.add(where + " : #000000 est réservé à l'ombre portée, avec opacity=\"0.25\"");
        }
    }

    /**
     * Opacité réellement vue : produit des opacités de l'élément et de ses parents
     * (opacity, et fill-opacity ou stroke-opacity selon l'attribut).
     *
     * @param element élément qui porte la couleur
     * @param colorAttribute « stroke » pour le contour, sinon remplissage
     * @return l'opacité entre 0 et 1 (au-delà si le fichier écrit des valeurs hors bornes)
     */
    private static double effectiveOpacity(Element element, String colorAttribute) {
        String specific = "stroke".equals(colorAttribute) ? "stroke-opacity" : "fill-opacity";
        double opacity = 1;
        for (Node node = element; node instanceof Element; node = node.getParentNode()) {
            Element e = (Element) node;
            opacity *= opacityOf(e.getAttribute("opacity"));
            opacity *= opacityOf(e.getAttribute(specific));
        }
        return opacity;
    }

    /**
     * Lit une opacité. Absente ou illisible, elle vaut 1 comme pour le moteur de rendu, ce qui
     * fait refuser une ombre noire dont l'opacité serait mal écrite.
     *
     * @param value valeur de l'attribut, éventuellement vide
     * @return l'opacité lue, ou 1
     */
    private static double opacityOf(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /**
     * Dit si la racine a un titre non vide : il décrit la texture dans les catalogues.
     *
     * @param root racine svg
     * @return vrai si le premier title enfant direct contient du texte
     */
    private static boolean hasTitle(Element root) {
        for (Node child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element && "title".equals(child.getLocalName())) {
                return !child.getTextContent().isBlank();
            }
        }
        return false;
    }

    /**
     * Valeur d'un attribut sur l'élément ou, à défaut, sur le plus proche parent qui le porte,
     * comme l'héritage de fill et stroke en SVG.
     *
     * @param element élément de départ
     * @param attribute nom de l'attribut
     * @return la valeur héritée, ou null si aucun ancêtre ne la donne
     */
    private static String inherited(Element element, String attribute) {
        for (Node node = element; node instanceof Element; node = node.getParentNode()) {
            Element e = (Element) node;
            if (e.hasAttribute(attribute)) return e.getAttribute(attribute);
        }
        return null;
    }

    /**
     * Ajoute l'identifiant de l'élément au message, pour le retrouver dans le fichier.
     *
     * @param element élément en cause
     * @return « id="..." » précédé d'une espace, ou une chaîne vide sans identifiant
     */
    private static String describeId(Element element) {
        String id = element.getAttribute("id");
        return id.isEmpty() ? "" : " id=\"" + id + "\"";
    }

    /**
     * Entier positif déjà validé par {@link #INTEGER}.
     *
     * @param digits chiffres seuls
     * @return la valeur, ou -1 si elle dépasse un int
     */
    private static int toInt(String digits) {
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Message d'une erreur d'analyse, jamais « null ».
     *
     * @param error erreur levée par le parseur
     * @return son message, ou son type s'il n'en a pas
     */
    private static String messageOf(Exception error) {
        return error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
    }

    /**
     * Analyse le XML sans DTD ni entité externe : un fichier ne peut rien lire d'autre sur le disque.
     *
     * @param svg contenu du fichier
     * @return le document
     * @throws ParserConfigurationException si le parseur de la JVM ne permet pas ces protections
     * @throws SAXException si le XML est mal formé ou contient une DTD
     * @throws IOException en cas d'erreur de lecture (improbable, la source est en mémoire)
     */
    static Document parse(String svg) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(null);
        return builder.parse(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
    }
}
