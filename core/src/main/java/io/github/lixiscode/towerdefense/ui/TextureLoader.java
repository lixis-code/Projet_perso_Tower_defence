package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.lixiscode.towerdefense.log.GameLog;

/**
 * Charge les images de {@code assets/textures} et crée les textures dessinées par code.
 * Chaque texture est confiée au {@link Skin}, qui la libère avec lui.
 * <p>
 * Une image absente ou illisible ne fait pas planter le jeu : l'erreur est notée dans le journal et
 * l'appelant reçoit {@code null} pour choisir son remplaçant, ou un carré de remplacement bien visible.
 */
final class TextureLoader {
    /** Pixels de texture par unité d'affichage : les PNG sont en double résolution. */
    static final float PIXELS_PER_UNIT = 2f;

    private static final String TAG = "Textures";
    /** Dossier des PNG produits par {@code tools:art}, relatif aux assets. */
    private static final String TEXTURE_DIR = "textures/";
    /** Côté du carré de remplacement, en pixels de texture (affiché à moitié, comme les PNG). */
    private static final int PLACEHOLDER_SIZE = 64;
    /** Couleur voyante du remplaçant, pour qu'une image manquante se remarque tout de suite à l'écran. */
    private static final Color PLACEHOLDER_COLOR = Color.valueOf("d9443a");

    /** Classe utilitaire : aucune instance. */
    private TextureLoader() {}

    /**
     * Charge un PNG de {@code assets/textures}, avec mipmaps pour rester net quand il est affiché plus petit.
     *
     * @param skin skin qui possédera la texture
     * @param path chemin sous {@code textures/}, sans l'extension, par exemple {@code interface/plaque}
     * @return la texture, ou {@code null} si le fichier manque ou ne se lit pas (l'erreur est journalisée)
     */
    static Texture tryLoad(Skin skin, String path) {
        String file = TEXTURE_DIR + path + ".png";
        try {
            Texture texture = new Texture(Gdx.files.internal(file), true);
            texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            skin.add("texture-" + path, texture);
            return texture;
        } catch (GdxRuntimeException e) {
            GameLog.error(TAG, "Image introuvable ou illisible : " + file + ". Un remplaçant est affiché.", e);
            return null;
        }
    }

    /**
     * Charge un PNG, ou renvoie un carré de remplacement s'il est absent.
     *
     * @param skin skin qui possédera la texture
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return la texture demandée ou son remplaçant, jamais {@code null}
     */
    static Texture loadOrPlaceholder(Skin skin, String path) {
        Texture texture = tryLoad(skin, path);
        return texture != null ? texture : placeholder(skin);
    }

    /**
     * Transforme une image dessinée par code en texture lissée, puis libère l'image source.
     *
     * @param skin   skin qui possédera la texture
     * @param pixmap image source, libérée par cette méthode
     * @return la nouvelle texture
     */
    static Texture fromPixmap(Skin skin, Pixmap pixmap) {
        try {
            Texture texture = new Texture(pixmap);
            texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            skin.add("texture-" + System.identityHashCode(texture), texture);
            return texture;
        } finally {
            pixmap.dispose();
        }
    }

    /**
     * Crée le carré uni qui remplace une image manquante.
     *
     * @param skin skin qui possédera la texture
     * @return un carré de {@value #PLACEHOLDER_SIZE} pixels de couleur voyante
     */
    private static Texture placeholder(Skin skin) {
        Pixmap pixmap = new Pixmap(PLACEHOLDER_SIZE, PLACEHOLDER_SIZE, Pixmap.Format.RGBA8888);
        pixmap.setColor(PLACEHOLDER_COLOR);
        pixmap.fill();
        return fromPixmap(skin, pixmap);
    }
}
