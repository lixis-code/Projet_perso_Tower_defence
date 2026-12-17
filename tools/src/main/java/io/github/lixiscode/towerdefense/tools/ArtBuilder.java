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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/**
 * Transforme art/svg/&lt;categorie&gt;/*.svg en assets/textures/&lt;categorie&gt;/*.png (2 pixels par
 * unité) après vérification par {@link SvgChecker}, puis refait les planches de art/apercu.
 * Lancer depuis la racine du projet : .\gradlew.bat tools:art [categorie ...] [--verifier]
 */
public final class ArtBuilder {
    /** Pixels par unité du jeu, comme l'interface (dessinée au double, affichée à moitié). */
    public static final int SCALE = 2;

    private static final Pattern FILE_NAME = Pattern.compile("[a-z0-9]+(_[a-z0-9]+)*\\.svg");
    private static final Color SHEET_BACKGROUND = new Color(0x1b1f2e);
    private static final Color CELL_GROUND = new Color(0x86c23a); // herbe-3, le sol le plus courant
    private static final Color CELL_PANEL = new Color(0x2e2b29); // fer-1, le fond des plaques
    private static final Color LABEL = new Color(0xf6f1e4);
    private static final int PREVIEW_COLUMNS = 8;
    private static final int OVERVIEW_PER_ROW = 12;

    private final Path svgRoot = Paths.get("art", "svg");
    private final Path textureRoot = Paths.get("assets", "textures");
    private final Path previewRoot = Paths.get("art", "apercu");

    public static void main(String[] args) throws IOException {
        boolean checkOnly = Arrays.asList(args).contains("--verifier");
        List<String> wanted = Arrays.stream(args).filter(a -> !a.startsWith("--")).collect(Collectors.toList());
        if (!Files.isDirectory(Paths.get("art"))) {
            System.err.println("Dossier art/ introuvable : lancer depuis la racine du projet.");
            System.exit(2);
        }
        int errors = new ArtBuilder().run(wanted, checkOnly);
        System.exit(errors == 0 ? 0 : 1);
    }

    /** Renvoie le nombre d'erreurs ; une catégorie en erreur n'est pas réécrite. */
    int run(List<String> wanted, boolean checkOnly) throws IOException {
        ArtRules rules = ArtRules.load(Paths.get("art", "palette.txt"), Paths.get("art", "formats.txt"));
        SvgChecker checker = new SvgChecker(rules);
        int errorCount = 0;

        for (String category : wanted) {
            if (!rules.categories().contains(category)) {
                System.out.println("Catégorie inconnue : " + category + " (connues : " + rules.categories() + ")");
                errorCount++;
            }
        }
        if (Files.isDirectory(svgRoot)) {
            try (Stream<Path> dirs = Files.list(svgRoot)) {
                for (Path dir : dirs.collect(Collectors.toList())) {
                    String name = dir.getFileName().toString();
                    if (!Files.isDirectory(dir) || !rules.categories().contains(name)) {
                        System.out.println("art/svg/" + name + " : pas une catégorie de art/formats.txt");
                        errorCount++;
                    }
                }
            }
        }

        for (String category : rules.categories()) {
            if (!wanted.isEmpty() && !wanted.contains(category)) continue;
            errorCount += buildCategory(category, checker, checkOnly);
        }
        if (!checkOnly) writeOverview(rules);
        System.out.println(errorCount == 0 ? "Art : tout est conforme." : "Art : " + errorCount + " erreur(s).");
        return errorCount;
    }

    private int buildCategory(String category, SvgChecker checker, boolean checkOnly) throws IOException {
        Path sourceDir = svgRoot.resolve(category);
        List<Path> sources = new ArrayList<>();
        int errors = 0;
        if (Files.isDirectory(sourceDir)) {
            try (Stream<Path> files = Files.list(sourceDir)) {
                for (Path file : files.sorted().collect(Collectors.toList())) {
                    String name = file.getFileName().toString();
                    if (Files.isDirectory(file) || !name.endsWith(".svg")) {
                        System.out.println(display(file) + " : seuls des .svg, sans sous-dossier");
                        errors++;
                    } else if (!FILE_NAME.matcher(name).matches()) {
                        System.out.println(display(file) + " : nom en minuscules, chiffres et _ (ex. tour_archer_n1.svg)");
                        errors++;
                    } else {
                        sources.add(file);
                    }
                }
            }
        }

        List<Sprite> sprites = new ArrayList<>();
        for (Path source : sources) {
            String svg = Files.readString(source, StandardCharsets.UTF_8);
            SvgChecker.Result result = checker.check(svg, category);
            if (!result.ok()) {
                for (String error : result.errors) System.out.println(display(source) + " : " + error);
                errors += result.errors.size();
                continue;
            }
            String id = source.getFileName().toString().replaceFirst("\\.svg$", "");
            BufferedImage image = render(svg, source, result.width, result.height);
            if (image == null) {
                System.out.println(display(source) + " : le moteur de rendu SVG n'a pas pu le lire"
                    + " (voir l'avertissement de jsvg au-dessus)");
                errors++;
                continue;
            }
            sprites.add(new Sprite(id, image));
        }

        if (errors > 0) {
            System.out.println(category + " : " + errors + " erreur(s), textures de cette catégorie inchangées.");
            return errors;
        }
        if (checkOnly) {
            System.out.println(category + " : " + sprites.size() + " fichier(s) conforme(s).");
            return 0;
        }

        Path outDir = textureRoot.resolve(category);
        if (sprites.isEmpty() && !Files.isDirectory(outDir)) {
            writePreview(category, sprites);
            return 0;
        }
        Files.createDirectories(outDir);
        int written = 0;
        for (Sprite sprite : sprites) {
            if (writeIfChanged(outDir.resolve(sprite.id + ".png"), sprite.image)) written++;
        }
        int removed = removeOrphans(outDir, sprites);
        writePreview(category, sprites);
        System.out.println(category + " : " + sprites.size() + " texture(s), " + written + " réécrite(s), "
            + removed + " supprimée(s) car leur SVG n'existe plus.");
        return 0;
    }

    private static BufferedImage render(String svg, Path source, int width, int height) throws IOException {
        SVGDocument document = new SVGLoader().load(
            new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)), source.toUri(), LoaderContext.createDefault());
        if (document == null) return null;
        BufferedImage image = new BufferedImage(width * SCALE, height * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        document.render((java.awt.Component) null, g, new ViewBox(0, 0, width * SCALE, height * SCALE));
        g.dispose();
        return image;
    }

    /** N'écrit que si le contenu change, pour ne pas salir git avec des fichiers identiques. */
    private static boolean writeIfChanged(Path target, BufferedImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        byte[] data = bytes.toByteArray();
        if (Files.exists(target) && Arrays.equals(Files.readAllBytes(target), data)) return false;
        writeAtomically(target, data);
        return true;
    }

    private static int removeOrphans(Path outDir, List<Sprite> sprites) throws IOException {
        List<String> kept = sprites.stream().map(s -> s.id + ".png").collect(Collectors.toList());
        int removed = 0;
        try (Stream<Path> files = Files.list(outDir)) {
            for (Path file : files.collect(Collectors.toList())) {
                String name = file.getFileName().toString();
                if (name.endsWith(".png") && !kept.contains(name)) {
                    Files.delete(file);
                    removed++;
                }
            }
        }
        return removed;
    }

    /** Planche d'une catégorie, au double de la taille du jeu, avec le nom sous chaque image. */
    private void writePreview(String category, List<Sprite> sprites) throws IOException {
        Path target = previewRoot.resolve(category + ".png");
        if (sprites.isEmpty()) {
            Files.deleteIfExists(target);
            return;
        }
        int cellW = 0;
        int cellH = 0;
        for (Sprite sprite : sprites) {
            cellW = Math.max(cellW, sprite.image.getWidth());
            cellH = Math.max(cellH, sprite.image.getHeight());
        }
        int pad = 12;
        int labelH = 20;
        cellW = Math.max(cellW + 2 * pad, 140);
        cellH += 2 * pad + labelH;
        int columns = Math.min(PREVIEW_COLUMNS, sprites.size());
        int rows = (sprites.size() + columns - 1) / columns;
        BufferedImage sheet = new BufferedImage(columns * cellW, rows * cellH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        prepareText(g);
        g.setColor(SHEET_BACKGROUND);
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        Color ground = "interface".equals(category) ? CELL_PANEL : CELL_GROUND;
        for (int i = 0; i < sprites.size(); i++) {
            Sprite sprite = sprites.get(i);
            int x = (i % columns) * cellW;
            int y = (i / columns) * cellH;
            g.setColor(ground);
            g.fillRect(x + 4, y + 4, cellW - 8, cellH - labelH - 8);
            int imageArea = cellH - labelH;
            g.drawImage(sprite.image, x + (cellW - sprite.image.getWidth()) / 2,
                y + (imageArea - sprite.image.getHeight()) / 2, null);
            drawCentered(g, sprite.id, x + cellW / 2, y + cellH - 6);
        }
        g.dispose();
        Files.createDirectories(previewRoot);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(sheet, "png", bytes);
        writeAtomically(target, bytes.toByteArray());
    }

    /**
     * Vue d'ensemble à la taille réelle du jeu (1 pixel par unité), une rangée par catégorie,
     * pour comparer les styles entre catégories. Refaite à partir des PNG, quelle que soit la
     * catégorie demandée.
     */
    private void writeOverview(ArtRules rules) throws IOException {
        List<String> names = new ArrayList<>();
        List<List<BufferedImage>> rows = new ArrayList<>();
        for (String category : rules.categories()) {
            Path dir = textureRoot.resolve(category);
            if (!Files.isDirectory(dir)) continue;
            List<BufferedImage> images = new ArrayList<>();
            try (Stream<Path> files = Files.list(dir)) {
                for (Path file : files.sorted().collect(Collectors.toList())) {
                    if (images.size() >= OVERVIEW_PER_ROW) break;
                    if (!file.getFileName().toString().endsWith(".png")) continue;
                    BufferedImage image = ImageIO.read(file.toFile());
                    if (image != null) images.add(image);
                }
            }
            if (!images.isEmpty()) {
                names.add(category);
                rows.add(images);
            }
        }
        Path target = previewRoot.resolve("tout.png");
        if (rows.isEmpty()) {
            Files.deleteIfExists(target);
            return;
        }
        int labelW = 110;
        int gap = 8;
        int width = labelW;
        int height = gap;
        List<Integer> rowHeights = new ArrayList<>();
        for (List<BufferedImage> row : rows) {
            int w = labelW;
            int h = 32;
            for (BufferedImage image : row) {
                w += image.getWidth() / SCALE + gap;
                h = Math.max(h, image.getHeight() / SCALE);
            }
            width = Math.max(width, w + gap);
            rowHeights.add(h);
            height += h + 2 * gap;
        }
        BufferedImage sheet = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        prepareText(g);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setColor(CELL_GROUND);
        g.fillRect(0, 0, width, height);
        int y = gap;
        for (int r = 0; r < rows.size(); r++) {
            int rowH = rowHeights.get(r);
            g.setColor(SHEET_BACKGROUND);
            g.fillRect(0, y - gap / 2, labelW - gap, rowH + gap);
            g.setColor(LABEL);
            g.drawString(names.get(r), 8, y + rowH / 2 + 5);
            int x = labelW;
            for (BufferedImage image : rows.get(r)) {
                int w = image.getWidth() / SCALE;
                int h = image.getHeight() / SCALE;
                // Alignées en bas, comme des unités posées sur le même sol.
                g.drawImage(image, x, y + rowH - h, w, h, null);
                x += w + gap;
            }
            y += rowH + 2 * gap;
        }
        g.dispose();
        Files.createDirectories(previewRoot);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(sheet, "png", bytes);
        writeAtomically(target, bytes.toByteArray());
    }

    private static void prepareText(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(LABEL);
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }

    /** Écrit dans un fichier voisin puis le renomme : deux rendus en parallèle ne lisent jamais un PNG à moitié écrit. */
    private static void writeAtomically(Path target, byte[] data) throws IOException {
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
        try {
            Files.write(temp, data);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static String display(Path path) {
        return path.toString().replace('\\', '/');
    }

    private static final class Sprite {
        final String id;
        final BufferedImage image;

        Sprite(String id, BufferedImage image) {
            this.id = id;
            this.image = image;
        }
    }
}
