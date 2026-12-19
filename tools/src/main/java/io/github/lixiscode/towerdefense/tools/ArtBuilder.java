package io.github.lixiscode.towerdefense.tools;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/**
 * Transforme art/svg/&lt;categorie&gt;/*.svg en assets/textures/&lt;categorie&gt;/*.png (2 pixels par
 * unité) après vérification par {@link SvgChecker}, puis refait les planches de art/apercu.
 * Lancer depuis la racine du projet : .\gradlew.bat tools:art [categorie ...] [--verifier]
 * <p>
 * Codes de sortie : 0 tout est conforme, 1 des fichiers sont à corriger, 2 l'outil n'a pas pu
 * travailler (règles illisibles, écriture impossible...).
 */
public final class ArtBuilder {
    /** Pixels par unité du jeu, comme l'interface (dessinée au double, affichée à moitié). */
    public static final int SCALE = 2;

    /** Code de sortie : tout est conforme. */
    private static final int EXIT_OK = 0;
    /** Code de sortie : au moins un fichier est à corriger. */
    private static final int EXIT_NOT_CONFORMING = 1;
    /** Code de sortie : l'outil n'a pas pu aller au bout. */
    private static final int EXIT_FAILURE = 2;
    /** Option qui vérifie sans rien écrire. */
    private static final String CHECK_ONLY_OPTION = "--verifier";

    /** Nom de fichier permis : il devient l'identifiant de la texture dans le jeu. */
    private static final Pattern FILE_NAME = Pattern.compile("[a-z0-9]+(_[a-z0-9]+)*\\.svg");
    private static final Color SHEET_BACKGROUND = new Color(0x1b1f2e);
    private static final Color CELL_GROUND = new Color(0x86c23a); // herbe-3, le sol le plus courant
    private static final Color CELL_PANEL = new Color(0x2e2b29); // fer-1, le fond des plaques
    private static final Color LABEL = new Color(0xf6f1e4);
    /** Catégorie dont les aperçus sont posés sur une plaque plutôt que sur l'herbe. */
    private static final String PANEL_CATEGORY = "interface";
    private static final int LABEL_FONT_SIZE = 13;

    /** Images par rangée d'une planche de catégorie. */
    private static final int PREVIEW_COLUMNS = 8;
    /** Largeur visée d'une planche de catégorie, en pixels : les grandes images passent à la ligne plus tôt. */
    private static final int PREVIEW_MAX_WIDTH = 1600;
    /** Marge autour d'une image dans sa case de planche. */
    private static final int PREVIEW_PADDING = 12;
    /** Hauteur réservée au nom sous chaque image. */
    private static final int PREVIEW_LABEL_HEIGHT = 20;
    /** Largeur minimale d'une case, pour que les noms longs tiennent. */
    private static final int PREVIEW_MIN_CELL_WIDTH = 140;
    /** Écart entre le fond coloré d'une case et son bord. */
    private static final int PREVIEW_CELL_MARGIN = 4;
    /** Distance entre le bas de la case et la ligne de base du nom. */
    private static final int PREVIEW_LABEL_BASELINE = 6;

    /** Images au plus par catégorie dans la vue d'ensemble, pour qu'elle reste lisible. */
    private static final int OVERVIEW_PER_ROW = 30;
    /** Largeur de la colonne des noms de catégorie. */
    private static final int OVERVIEW_LABEL_WIDTH = 110;
    /** Espace entre images et entre rangées. */
    private static final int OVERVIEW_GAP = 8;
    /** Hauteur minimale d'une rangée, pour la lisibilité du nom. */
    private static final int OVERVIEW_MIN_ROW_HEIGHT = 32;

    /** Dossier des SVG sources, un sous-dossier par catégorie. */
    private final Path svgRoot;
    /** Dossier des PNG lus par le jeu. */
    private final Path textureRoot;
    /** Dossier des planches d'aperçu. */
    private final Path previewRoot;
    /** Palette de la charte. */
    private final Path paletteFile;
    /** Tailles permises par catégorie. */
    private final Path formatsFile;

    /** Image rendue, avec son identifiant (le nom du fichier sans extension). */
    private record Sprite(String id, BufferedImage image) {
    }

    /** Rangée de la vue d'ensemble : une catégorie et ses premières images. */
    private record OverviewRow(String category, List<BufferedImage> images) {
    }

    /** Outil qui travaille depuis le dossier courant, qui doit être la racine du projet. */
    public ArtBuilder() {
        this(Paths.get(""));
    }

    /**
     * Outil qui travaille dans un autre dossier que le dossier courant (pour les tests).
     *
     * @param projectRoot racine du projet, qui contient art/ et assets/
     */
    ArtBuilder(Path projectRoot) {
        Objects.requireNonNull(projectRoot, "projectRoot");
        Path art = projectRoot.resolve("art");
        this.svgRoot = art.resolve("svg");
        this.previewRoot = art.resolve("apercu");
        this.paletteFile = art.resolve("palette.txt");
        this.formatsFile = art.resolve("formats.txt");
        this.textureRoot = projectRoot.resolve("assets").resolve("textures");
    }

    /**
     * Point d'entrée : les arguments sont des noms de catégorie (toutes si aucun) et l'option --verifier.
     * Termine la JVM avec un code de sortie (voir la description de la classe).
     *
     * @param args catégories et options
     */
    public static void main(String[] args) {
        boolean checkOnly = Arrays.asList(args).contains(CHECK_ONLY_OPTION);
        List<String> wanted = Arrays.stream(args).filter(a -> !a.startsWith("--")).collect(Collectors.toList());
        if (!Files.isDirectory(Paths.get("art"))) {
            System.err.println("Dossier art/ introuvable : lancer depuis la racine du projet.");
            System.exit(EXIT_FAILURE);
        }
        int exitCode;
        try {
            exitCode = new ArtBuilder().run(wanted, checkOnly) == 0 ? EXIT_OK : EXIT_NOT_CONFORMING;
        } catch (IOException | ArtRules.InvalidRulesException e) {
            // Erreur attendue (fichier absent, illisible, mal écrit) : son message suffit, sans trace de pile.
            System.err.println("Art : arrêt. " + e.getMessage());
            exitCode = EXIT_FAILURE;
        }
        System.exit(exitCode);
    }

    /**
     * Vérifie puis rend les catégories demandées et refait la vue d'ensemble.
     *
     * @param wanted catégories à traiter, toutes si la liste est vide
     * @param checkOnly vrai pour seulement vérifier, sans rien écrire
     * @return le nombre d'erreurs ; une catégorie en erreur n'est pas réécrite
     * @throws IOException si les règles ou un dossier sont illisibles, ou si une écriture échoue
     * @throws ArtRules.InvalidRulesException si art/palette.txt ou art/formats.txt est mal écrit
     */
    int run(List<String> wanted, boolean checkOnly) throws IOException {
        Objects.requireNonNull(wanted, "wanted");
        ArtRules rules = ArtRules.load(paletteFile, formatsFile);
        SvgChecker checker = new SvgChecker(rules);
        int errorCount = countUnknownCategories(wanted, rules.categories()) + countStrayFolders(rules.categories());
        for (String category : rules.categories()) {
            if (!wanted.isEmpty() && !wanted.contains(category)) continue;
            errorCount += buildCategory(category, rules, checker, checkOnly);
        }
        if (!checkOnly) writeOverview(rules);
        System.out.println(errorCount == 0 ? "Art : tout est conforme." : "Art : " + errorCount + " erreur(s).");
        return errorCount;
    }

    /**
     * Signale les catégories demandées en argument qui n'existent pas dans art/formats.txt.
     *
     * @param wanted catégories demandées
     * @param categories catégories connues
     * @return le nombre de catégories inconnues
     */
    private static int countUnknownCategories(List<String> wanted, Set<String> categories) {
        int errors = 0;
        for (String category : wanted) {
            if (!categories.contains(category)) {
                System.out.println("Catégorie inconnue : " + category + " (connues : " + categories + ")");
                errors++;
            }
        }
        return errors;
    }

    /**
     * Signale ce qui, dans art/svg, n'est pas le dossier d'une catégorie : ces fichiers ne
     * seraient jamais rendus et l'erreur passerait inaperçue.
     *
     * @param categories catégories connues
     * @return le nombre d'entrées en trop
     * @throws IOException si art/svg est illisible
     */
    private int countStrayFolders(Set<String> categories) throws IOException {
        int errors = 0;
        for (Path entry : listSorted(svgRoot)) {
            String name = entry.getFileName().toString();
            if (!Files.isDirectory(entry) || !categories.contains(name)) {
                errors += report(entry, "pas une catégorie de art/formats.txt");
            }
        }
        return errors;
    }

    /**
     * Vérifie et rend une catégorie. Rien n'est écrit si un seul de ses fichiers est en erreur,
     * pour ne jamais mélanger des textures neuves et anciennes.
     *
     * @param category catégorie à traiter
     * @param rules règles de la charte
     * @param checker vérificateur de la charte
     * @param checkOnly vrai pour seulement vérifier
     * @return le nombre d'erreurs de la catégorie
     * @throws IOException si le dossier est illisible ou si une écriture échoue
     */
    private int buildCategory(String category, ArtRules rules, SvgChecker checker, boolean checkOnly) throws IOException {
        List<Sprite> sprites = new ArrayList<>();
        int errors = 0;
        for (Path file : listSorted(svgRoot.resolve(category))) {
            String nameProblem = sourceNameProblem(file);
            errors += nameProblem != null ? report(file, nameProblem)
                : addSprite(file, category, rules, checker, sprites);
        }

        if (errors > 0) {
            System.out.println(category + " : " + errors + " erreur(s), textures de cette catégorie inchangées.");
            return errors;
        }
        if (checkOnly) {
            System.out.println(category + " : " + sprites.size() + " fichier(s) conforme(s).");
            return 0;
        }
        writeTextures(category, sprites);
        return 0;
    }

    /**
     * Dit ce qui cloche dans le nom ou le type d'une entrée du dossier d'une catégorie.
     *
     * @param file entrée du dossier
     * @return le problème à afficher, ou null si c'est un .svg bien nommé
     */
    private static String sourceNameProblem(Path file) {
        String name = file.getFileName().toString();
        if (Files.isDirectory(file) || !name.endsWith(".svg")) return "seuls des .svg, sans sous-dossier";
        if (!FILE_NAME.matcher(name).matches()) return "nom en minuscules, chiffres et _ (ex. tour_archer_n1.svg)";
        return null;
    }

    /**
     * Lit, vérifie et rend un SVG ; l'image n'est ajoutée à sprites que si tout s'est bien passé.
     *
     * @param source fichier SVG
     * @param category sa catégorie
     * @param rules règles de la charte
     * @param checker vérificateur de la charte
     * @param sprites liste où ajouter l'image rendue
     * @return le nombre d'erreurs du fichier, 0 s'il est conforme et rendu
     */
    private static int addSprite(Path source, String category, ArtRules rules, SvgChecker checker,
                                 List<Sprite> sprites) {
        String svg;
        try {
            svg = Files.readString(source, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return report(source, "lecture impossible, " + FileErrors.reason(e));
        }
        SvgChecker.Result result = checker.check(svg, category);
        if (!result.ok()) {
            for (String error : result.errors) report(source, error);
            return result.errors.size();
        }
        BufferedImage image;
        try {
            image = render(svg, source, result.width, result.height);
        } catch (RuntimeException e) {
            // Le fichier a passé la vérification mais le moteur le refuse : on le signale sans arrêter les autres.
            return report(source, "le moteur de rendu SVG a échoué (" + e + ")");
        }
        if (image == null) {
            return report(source, "le moteur de rendu SVG n'a pas pu le lire (voir l'avertissement de jsvg au-dessus)");
        }
        List<String> sheetErrors = checkSheet(image, rules.frameSize(category, result.width, result.height));
        for (String error : sheetErrors) report(source, error);
        if (sheetErrors.isEmpty()) sprites.add(new Sprite(idOf(source), image));
        return sheetErrors.size();
    }

    /**
     * Donne l'identifiant d'une texture : le nom de son fichier sans l'extension.
     *
     * @param file fichier .svg ou .png
     * @return l'identifiant
     */
    private static String idOf(Path file) {
        return file.getFileName().toString().replaceFirst("\\.[a-z]+$", "");
    }

    /**
     * Vérifie les cases d'une planche d'animation ; une image seule n'a rien à vérifier.
     *
     * @param image image rendue
     * @param frame taille d'une case, en unités du jeu
     * @return les problèmes trouvés
     */
    private static List<String> checkSheet(BufferedImage image, ArtRules.Size frame) {
        return isSheet(image, frame)
            ? SheetChecker.check(image, frame.width() * SCALE, frame.height() * SCALE) : List.of();
    }

    /**
     * Dit si une image rendue est une planche d'animation, donc plus grande qu'une case.
     *
     * @param image image rendue
     * @param frame taille d'une case en unités du jeu, ou null si la taille de l'image n'est plus permise
     * @return vrai pour une planche
     */
    private static boolean isSheet(BufferedImage image, ArtRules.Size frame) {
        return frame != null
            && (image.getWidth() > frame.width() * SCALE || image.getHeight() > frame.height() * SCALE);
    }

    /**
     * Écrit les PNG d'une catégorie, supprime ceux dont le SVG a disparu et refait sa planche.
     *
     * @param category catégorie
     * @param sprites images rendues, toutes conformes
     * @throws IOException si une écriture ou une suppression échoue
     */
    private void writeTextures(String category, List<Sprite> sprites) throws IOException {
        Path outDir = textureRoot.resolve(category);
        // Catégorie encore vide : ne pas créer de dossier de textures pour rien.
        if (sprites.isEmpty() && !Files.isDirectory(outDir)) {
            writePreview(category, sprites);
            return;
        }
        createDirectories(outDir);
        int written = 0;
        for (Sprite sprite : sprites) {
            if (writeIfChanged(outDir.resolve(sprite.id() + ".png"), sprite.image())) written++;
        }
        int removed = removeOrphans(outDir, sprites);
        writePreview(category, sprites);
        System.out.println(category + " : " + sprites.size() + " texture(s), " + written + " réécrite(s), "
            + removed + " supprimée(s) car leur SVG n'existe plus.");
    }

    /**
     * Rend un SVG déjà vérifié en image ARGB, à {@link #SCALE} pixels par unité.
     *
     * @param svg contenu du fichier
     * @param source fichier, pour résoudre ses références internes
     * @param width largeur en unités, strictement positive
     * @param height hauteur en unités, strictement positive
     * @return l'image, ou null si jsvg n'a pas pu lire le fichier
     */
    private static BufferedImage render(String svg, Path source, int width, int height) {
        SVGDocument document = new SVGLoader().load(
            new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)), source.toUri(), LoaderContext.createDefault());
        if (document == null) return null;
        BufferedImage image = new BufferedImage(width * SCALE, height * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            document.render((java.awt.Component) null, g, new ViewBox(0, 0, width * SCALE, height * SCALE));
        } finally {
            g.dispose();
        }
        return image;
    }

    /**
     * N'écrit que si le contenu change, pour ne pas salir git avec des fichiers identiques.
     *
     * @param target PNG à écrire
     * @param image image à encoder
     * @return vrai si le fichier a été écrit
     * @throws IOException si la lecture de l'ancien fichier ou l'écriture échoue
     */
    private static boolean writeIfChanged(Path target, BufferedImage image) throws IOException {
        byte[] data = encodePng(image);
        if (Files.exists(target) && Arrays.equals(readBytes(target), data)) return false;
        writeAtomically(target, data);
        return true;
    }

    /**
     * Supprime les PNG dont le SVG n'existe plus, pour que le jeu ne charge pas de texture fantôme.
     *
     * @param outDir dossier des textures de la catégorie
     * @param sprites images gardées
     * @return le nombre de fichiers supprimés
     * @throws IOException si le dossier est illisible ou une suppression échoue
     */
    private static int removeOrphans(Path outDir, List<Sprite> sprites) throws IOException {
        Set<String> kept = sprites.stream().map(s -> s.id() + ".png").collect(Collectors.toSet());
        int removed = 0;
        for (Path file : listSorted(outDir)) {
            String name = file.getFileName().toString();
            if (name.endsWith(".png") && !kept.contains(name)) {
                try {
                    Files.delete(file);
                } catch (IOException e) {
                    throw FileErrors.wrap(file, "suppression", e);
                }
                removed++;
            }
        }
        return removed;
    }

    /**
     * Planche d'une catégorie, au double de la taille du jeu, avec le nom sous chaque image.
     * Une catégorie vide n'a pas de planche : l'ancienne est supprimée.
     *
     * @param category catégorie
     * @param sprites images de la catégorie
     * @throws IOException si l'écriture ou la suppression échoue
     */
    private void writePreview(String category, List<Sprite> sprites) throws IOException {
        Path target = previewRoot.resolve(category + ".png");
        if (sprites.isEmpty()) {
            deleteIfExists(target);
            return;
        }
        int cellW = PREVIEW_MIN_CELL_WIDTH;
        int imageArea = 0;
        for (Sprite sprite : sprites) {
            cellW = Math.max(cellW, sprite.image().getWidth() + 2 * PREVIEW_PADDING);
            imageArea = Math.max(imageArea, sprite.image().getHeight() + 2 * PREVIEW_PADDING);
        }
        int cellH = imageArea + PREVIEW_LABEL_HEIGHT;
        int columns = Math.max(1, Math.min(PREVIEW_MAX_WIDTH / cellW, Math.min(PREVIEW_COLUMNS, sprites.size())));
        int rows = (sprites.size() + columns - 1) / columns;

        BufferedImage sheet = new BufferedImage(columns * cellW, rows * cellH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        try {
            prepareText(g);
            g.setColor(SHEET_BACKGROUND);
            g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            Color ground = PANEL_CATEGORY.equals(category) ? CELL_PANEL : CELL_GROUND;
            for (int i = 0; i < sprites.size(); i++) {
                Sprite sprite = sprites.get(i);
                int x = (i % columns) * cellW;
                int y = (i / columns) * cellH;
                g.setColor(ground);
                g.fillRect(x + PREVIEW_CELL_MARGIN, y + PREVIEW_CELL_MARGIN,
                    cellW - 2 * PREVIEW_CELL_MARGIN, imageArea - 2 * PREVIEW_CELL_MARGIN);
                g.drawImage(sprite.image(), x + (cellW - sprite.image().getWidth()) / 2,
                    y + (imageArea - sprite.image().getHeight()) / 2, null);
                drawCentered(g, sprite.id(), x + cellW / 2, y + cellH - PREVIEW_LABEL_BASELINE);
            }
        } finally {
            g.dispose();
        }
        writeAtomically(target, encodePng(sheet));
    }

    /**
     * Vue d'ensemble à la taille réelle du jeu (1 pixel par unité), une rangée par catégorie,
     * pour comparer les styles entre catégories. Refaite à partir des PNG, quelle que soit la
     * catégorie demandée. Une planche d'animation y est représentée par sa première image ; la page
     * animations.html, écrite en même temps, joue les planches.
     *
     * @param rules règles de la charte, pour l'ordre des catégories et la taille des cases
     * @throws IOException si un dossier de textures est illisible ou si l'écriture échoue
     */
    private void writeOverview(ArtRules rules) throws IOException {
        List<OverviewRow> rows = new ArrayList<>();
        List<AnimationPreview.Sheet> sheets = new ArrayList<>();
        for (String category : rules.categories()) {
            List<BufferedImage> images = new ArrayList<>();
            for (Sprite sprite : readTextures(textureRoot.resolve(category))) {
                BufferedImage image = sprite.image();
                ArtRules.Size frame = rules.frameSize(category, image.getWidth() / SCALE, image.getHeight() / SCALE);
                if (isSheet(image, frame)) {
                    int w = frame.width() * SCALE;
                    int h = frame.height() * SCALE;
                    sheets.add(new AnimationPreview.Sheet(category, sprite.id(), w, h,
                        image.getWidth() / w, image.getHeight() / h));
                    image = image.getSubimage(0, 0, w, h);
                }
                if (images.size() < OVERVIEW_PER_ROW) images.add(image);
            }
            if (!images.isEmpty()) rows.add(new OverviewRow(category, images));
        }
        writeAnimations(sheets);
        Path target = previewRoot.resolve("tout.png");
        if (rows.isEmpty()) {
            deleteIfExists(target);
        } else {
            writeAtomically(target, encodePng(drawOverview(rows)));
        }
    }

    /**
     * Écrit la page qui joue les animations, ou supprime l'ancienne s'il n'y a aucune planche.
     *
     * @param sheets planches à montrer
     * @throws IOException si l'écriture ou la suppression échoue
     */
    private void writeAnimations(List<AnimationPreview.Sheet> sheets) throws IOException {
        Path page = previewRoot.resolve("animations.html");
        if (sheets.isEmpty()) {
            deleteIfExists(page);
        } else {
            writeAtomically(page, AnimationPreview.html(sheets).getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Lit les textures d'une catégorie pour la vue d'ensemble. Un PNG illisible est
     * signalé puis sauté : la vue d'ensemble n'est qu'un aperçu et ne doit pas bloquer l'outil.
     *
     * @param dir dossier des textures de la catégorie (peut ne pas exister)
     * @return les textures lisibles, dans l'ordre des noms
     * @throws IOException si le dossier est illisible
     */
    private static List<Sprite> readTextures(Path dir) throws IOException {
        List<Sprite> images = new ArrayList<>();
        for (Path file : listSorted(dir)) {
            if (!file.getFileName().toString().endsWith(".png")) continue;
            try {
                BufferedImage image = ImageIO.read(file.toFile());
                if (image != null) {
                    images.add(new Sprite(idOf(file), image));
                } else {
                    System.out.println("Avertissement : " + FileErrors.display(file) + " n'est pas un PNG lisible,"
                        + " absent de la vue d'ensemble.");
                }
            } catch (IOException e) {
                System.out.println("Avertissement : " + FileErrors.display(file) + " illisible ("
                    + FileErrors.reason(e) + "), absent de la vue d'ensemble.");
            }
        }
        return images;
    }

    /**
     * Dessine la vue d'ensemble : nom de la catégorie à gauche, images alignées en bas à droite.
     *
     * @param rows rangées à dessiner, non vide
     * @return la planche
     */
    private static BufferedImage drawOverview(List<OverviewRow> rows) {
        int gap = OVERVIEW_GAP;
        int width = OVERVIEW_LABEL_WIDTH;
        int height = gap;
        List<Integer> rowHeights = new ArrayList<>();
        for (OverviewRow row : rows) {
            int w = OVERVIEW_LABEL_WIDTH;
            int h = OVERVIEW_MIN_ROW_HEIGHT;
            for (BufferedImage image : row.images()) {
                w += image.getWidth() / SCALE + gap;
                h = Math.max(h, image.getHeight() / SCALE);
            }
            width = Math.max(width, w + gap);
            rowHeights.add(h);
            height += h + 2 * gap;
        }

        BufferedImage sheet = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        try {
            prepareText(g);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setColor(CELL_GROUND);
            g.fillRect(0, 0, width, height);
            int y = gap;
            for (int r = 0; r < rows.size(); r++) {
                int rowH = rowHeights.get(r);
                g.setColor(SHEET_BACKGROUND);
                g.fillRect(0, y - gap / 2, OVERVIEW_LABEL_WIDTH - gap, rowH + gap);
                g.setColor(LABEL);
                g.drawString(rows.get(r).category(), 8, y + rowH / 2 + 5);
                int x = OVERVIEW_LABEL_WIDTH;
                for (BufferedImage image : rows.get(r).images()) {
                    int w = image.getWidth() / SCALE;
                    int h = image.getHeight() / SCALE;
                    // Alignées en bas, comme des unités posées sur le même sol.
                    g.drawImage(image, x, y + rowH - h, w, h, null);
                    x += w + gap;
                }
                y += rowH + 2 * gap;
            }
        } finally {
            g.dispose();
        }
        return sheet;
    }

    /**
     * Règle le texte lissé et la police des noms sur les planches.
     *
     * @param g contexte de dessin
     */
    private static void prepareText(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, LABEL_FONT_SIZE));
    }

    /**
     * Écrit un texte centré horizontalement, dans la couleur des noms.
     *
     * @param g contexte de dessin, police déjà réglée
     * @param text texte
     * @param centerX abscisse du centre
     * @param baseline ordonnée de la ligne de base
     */
    private static void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(LABEL);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }

    /**
     * Encode une image en PNG, en mémoire.
     *
     * @param image image à encoder
     * @return les octets du PNG
     * @throws IOException si la JVM n'a pas d'encodeur PNG (installation Java incomplète)
     */
    private static byte[] encodePng(BufferedImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "png", bytes)) throw new IOException("aucun encodeur PNG dans cette JVM");
        return bytes.toByteArray();
    }

    /**
     * Écrit dans un fichier voisin puis le renomme : deux rendus en parallèle ne lisent jamais un
     * PNG à moitié écrit. Si le disque ne sait pas renommer de façon atomique, le renommage simple
     * garde l'essentiel (jamais de fichier tronqué en cas d'échec d'écriture).
     *
     * @param target fichier final
     * @param data contenu
     * @throws IOException si l'écriture échoue ; le message nomme le fichier
     */
    private static void writeAtomically(Path target, byte[] data) throws IOException {
        Path dir = target.toAbsolutePath().getParent();
        createDirectories(dir);
        Path temp = null;
        try {
            temp = Files.createTempFile(dir, target.getFileName().toString(), ".tmp");
            Files.write(temp, data);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw FileErrors.wrap(target, "écriture", e);
        } finally {
            if (temp != null) Files.deleteIfExists(temp);
        }
    }

    /**
     * Liste un dossier, trié par nom pour des messages et des planches stables d'un lancement à l'autre.
     *
     * @param dir dossier à lister
     * @return ses entrées, ou une liste vide si le dossier n'existe pas
     * @throws IOException si le dossier existe mais ne peut pas être lu
     */
    private static List<Path> listSorted(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return List.of();
        try (Stream<Path> entries = Files.list(dir)) {
            return entries.sorted().collect(Collectors.toList());
        } catch (IOException e) {
            throw FileErrors.wrap(dir, "lecture du dossier", e);
        } catch (UncheckedIOException e) {
            throw FileErrors.wrap(dir, "lecture du dossier", e.getCause());
        }
    }

    /**
     * Lit un fichier entier en nommant le fichier en cas d'échec.
     *
     * @param file fichier à lire
     * @return son contenu
     * @throws IOException si la lecture échoue
     */
    private static byte[] readBytes(Path file) throws IOException {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw FileErrors.wrap(file, "lecture", e);
        }
    }

    /**
     * Crée un dossier et ses parents en nommant le dossier en cas d'échec.
     *
     * @param dir dossier à créer
     * @throws IOException si la création échoue (droit refusé, fichier du même nom...)
     */
    private static void createDirectories(Path dir) throws IOException {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw FileErrors.wrap(dir, "création du dossier", e);
        }
    }

    /**
     * Supprime un fichier s'il existe, en le nommant en cas d'échec.
     *
     * @param file fichier à supprimer
     * @throws IOException si la suppression échoue
     */
    private static void deleteIfExists(Path file) throws IOException {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw FileErrors.wrap(file, "suppression", e);
        }
    }

    /**
     * Affiche une erreur liée à un fichier, au format « chemin : problème ».
     *
     * @param file fichier en cause
     * @param problem ce qui ne va pas
     * @return 1, pour l'ajouter directement au compte des erreurs
     */
    private static int report(Path file, String problem) {
        System.out.println(FileErrors.display(file) + " : " + problem);
        return 1;
    }
}
