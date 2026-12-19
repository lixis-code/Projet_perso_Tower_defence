package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Disposable;
import io.github.lixiscode.towerdefense.level.Anchor;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.log.GameLog;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Images propres à un niveau : chacune est chargée une seule fois, puis libérée avec l'écran du niveau. */
public final class LevelImages implements Disposable {
    /** Diamètre de la texture du disque de portée, en pixels. */
    private static final int DISC_SIZE = 512;
    /** Épaisseur du bord du disque de portée, en pixels de texture. */
    private static final int DISC_BORDER = 4;
    /** Intérieur du disque de portée. */
    private static final Color DISC_FILL = new Color(1f, 1f, 1f, 0.28f);

    /** Propriétaire des textures du niveau, distinct du style partagé de l'interface. */
    private final Skin owner = new Skin();
    /** Textures déjà chargées, par chemin. */
    private final Map<String, Texture> textures = new HashMap<>();
    /** Images déjà préparées, par chemin. */
    private final Map<String, Sprite> sprites = new HashMap<>();
    /** Point d'ancrage de chaque image ou dossier, par chemin. */
    private final Map<String, Anchor> anchors;
    /** Carré blanc à teinter, pour les barres de vie ; créé au premier usage. */
    private TextureRegion pixel;
    /** Disque blanc à teinter, pour les portées ; créé au premier usage. */
    private TextureRegion disc;

    /**
     * Prépare les images d'un niveau, sans rien charger encore.
     *
     * @param anchors points d'ancrage par image, ou par dossier pour toutes les images qu'il contient
     */
    public LevelImages(Map<String, Anchor> anchors) {
        this.anchors = Objects.requireNonNull(anchors, "Points d'ancrage manquants");
    }

    /**
     * Crée le fond de la carte.
     *
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return le fond à la taille de la carte, ou {@code null} si l'image manque (l'erreur est journalisée)
     */
    public Image background(String path) {
        Texture texture = TextureLoader.tryLoad(owner, path);
        if (texture == null) return null;
        Image image = new Image(texture);
        image.setSize(LevelMap.WIDTH, LevelMap.HEIGHT);
        return image;
    }

    /**
     * Donne une image fixe.
     *
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return l'image, ou un carré de remplacement si elle manque
     */
    public Sprite sprite(String path) {
        return sheet(path, 1, 1);
    }

    /**
     * Donne une planche d'animation. Une même planche doit toujours être demandée avec le même découpage.
     *
     * @param path    chemin sous {@code textures/}, sans l'extension
     * @param columns images par ligne
     * @param rows    nombre de lignes
     * @return la planche, ou un carré de remplacement si elle manque
     */
    public Sprite sheet(String path, int columns, int rows) {
        Sprite known = sprites.get(path);
        if (known != null) return known;
        Texture texture = texture(path);
        int width = texture.getWidth() / columns, height = texture.getHeight() / rows;
        Sprite sprite = new Sprite(TextureRegion.split(texture, width, height), anchorOf(path, width, height));
        sprites.put(path, sprite);
        return sprite;
    }

    /**
     * Donne la partie basse d'une image de tour, presque carrée, pour l'afficher sur un bouton.
     *
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return la partie basse de l'image
     */
    public TextureRegion thumbnail(String path) {
        Texture texture = texture(path);
        int height = Math.min(texture.getHeight(), texture.getWidth() * 5 / 4);
        return new TextureRegion(texture, 0, texture.getHeight() - height, texture.getWidth(), height);
    }

    /**
     * Donne un carré blanc, à teinter et à étirer.
     *
     * @return le carré
     */
    public TextureRegion pixel() {
        if (pixel == null) {
            Pixmap pixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            pixel = new TextureRegion(TextureLoader.fromPixmap(owner, pixmap), 1, 1, 2, 2);
        }
        return pixel;
    }

    /**
     * Donne un disque blanc translucide bordé, à teinter, pour montrer une portée.
     *
     * @return le disque
     */
    public TextureRegion disc() {
        if (disc == null) {
            Pixmap pixmap = new Pixmap(DISC_SIZE, DISC_SIZE, Pixmap.Format.RGBA8888);
            Shape outer = Shapes.roundedRect(DISC_SIZE, DISC_SIZE, 0, DISC_SIZE / 2f);
            Shape inner = Shapes.roundedRect(DISC_SIZE, DISC_SIZE, DISC_BORDER, DISC_SIZE / 2f - DISC_BORDER);
            ShapePainter.paintPixels(pixmap, (x, y) -> outer.contains(x, y) && !inner.contains(x, y), Color.WHITE);
            ShapePainter.paintPixels(pixmap, inner, DISC_FILL);
            disc = new TextureRegion(TextureLoader.fromPixmap(owner, pixmap));
        }
        return disc;
    }

    /**
     * Donne une texture, chargée au premier appel.
     *
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return la texture, ou un carré de remplacement si elle manque
     */
    private Texture texture(String path) {
        return textures.computeIfAbsent(path, missing -> TextureLoader.loadOrPlaceholder(owner, missing));
    }

    /**
     * Donne le point d'ancrage d'une image : le sien, sinon celui de son dossier, sinon le milieu du
     * bord bas (l'oubli est alors journalisé).
     *
     * @param path   chemin de l'image
     * @param width  largeur de l'image en pixels
     * @param height hauteur de l'image en pixels
     * @return le point d'ancrage
     */
    private Anchor anchorOf(String path, int width, int height) {
        Anchor own = anchors.get(path);
        if (own != null) return own;
        Anchor shared = anchors.get(path.substring(0, Math.max(0, path.lastIndexOf('/'))));
        if (shared != null) return shared;
        GameLog.error("Niveaux", "Point d'ancrage inconnu pour « " + path + " » ; bord bas utilisé.", null);
        float scale = TextureLoader.PIXELS_PER_UNIT;
        return new Anchor(width / scale, height / scale, width / scale / 2f, 0f);
    }

    /** Libère toutes les textures du niveau. */
    @Override
    public void dispose() {
        owner.dispose();
    }
}
