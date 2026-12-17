package io.github.lixiscode.towerdefense.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Règles lues dans art/palette.txt et art/formats.txt. */
public final class ArtRules {
    private static final Pattern COLOR_LINE = Pattern.compile("^(\\S+)\\s+(#[0-9a-fA-F]{6})\\b.*$");
    private static final Pattern SIZE = Pattern.compile("^(\\d+)x(\\d+)$");

    /** Couleur en minuscules (#rrggbb) vers son nom dans la palette. */
    private final Map<String, String> palette;
    /** Catégorie vers ses tailles permises, chaque taille en {largeur, hauteur}. */
    private final Map<String, List<int[]>> formats;

    public ArtRules(Map<String, String> palette, Map<String, List<int[]>> formats) {
        this.palette = Collections.unmodifiableMap(new LinkedHashMap<>(palette));
        this.formats = Collections.unmodifiableMap(new LinkedHashMap<>(formats));
    }

    public static ArtRules load(Path paletteFile, Path formatsFile) throws IOException {
        return parse(Files.readAllLines(paletteFile, StandardCharsets.UTF_8),
            Files.readAllLines(formatsFile, StandardCharsets.UTF_8));
    }

    public static ArtRules parse(List<String> paletteLines, List<String> formatLines) {
        Map<String, String> palette = new LinkedHashMap<>();
        for (String raw : paletteLines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            Matcher m = COLOR_LINE.matcher(line);
            if (!m.matches()) throw new IllegalArgumentException("Ligne de palette illisible : " + raw);
            String previous = palette.put(m.group(2).toLowerCase(Locale.ROOT), m.group(1));
            if (previous != null) throw new IllegalArgumentException("Couleur en double dans la palette : " + raw);
        }
        Map<String, List<int[]>> formats = new LinkedHashMap<>();
        for (String raw : formatLines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split("\\s+");
            if (parts.length < 2) throw new IllegalArgumentException("Ligne de format illisible : " + raw);
            List<int[]> sizes = new java.util.ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                Matcher m = SIZE.matcher(parts[i]);
                if (!m.matches()) throw new IllegalArgumentException("Taille illisible : " + parts[i]);
                sizes.add(new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))});
            }
            formats.put(parts[0], sizes);
        }
        return new ArtRules(palette, formats);
    }

    public boolean isPaletteColor(String hex) {
        return palette.containsKey(hex.toLowerCase(Locale.ROOT));
    }

    public Set<String> categories() {
        return new LinkedHashSet<>(formats.keySet());
    }

    public boolean isAllowedSize(String category, int width, int height) {
        List<int[]> sizes = formats.get(category);
        if (sizes == null) return false;
        for (int[] size : sizes) {
            if (size[0] == width && size[1] == height) return true;
        }
        return false;
    }

    public String allowedSizes(String category) {
        List<int[]> sizes = formats.get(category);
        if (sizes == null) return "aucune";
        StringBuilder sb = new StringBuilder();
        for (int[] size : sizes) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(size[0]).append('x').append(size[1]);
        }
        return sb.toString();
    }
}
