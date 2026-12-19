package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;
import io.github.lixiscode.towerdefense.log.GameLog;

/**
 * Fabrique les polices du jeu à partir de Lilita One (police libre SIL OFL 1.1, voir
 * {@code assets/fonts/OFL.txt}) : lettres blanches que la couleur du texte teinte, contour encre et
 * ombre portée vers le bas, comme les images. Les polices sont générées en double résolution puis
 * affichées à moitié, pour rester nettes.
 * <p>
 * Si le fichier de police ou la bibliothèque FreeType manque, l'erreur est journalisée et la police
 * par défaut de libGDX la remplace, à une taille proche : le texte reste lisible.
 * <p>
 * À libérer avec {@link #dispose()} une fois toutes les polices créées ; les polices elles-mêmes
 * appartiennent à l'appelant.
 */
final class FontFactory implements Disposable {
    private static final String TAG = "Polices";
    private static final String FONT_FILE = "fonts/LilitaOne-Regular.ttf";
    /** Caractères français absents de la liste par défaut, qui couvre déjà le Latin-1. */
    private static final String EXTRA_CHARS = "œŒ’‘“”…€–—";
    private static final Color SHADOW = new Color(0f, 0f, 0f, 0.35f);
    /** En dessous de cette taille, contour et ombre fins : plus épais, ils soudent le point des i à leur jambage. */
    private static final int SMALL_SIZE = 30;
    /** Hauteur approximative, en pixels, de la police par défaut de libGDX, pour la mettre à l'échelle. */
    private static final float DEFAULT_FONT_SIZE = 15f;

    /** Générateur FreeType, ou {@code null} si la police n'a pas pu être ouverte. */
    private FreeTypeFontGenerator generator;

    /** Ouvre la police du jeu. En cas d'échec, les polices demandées ensuite seront celles par défaut. */
    FontFactory() {
        try {
            generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_FILE));
        } catch (RuntimeException | LinkageError e) {
            // LinkageError : la bibliothèque native FreeType manque pour cette plateforme.
            GameLog.error(TAG, "Police " + FONT_FILE + " inutilisable, police par défaut à la place.", e);
            generator = null;
        }
    }

    /**
     * Crée la police du jeu à une taille donnée.
     *
     * @param size hauteur des lettres en unités d'interface, strictement positive
     * @return la police stylisée, ou la police par défaut si la génération échoue
     * @throws IllegalArgumentException si la taille n'est pas positive
     */
    BitmapFont create(int size) {
        if (size <= 0) throw new IllegalArgumentException("Taille de police invalide : " + size);
        if (generator != null) {
            try {
                return styled(size);
            } catch (RuntimeException e) {
                GameLog.error(TAG, "Génération de la police en taille " + size + " impossible, police par défaut à la place.", e);
            }
        }
        return fallback(size);
    }

    /**
     * Génère la police Lilita One stylisée.
     *
     * @param size hauteur des lettres en unités d'interface
     * @return la police générée en double résolution, affichée à moitié
     */
    private BitmapFont styled(int size) {
        boolean small = size < SMALL_SIZE;
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = size * 2;
        parameter.color = Color.WHITE;
        parameter.borderColor = Palette.INK;
        parameter.borderWidth = small ? 1.5f : size / 12f;
        parameter.borderStraight = false;
        parameter.spaceX = 1;
        parameter.shadowColor = SHADOW;
        parameter.shadowOffsetX = 0;
        parameter.shadowOffsetY = small ? 1 : Math.round(size / 7f);
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + EXTRA_CHARS;
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        return finish(generator.generateFont(parameter), 0.5f);
    }

    /**
     * Crée la police par défaut de libGDX, mise à l'échelle pour approcher la taille demandée.
     *
     * @param size hauteur des lettres en unités d'interface
     * @return la police de secours
     */
    private static BitmapFont fallback(int size) {
        BitmapFont font = new BitmapFont();
        for (TextureRegion region : font.getRegions()) {
            region.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        return finish(font, size / DEFAULT_FONT_SIZE);
    }

    /**
     * Applique les réglages communs à toutes les polices.
     *
     * @param font  police à régler
     * @param scale échelle d'affichage
     * @return la même police, pour enchaîner
     */
    private static BitmapFont finish(BitmapFont font, float scale) {
        font.getData().setScale(scale);
        font.setUseIntegerPositions(false);
        return font;
    }

    /** Libère le générateur FreeType ; les polices déjà créées restent utilisables. */
    @Override
    public void dispose() {
        if (generator != null) {
            generator.dispose();
            generator = null;
        }
    }
}
