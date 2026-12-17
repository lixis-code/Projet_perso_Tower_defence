package io.github.lixiscode.towerdefense.tools;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * Vérifie qu'un SVG respecte la charte (art/STYLE.md) : éléments permis, couleurs de la palette,
 * taille de la catégorie. Ne dit rien de l'esthétique, seulement de ce qui se contrôle.
 */
public final class SvgChecker {
    public static final String SVG_NS = "http://www.w3.org/2000/svg";

    private static final Set<String> ALLOWED_ELEMENTS = Set.of(
        "svg", "g", "path", "circle", "ellipse", "rect", "polygon", "polyline", "line",
        "defs", "clipPath", "use", "title", "desc");
    private static final Set<String> FILLED_SHAPES = Set.of(
        "path", "circle", "ellipse", "rect", "polygon", "polyline");
    private static final Set<String> COLOR_ATTRIBUTES = Set.of(
        "fill", "stroke", "color", "stop-color", "flood-color", "lighting-color");
    private static final Set<String> FORBIDDEN_ATTRIBUTES = Set.of("style", "class", "filter", "mask");
    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final Pattern INTEGER = Pattern.compile("\\d+");
    private static final Pattern VIEW_BOX = Pattern.compile("\\s*0\\s*[ ,]\\s*0\\s*[ ,]\\s*(\\d+)\\s*[ ,]\\s*(\\d+)\\s*");
    private static final String SHADOW = "#000000";
    private static final double SHADOW_MAX_OPACITY = 0.5;

    private final ArtRules rules;

    public SvgChecker(ArtRules rules) {
        this.rules = rules;
    }

    /** Résultat : taille lue (0 si illisible) et liste des erreurs, vide si le fichier est conforme. */
    public static final class Result {
        public final int width;
        public final int height;
        public final List<String> errors;

        Result(int width, int height, List<String> errors) {
            this.width = width;
            this.height = height;
            this.errors = errors;
        }

        public boolean ok() {
            return errors.isEmpty();
        }
    }

    public Result check(String svg, String category) {
        List<String> errors = new ArrayList<>();
        Document document;
        try {
            document = parse(svg);
        } catch (Exception e) {
            errors.add("XML illisible : " + e.getMessage());
            return new Result(0, 0, errors);
        }
        Element root = document.getDocumentElement();
        if (!"svg".equals(root.getLocalName()) || !SVG_NS.equals(root.getNamespaceURI())) {
            errors.add("la racine doit être <svg xmlns=\"" + SVG_NS + "\">");
            return new Result(0, 0, errors);
        }

        int width = 0;
        int height = 0;
        String w = root.getAttribute("width").strip();
        String h = root.getAttribute("height").strip();
        Matcher viewBox = VIEW_BOX.matcher(root.getAttribute("viewBox"));
        if (!INTEGER.matcher(w).matches() || !INTEGER.matcher(h).matches()) {
            errors.add("width et height doivent être des entiers sans unité (ex. width=\"64\")");
        } else if (!viewBox.matches()) {
            errors.add("viewBox doit valoir \"0 0 " + w + " " + h + "\"");
        } else {
            width = Integer.parseInt(w);
            height = Integer.parseInt(h);
            if (Integer.parseInt(viewBox.group(1)) != width || Integer.parseInt(viewBox.group(2)) != height) {
                errors.add("viewBox doit valoir \"0 0 " + w + " " + h + "\", comme width et height");
            } else if (!rules.isAllowedSize(category, width, height)) {
                errors.add("taille " + width + "x" + height + " non permise pour " + category
                    + " (permises : " + rules.allowedSizes(category) + ")");
            }
        }

        if (!hasTitle(root)) {
            errors.add("ajouter en premier enfant <title>description en français</title>"
                + " (ex. « Tour d'archer, niveau 1 ») : c'est le catalogue des textures");
        }

        checkElement(root, errors, false);
        return new Result(width, height, errors);
    }

    private void checkElement(Element element, List<String> errors, boolean insideDefinitions) {
        String name = element.getLocalName();
        if (!SVG_NS.equals(element.getNamespaceURI()) || !ALLOWED_ELEMENTS.contains(name)) {
            errors.add("élément <" + element.getTagName() + "> interdit"
                + (name != null && (name.contains("Gradient") || name.equals("filter") || name.equals("text"))
                    ? " (pas de dégradé, filtre ni texte : voir art/STYLE.md)" : ""));
            return;
        }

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
                errors.add("<" + name + "> : href doit viser un élément du fichier (#id), pas " + value);
            }
        }

        boolean definitions = insideDefinitions || "defs".equals(name) || "clipPath".equals(name);
        if (!definitions) {
            if (FILLED_SHAPES.contains(name) && inherited(element, "fill") == null) {
                errors.add("<" + name + describeId(element) + "> sans fill : ajouter fill=\"#...\" ou fill=\"none\""
                    + " (sinon il serait noir)");
            }
            if ("line".equals(name) && inherited(element, "stroke") == null) {
                errors.add("<line" + describeId(element) + "> sans stroke : elle serait invisible");
            }
        }

        for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element) checkElement((Element) child, errors, definitions);
        }
    }

    private void checkColor(Element element, String attribute, String value, List<String> errors) {
        String where = "<" + element.getLocalName() + describeId(element) + "> " + attribute + "=\"" + value + "\"";
        if ("none".equals(value)) return;
        if (!HEX.matcher(value).matches()) {
            errors.add(where + " : écrire une couleur de la palette en #rrggbb");
            return;
        }
        if (!rules.isPaletteColor(value)) {
            errors.add(where + " : couleur hors de art/palette.txt");
            return;
        }
        if (SHADOW.equalsIgnoreCase(value) && effectiveOpacity(element, attribute) > SHADOW_MAX_OPACITY) {
            errors.add(where + " : #000000 est réservé à l'ombre portée, avec opacity=\"0.25\"");
        }
    }

    /** Produit des opacités de l'élément et de ses parents (opacity et fill- ou stroke-opacity). */
    private static double effectiveOpacity(Element element, String colorAttribute) {
        String specific = "stroke".equals(colorAttribute) ? "stroke-opacity" : "fill-opacity";
        double opacity = 1;
        for (Node node = element; node instanceof Element; node = node.getParentNode()) {
            Element e = (Element) node;
            opacity *= number(e.getAttribute("opacity"));
            opacity *= number(e.getAttribute(specific));
        }
        return opacity;
    }

    private static double number(String value) {
        if (value == null || value.isBlank()) return 1;
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private static boolean hasTitle(Element root) {
        for (Node child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element && "title".equals(child.getLocalName())) {
                return !child.getTextContent().isBlank();
            }
        }
        return false;
    }

    private static String inherited(Element element, String attribute) {
        for (Node node = element; node instanceof Element; node = node.getParentNode()) {
            Element e = (Element) node;
            if (e.hasAttribute(attribute)) return e.getAttribute(attribute);
        }
        return null;
    }

    private static String describeId(Element element) {
        String id = element.getAttribute("id");
        return id.isEmpty() ? "" : " id=\"" + id + "\"";
    }

    /** Parseur sans DTD ni entité externe : un fichier ne peut rien lire d'autre sur le disque. */
    static Document parse(String svg) throws Exception {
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
