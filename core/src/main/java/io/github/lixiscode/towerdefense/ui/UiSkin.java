package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.lixiscode.towerdefense.battle.HeroType;

/**
 * Construit le style de toute l'interface : polices, styles de texte, panneaux et boutons.
 * <p>
 * Le menu principal utilise les images de {@code assets/textures} (produites par {@code tools:art}) ;
 * les panneaux des autres écrans sont encore dessinés par code, en double résolution puis affichés à
 * moitié pour des bords nets. Une image ou une police manquante est remplacée sans faire planter le jeu
 * (voir {@link TextureLoader} et {@link FontFactory}).
 * <p>
 * Le Skin renvoyé possède toutes les textures et polices : un seul {@code skin.dispose()} libère tout.
 */
public final class UiSkin {
    /** Diamètre des boutons ronds du haut du menu, en unités d'interface. */
    public static final float TOP_BUTTON_SIZE = 60f;
    /** Diamètre des boutons ronds du bas du menu, en unités d'interface. */
    public static final float MENU_BUTTON_SIZE = 84f;
    /** Côté des icônes de monnaie dans les compteurs, en unités d'interface. */
    public static final float CURRENCY_ICON_SIZE = 30f;

    /** Style de texte courant, crème. */
    public static final String TEXT_DEFAULT = "default";
    /** Style de texte secondaire, gris chaud. */
    public static final String TEXT_MUTED = "muted";
    /** Style des montants des compteurs d'argent. */
    public static final String TEXT_AMOUNT = "amount";
    /** Style des grands titres, en or. */
    public static final String TEXT_TITLE = "title";
    /** Style des noms écrits sous les boutons du menu. */
    public static final String TEXT_CAPTION = "caption";

    /** Plaque de fer étirable, fond des compteurs d'argent. */
    public static final String DRAWABLE_PLAQUE = "plaque";
    /** Icône de la pièce d'or. */
    public static final String DRAWABLE_GOLD = "gold";
    /** Icône de la gemme. */
    public static final String DRAWABLE_GEMS = "gems";
    /** Style de la bannière d'un niveau pas encore gagné. */
    public static final String STYLE_LEVEL_TO_PLAY = "drapeau_niveau";
    /** Style de la bannière d'un niveau gagné. */
    public static final String STYLE_LEVEL_WON = "drapeau_niveau_gagne";
    /** Étoile obtenue. */
    public static final String DRAWABLE_STAR = "etoile";
    /** Étoile pas encore obtenue. */
    public static final String DRAWABLE_STAR_EMPTY = "etoile_vide";
    /** Fond du menu principal, une carte du monde sur parchemin ; absent du skin si l'image manque. */
    public static final String DRAWABLE_MENU_BACKGROUND = "carte_monde";

    /** Style des prix et du compte à rebours, blanc pour être teinté. */
    public static final String TEXT_PRICE = "price";
    /** Panneau uni dessiné par code. */
    public static final String DRAWABLE_PANEL = "panel";
    /** Anneau des menus en cercle. */
    public static final String DRAWABLE_MENU_RING = "anneau_menu";
    /** Icône des vies et des points de vie. */
    public static final String ICON_LIVES = "icone_vie";
    /** Icône des vagues. */
    public static final String ICON_WAVE = "icone_vague";
    /** Icône des dégâts physiques. */
    public static final String ICON_DAMAGE = "icone_degats";
    /** Icône des dégâts magiques. */
    public static final String ICON_MAGIC_DAMAGE = "icone_degats_magiques";
    /** Icône de la cadence. */
    public static final String ICON_RATE = "icone_cadence";
    /** Icône de l'armure. */
    public static final String ICON_ARMOR = "icone_armure";
    /** Icône de la résistance magique. */
    public static final String ICON_RESISTANCE = "icone_resistance";
    /** Icône de l'armure ignorée ou retirée. */
    public static final String ICON_BROKEN_ARMOR = "icone_perce_armure";
    /** Icône de la résistance ignorée ou retirée. */
    public static final String ICON_BROKEN_RESISTANCE = "icone_perce_resistance";
    /** Icône de la vitesse de déplacement. */
    public static final String ICON_SPEED = "icone_vitesse";
    /** Icône du ralentissement. */
    public static final String ICON_SLOW = "icone_ralentissement";
    /** Icône des soins et de la régénération. */
    public static final String ICON_HEALING = "icone_soin";
    /** Icône de la durabilité. */
    public static final String ICON_DURABILITY = "icone_durabilite";
    /** Carré blanc à teinter, sous forme de région. */
    public static final String REGION_PIXEL = "pixel";
    /** Style du bouton rond vide, où l'on pose une image. */
    public static final String STYLE_ROUND = "bouton_rond";
    /** Style de l'encoche verte de validation. */
    public static final String STYLE_CONFIRM = "bouton_valider";
    /** Style du bouton d'amélioration d'une tour. */
    public static final String STYLE_UPGRADE = "bouton_monter_niveau";
    /** Style du bouton de vente. */
    public static final String STYLE_SELL = "bouton_vendre";
    /** Style du bouton de ralliement des gardes. */
    public static final String STYLE_RALLY = "bouton_ralliement";
    /** Style du bouton de lancement d'une vague. */
    public static final String STYLE_WAVE = "bouton_vague";
    /** Style du bouton de retour. */
    public static final String STYLE_BACK = "bouton_retour";

    /** Côté de la texture des panneaux dessinés par code, en pixels. */
    private static final int PANEL_TEXTURE = 64;
    /** Rayon des coins des panneaux dessinés par code, en pixels de texture. */
    private static final int PANEL_RADIUS = 14;
    /** Épaisseur de la bordure des panneaux dessinés par code, en pixels de texture. */
    private static final int PANEL_BORDER = 3;
    /** Largeur, en unités du SVG, des bords de la plaque de fer qui ne s'étirent pas. */
    private static final int PLAQUE_BORDER = 16;
    /** La plaque est dessinée en 64 unités, rendue en 2x, et affichée aux trois quarts : 0,75 / 2. */
    private static final float PLAQUE_SCALE = 0.375f;

    /** Boutons faits d'une seule image, dessinés dans art/svg/interface ; chaque nom sert aussi de nom de style. */
    private static final String[] IMAGE_BUTTONS = {
        "bouton_quitter", "bouton_parametres", "bouton_succes", "bouton_boutique", "bouton_defis",
        "bouton_ameliorations", "bouton_hall_heros", "bouton_encyclopedie", STYLE_LEVEL_TO_PLAY, STYLE_LEVEL_WON,
        STYLE_ROUND, STYLE_CONFIRM, STYLE_UPGRADE, STYLE_SELL, STYLE_RALLY, STYLE_WAVE, STYLE_BACK,
    };
    /** Images simples de art/svg/interface, enregistrées sous leur propre nom. */
    private static final String[] IMAGES = {
        DRAWABLE_STAR, DRAWABLE_STAR_EMPTY, DRAWABLE_MENU_RING, ICON_LIVES, ICON_WAVE, ICON_DAMAGE, ICON_MAGIC_DAMAGE,
        ICON_RATE, ICON_ARMOR, ICON_RESISTANCE, ICON_BROKEN_ARMOR, ICON_BROKEN_RESISTANCE, ICON_SPEED, ICON_SLOW,
        ICON_HEALING, ICON_DURABILITY,
    };
    /** Teinte d'un bouton-image survolé. */
    private static final Color OVER_TINT = new Color(0.9f, 0.9f, 0.9f, 1f);
    /** Teinte d'un bouton-image enfoncé. */
    private static final Color DOWN_TINT = new Color(0.7f, 0.7f, 0.7f, 1f);

    /** Classe utilitaire : aucune instance. */
    private UiSkin() {}

    /**
     * Crée le skin complet de l'interface. À appeler une seule fois, après le démarrage de libGDX.
     *
     * @return le skin, à libérer par l'appelant
     */
    public static Skin create() {
        Skin skin = new Skin();
        BitmapFont buttonFont = addFonts(skin);
        addTextButtonStyle(skin, buttonFont);
        for (String id : IMAGE_BUTTONS) {
            skin.add(id, imageButton(skin, id), Button.ButtonStyle.class);
        }
        skin.add(DRAWABLE_PLAQUE, plaque(skin), Drawable.class);
        skin.add(DRAWABLE_GOLD, image(skin, "interface/icone_or"), Drawable.class);
        skin.add(DRAWABLE_GEMS, image(skin, "interface/icone_gemme"), Drawable.class);
        for (String id : IMAGES) {
            skin.add(id, image(skin, "interface/" + id), Drawable.class);
        }
        for (HeroType hero : HeroType.values()) {
            for (String id : new String[] {portrait(hero), skillIcon(hero), ultimateIcon(hero)}) {
                skin.add(id, image(skin, id), Drawable.class);
            }
        }
        skin.add(REGION_PIXEL, pixel(skin));
        addOptionalImage(skin, DRAWABLE_MENU_BACKGROUND, "cartes/carte_monde");
        return skin;
    }

    /**
     * Donne le nom du portrait d'un héros dans le skin.
     *
     * @param hero héros
     * @return le nom, qui est aussi le chemin de l'image
     */
    public static String portrait(HeroType hero) {
        return "heros/" + hero.id() + "_portrait";
    }

    /**
     * Donne le nom de l'icône de compétence d'un héros dans le skin.
     *
     * @param hero héros
     * @return le nom, qui est aussi le chemin de l'image
     */
    public static String skillIcon(HeroType hero) {
        return "interface/" + hero.id() + "_competence";
    }

    /**
     * Donne le nom de l'icône de capacité ultime d'un héros dans le skin.
     *
     * @param hero héros
     * @return le nom, qui est aussi le chemin de l'image
     */
    public static String ultimateIcon(HeroType hero) {
        return "interface/" + hero.id() + "_ultime";
    }

    /**
     * Crée un carré blanc, à teinter et à étirer.
     *
     * @param skin skin qui possédera la texture
     * @return le carré, sans ses bords pour que l'étirement reste uni
     */
    static TextureRegion pixel(Skin skin) {
        Pixmap pixmap = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        return new TextureRegion(TextureLoader.fromPixmap(skin, pixmap), 1, 1, 2, 2);
    }

    /**
     * Crée les polices et les styles de texte.
     *
     * @param skin skin à compléter
     * @return la police des boutons texte, utilisée ensuite par leur style
     */
    private static BitmapFont addFonts(Skin skin) {
        FontFactory fonts = new FontFactory();
        try {
            BitmapFont font = fonts.create(18);
            addTextStyle(skin, TEXT_DEFAULT, font, Palette.TEXT);
            skin.add(TEXT_MUTED, new Label.LabelStyle(font, Palette.TEXT_MUTED));
            addTextStyle(skin, TEXT_AMOUNT, fonts.create(24), Palette.TEXT);
            addTextStyle(skin, TEXT_TITLE, fonts.create(48), Palette.TITLE);
            addTextStyle(skin, TEXT_CAPTION, fonts.create(19), Palette.TEXT);
            addTextStyle(skin, TEXT_PRICE, fonts.create(20), Color.WHITE);
            BitmapFont buttonFont = fonts.create(22);
            skin.add("button", buttonFont);
            return buttonFont;
        } finally {
            fonts.dispose();
        }
    }

    /**
     * Enregistre une police et le style de texte du même nom.
     *
     * @param skin  skin à compléter
     * @param name  nom de la police et du style
     * @param font  police à utiliser
     * @param color couleur du texte
     */
    private static void addTextStyle(Skin skin, String name, BitmapFont font, Color color) {
        skin.add(name, font);
        skin.add(name, new Label.LabelStyle(font, color));
    }

    /**
     * Enregistre le style par défaut des boutons texte, comme « Retour », en panneaux dessinés par code.
     *
     * @param skin skin à compléter
     * @param font police des boutons
     */
    private static void addTextButtonStyle(Skin skin, BitmapFont font) {
        skin.add(DRAWABLE_PANEL, panel(skin, Palette.PANEL), Drawable.class);
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = panel(skin, Palette.BUTTON);
        style.over = panel(skin, Palette.BUTTON_OVER);
        style.down = panel(skin, Palette.BUTTON_DOWN);
        style.font = font;
        style.fontColor = Palette.TEXT;
        skin.add("default", style);
    }

    /**
     * Dessine par code un panneau arrondi bordé, étirable.
     *
     * @param skin skin qui possédera la texture
     * @param fill couleur de fond ; la bordure est toujours {@link Palette#BORDER}
     * @return le panneau étirable, avec ses marges intérieures
     */
    private static Drawable panel(Skin skin, Color fill) {
        Pixmap pixmap = new Pixmap(PANEL_TEXTURE, PANEL_TEXTURE, Pixmap.Format.RGBA8888);
        ShapePainter.paintPixels(pixmap, Shapes.roundedRect(PANEL_TEXTURE, PANEL_TEXTURE, 0, PANEL_RADIUS), Palette.BORDER);
        ShapePainter.paintPixels(pixmap,
            Shapes.roundedRect(PANEL_TEXTURE, PANEL_TEXTURE, PANEL_BORDER, PANEL_RADIUS - PANEL_BORDER), fill);
        int split = PANEL_RADIUS + 2;
        NinePatch patch = new NinePatch(TextureLoader.fromPixmap(skin, pixmap), split, split, split, split);
        return withPadding(new NinePatchDrawable(patch), 16, 16, 10, 10);
    }

    /**
     * Charge la plaque de fer étirable des compteurs : ses bords gardent leur taille, son centre s'étire.
     * Si l'image manque, un panneau dessiné par code la remplace.
     *
     * @param skin skin qui possédera la texture
     * @return la plaque étirable, avec ses marges intérieures
     */
    private static Drawable plaque(Skin skin) {
        Texture texture = TextureLoader.tryLoad(skin, "interface/plaque");
        if (texture == null) return panel(skin, Palette.PANEL);
        int split = PLAQUE_BORDER * 2;
        NinePatch patch = new NinePatch(texture, split, split, split, split);
        patch.scale(PLAQUE_SCALE, PLAQUE_SCALE);
        return withPadding(new NinePatchDrawable(patch), 14, 15, 9, 9);
    }

    /**
     * Fixe les marges intérieures d'un panneau étirable, en unités d'interface.
     *
     * @param drawable panneau à régler
     * @param left     marge gauche
     * @param right    marge droite
     * @param top      marge haute
     * @param bottom   marge basse
     * @return le même panneau, pour enchaîner
     */
    private static Drawable withPadding(NinePatchDrawable drawable, float left, float right, float top, float bottom) {
        drawable.setLeftWidth(left);
        drawable.setRightWidth(right);
        drawable.setTopHeight(top);
        drawable.setBottomHeight(bottom);
        return drawable;
    }

    /**
     * Charge une image de {@code assets/textures} à sa taille dans le jeu : les PNG sont en double résolution.
     *
     * @param skin skin qui possédera la texture
     * @param path chemin sous {@code textures/}, sans l'extension
     * @return l'image, ou un carré de remplacement si elle manque
     */
    private static TextureRegionDrawable image(Skin skin, String path) {
        Texture texture = TextureLoader.loadOrPlaceholder(skin, path);
        TextureRegionDrawable drawable = new TextureRegionDrawable(new TextureRegion(texture));
        drawable.setMinSize(texture.getWidth() / TextureLoader.PIXELS_PER_UNIT,
            texture.getHeight() / TextureLoader.PIXELS_PER_UNIT);
        return drawable;
    }

    /**
     * Enregistre une image dont l'absence ne gêne pas, comme un fond : si elle manque, rien n'est
     * enregistré (l'erreur est journalisée) et l'écran s'affiche sans elle, plutôt qu'avec un carré rouge.
     *
     * @param skin skin à compléter
     * @param name nom de l'image dans le skin
     * @param path chemin sous {@code textures/}, sans l'extension
     */
    private static void addOptionalImage(Skin skin, String name, String path) {
        Texture texture = TextureLoader.tryLoad(skin, path);
        if (texture != null) skin.add(name, new TextureRegionDrawable(new TextureRegion(texture)), Drawable.class);
    }

    /**
     * Crée le style d'un bouton fait d'une seule image : assombrie au survol, plus encore à l'appui.
     *
     * @param skin skin qui possédera la texture
     * @param id   nom du PNG sous {@code textures/interface/}
     * @return le style du bouton
     */
    private static Button.ButtonStyle imageButton(Skin skin, String id) {
        TextureRegionDrawable image = image(skin, "interface/" + id);
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = image;
        style.over = image.tint(OVER_TINT);
        style.down = image.tint(DOWN_TINT);
        return style;
    }
}
