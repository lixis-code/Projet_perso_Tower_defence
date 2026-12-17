package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/**
 * Construit le style de l'interface. Le menu principal utilise les images de assets/textures
 * (produites par tools:art) ; les panneaux des autres écrans sont encore dessinés par code.
 * Les textures dessinées par code le sont en double résolution puis affichées à moitié, pour des bords nets.
 * Les couches successives d'une forme se superposent : les couleurs pleines doivent rester opaques.
 * Le Skin possède toutes les textures et polices : un seul {@code skin.dispose()} libère tout.
 */
public final class UiSkin {
    public static final float TOP_BUTTON_SIZE = 60f;
    public static final float MENU_BUTTON_SIZE = 84f;
    public static final float CURRENCY_ICON_SIZE = 30f;

    /** Lilita One, police libre (SIL OFL 1.1, voir assets/fonts/OFL.txt). */
    private static final String FONT_FILE = "fonts/LilitaOne-Regular.ttf";
    /** Caractères français absents de la liste par défaut (Latin-1). */
    private static final String EXTRA_CHARS = "œŒ’‘“”…€–—";
    private static final Color SHADOW = new Color(0f, 0f, 0f, 0.35f);

    private static final int PANEL_TEXTURE = 64;
    private static final int PANEL_RADIUS = 14;
    private static final int PANEL_BORDER = 3;
    /** Largeur, en unités du SVG, des bords de la plaque qui ne s'étirent pas. */
    private static final int PLAQUE_BORDER = 16;

    /** Boutons ronds du menu, dessinés dans art/svg/interface et rendus par tools:art. */
    private static final String[] MENU_BUTTONS = {
        "bouton_quitter", "bouton_parametres", "bouton_succes", "bouton_boutique", "bouton_defis",
        "bouton_ameliorations", "bouton_hall_heros", "bouton_encyclopedie",
    };
    private static final Color OVER_TINT = new Color(0.9f, 0.9f, 0.9f, 1f);
    private static final Color DOWN_TINT = new Color(0.7f, 0.7f, 0.7f, 1f);

    private UiSkin() {}

    public static Skin create() {
        Skin skin = new Skin();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_FILE));
        BitmapFont font = font(generator, 18);
        BitmapFont buttonFont = font(generator, 22);
        BitmapFont amountFont = font(generator, 24);
        BitmapFont titleFont = font(generator, 48);
        BitmapFont captionFont = font(generator, 19);
        generator.dispose();
        skin.add("default", font);
        skin.add("button", buttonFont);
        skin.add("amount", amountFont);
        skin.add("title", titleFont);
        skin.add("caption", captionFont);

        skin.add("default", new Label.LabelStyle(font, Palette.TEXT));
        skin.add("muted", new Label.LabelStyle(font, Palette.TEXT_MUTED));
        skin.add("amount", new Label.LabelStyle(amountFont, Palette.TEXT));
        skin.add("title", new Label.LabelStyle(titleFont, Palette.TITLE));
        skin.add("caption", new Label.LabelStyle(captionFont, Palette.TEXT));

        skin.add("panel", panel(skin, Palette.PANEL, Palette.BORDER), Drawable.class);

        TextButton.TextButtonStyle menu = new TextButton.TextButtonStyle();
        menu.up = panel(skin, Palette.BUTTON, Palette.BORDER);
        menu.over = panel(skin, Palette.BUTTON_OVER, Palette.BORDER);
        menu.down = panel(skin, Palette.BUTTON_DOWN, Palette.BORDER);
        menu.font = buttonFont;
        menu.fontColor = Palette.TEXT;
        skin.add("default", menu);

        for (String id : MENU_BUTTONS) {
            skin.add(id, imageButton(skin, id), Button.ButtonStyle.class);
        }

        skin.add("plaque", plaque(skin), Drawable.class);
        skin.add("gold", image(skin, "interface/icone_or"), Drawable.class);
        skin.add("gems", image(skin, "interface/icone_gemme"), Drawable.class);
        return skin;
    }

    /**
     * Police du jeu à une taille donnée en unités d'interface : lettres blanches, que la couleur du texte teinte,
     * avec un contour encre et une ombre portée vers le bas, comme les images. Générée en double résolution.
     */
    private static BitmapFont font(FreeTypeFontGenerator generator, int size) {
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = size * 2;
        parameter.color = Color.WHITE;
        parameter.borderColor = Palette.INK;
        // Contour et ombre fins sur les petites tailles : plus épais, ils soudent le point des i à leur jambage.
        parameter.borderWidth = size < 30 ? 1.5f : size / 12f;
        parameter.spaceX = 1;
        parameter.borderStraight = false;
        parameter.shadowColor = SHADOW;
        parameter.shadowOffsetX = 0;
        parameter.shadowOffsetY = size < 30 ? 1 : Math.round(size / 7f);
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + EXTRA_CHARS;
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        BitmapFont font = generator.generateFont(parameter);
        font.getData().setScale(0.5f);
        font.setUseIntegerPositions(false);
        return font;
    }

    private static Drawable panel(Skin skin, Color fill, Color border) {
        Pixmap pixmap = new Pixmap(PANEL_TEXTURE, PANEL_TEXTURE, Pixmap.Format.RGBA8888);
        ShapePainter.paintPixels(pixmap, Shapes.roundedRect(PANEL_TEXTURE, PANEL_TEXTURE, 0, PANEL_RADIUS), border);
        ShapePainter.paintPixels(pixmap, Shapes.roundedRect(PANEL_TEXTURE, PANEL_TEXTURE, PANEL_BORDER, PANEL_RADIUS - PANEL_BORDER), fill);
        Texture texture = toTexture(skin, pixmap);
        int split = PANEL_RADIUS + 2;
        NinePatchDrawable drawable = new NinePatchDrawable(new NinePatch(texture, split, split, split, split));
        drawable.setLeftWidth(16);
        drawable.setRightWidth(16);
        drawable.setTopHeight(10);
        drawable.setBottomHeight(10);
        return drawable;
    }

    /** Plaque de fer étirable : les bords gardent leur taille, le centre s'étire. */
    private static Drawable plaque(Skin skin) {
        Texture texture = load(skin, "interface/plaque");
        int split = PLAQUE_BORDER * 2;
        NinePatch patch = new NinePatch(texture, split, split, split, split);
        // Le PNG est en double résolution, et la plaque est affichée aux trois quarts de sa taille dessinée.
        patch.scale(0.375f, 0.375f);
        NinePatchDrawable drawable = new NinePatchDrawable(patch);
        drawable.setLeftWidth(14);
        drawable.setRightWidth(15);
        drawable.setTopHeight(9);
        drawable.setBottomHeight(9);
        return drawable;
    }

    /** Image de assets/textures, à sa taille dans le jeu (les PNG sont en double résolution). */
    private static TextureRegionDrawable image(Skin skin, String path) {
        Texture texture = load(skin, path);
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
        drawable.setMinSize(texture.getWidth() / 2f, texture.getHeight() / 2f);
        return drawable;
    }

    /** Les mipmaps gardent l'image nette quand elle est affichée plus petite que sa taille réelle. */
    private static Texture load(Skin skin, String path) {
        Texture texture = new Texture(Gdx.files.internal("textures/" + path + ".png"), true);
        texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        skin.add("texture-" + path, texture);
        return texture;
    }

    /**
     * Bouton fait d'une seule image : assombrie au survol, plus encore à l'appui.
     */
    private static Button.ButtonStyle imageButton(Skin skin, String id) {
        TextureRegionDrawable image = image(skin, "interface/" + id);
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = image;
        style.over = image.tint(OVER_TINT);
        style.down = image.tint(DOWN_TINT);
        return style;
    }

    private static Texture toTexture(Skin skin, Pixmap pixmap) {
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        skin.add("texture-" + System.identityHashCode(texture), texture);
        return texture;
    }
}
