package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Tower;
import io.github.lixiscode.towerdefense.battle.TowerModel;
import io.github.lixiscode.towerdefense.battle.TowerStats;
import io.github.lixiscode.towerdefense.battle.TowerType;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Commandes des tours : un clic sur un emplacement ouvre le menu pour construire, ou pour améliorer,
 * vendre et déplacer les gardes. Un clic ailleurs le ferme.
 */
public final class TowerControls extends Group {
    /** Demi-largeur de la zone cliquable d'un emplacement. */
    private static final float SPOT_HALF_WIDTH = 34f;
    /** Bas de la zone cliquable, sous le centre de l'emplacement. */
    private static final float SPOT_BOTTOM = 20f;
    /** Haut de la zone cliquable d'un emplacement libre. */
    private static final float FREE_SPOT_TOP = 36f;
    /** Haut de la zone cliquable d'une tour. */
    private static final float TOWER_TOP = 84f;
    /** Hauteur du centre du menu au-dessus du centre de l'emplacement. */
    private static final float MENU_RISE = 26f;
    /** Hauteur minimale du centre du menu, pour laisser la place à la barre du bas. */
    private static final float MENU_MIN_Y = 180f;
    /** Place du premier choix de construction, en haut du cercle. */
    private static final float TOP_ANGLE = 90f;
    /** Teinte des portées. */
    private static final Color RANGE_COLOR = Color.valueOf("b8f060");

    /** Style de l'interface. */
    private final Skin skin;
    /** Partie pilotée. */
    private final Battle battle;
    /** Centres des emplacements. */
    private final List<Point> spots;
    /** Barre de description. */
    private final InfoBar info;
    /** Donne l'image réduite d'une tour à un niveau. */
    private final BiFunction<TowerType, Integer, TextureRegion> thumbnails;
    /** Disque de portée, posé sur le sol. */
    private final Image range;
    /** Menu ouvert, ou {@code null}. */
    private RadialMenu menu;
    /** Emplacement du poste dont on place les gardes, ou -1. */
    private int rallyingSpot = -1;

    /**
     * Crée les commandes, sans menu ouvert.
     *
     * @param skin       style de l'interface
     * @param battle     partie à piloter
     * @param map        carte du niveau
     * @param info       barre de description
     * @param thumbnails donne l'image réduite d'une tour à un niveau
     * @param disc       disque blanc à teinter pour les portées
     */
    public TowerControls(Skin skin, Battle battle, LevelMap map, InfoBar info,
                         BiFunction<TowerType, Integer, TextureRegion> thumbnails, TextureRegion disc) {
        this.skin = skin;
        this.battle = battle;
        this.spots = map.towerSpots();
        this.info = info;
        this.thumbnails = thumbnails;
        range = new Image(disc);
        range.setColor(RANGE_COLOR);
        range.setTouchable(Touchable.disabled);
        range.setVisible(false);
    }

    /**
     * Donne le disque de portée, à poser entre le sol et ce qui tient debout.
     *
     * @return le disque
     */
    public Actor rangeDisc() {
        return range;
    }

    /**
     * Poste les gardes si le joueur est en train de les placer.
     *
     * @param x abscisse du clic
     * @param y ordonnée du clic
     * @return vrai si le clic a servi à cela, même refusé
     */
    boolean rallyAt(float x, float y) {
        if (rallyingSpot < 0) return false;
        if (battle.rally(rallyingSpot, x, y)) close();
        else info.show(actionPicture(UiSkin.STYLE_RALLY), "Trop loin", "Choisis un point du chemin dans le cercle.");
        return true;
    }

    /**
     * Indique si un emplacement ou une tour est sous un clic.
     *
     * @param x abscisse du clic
     * @param y ordonnée du clic
     * @return vrai s'il y en a un
     */
    boolean isSpotAt(float x, float y) {
        return spotAt(x, y) >= 0;
    }

    /**
     * Ouvre le menu de l'emplacement cliqué, à la place de celui qui est ouvert.
     *
     * @param x abscisse du clic
     * @param y ordonnée du clic
     */
    void openAt(float x, float y) {
        int spot = spotAt(x, y);
        close();
        if (spot >= 0) open(spot);
    }

    /**
     * Cherche l'emplacement sous un clic, en préférant celui du premier plan.
     *
     * @param x abscisse du clic
     * @param y ordonnée du clic
     * @return le rang de l'emplacement, ou -1
     */
    private int spotAt(float x, float y) {
        int found = -1;
        for (int i = 0; i < spots.size(); i++) {
            Point spot = spots.get(i);
            float top = battle.tower(i) == null ? FREE_SPOT_TOP : TOWER_TOP;
            boolean inside = Math.abs(x - spot.x()) <= SPOT_HALF_WIDTH && y >= spot.y() - SPOT_BOTTOM && y <= spot.y() + top;
            if (inside && (found < 0 || spot.y() < spots.get(found).y())) found = i;
        }
        return found;
    }

    /**
     * Ouvre le menu d'un emplacement.
     *
     * @param spot rang de l'emplacement
     */
    private void open(int spot) {
        Tower tower = battle.tower(spot);
        List<MenuOption> options = tower == null ? buildOptions(spot) : towerOptions(spot, tower);
        Point center = spots.get(spot);
        menu = new RadialMenu(skin, center.x(), Math.max(MENU_MIN_Y, center.y() + MENU_RISE), options);
        addActor(menu);
        if (tower != null) describe(spot, tower.model(), tower.level());
    }

    /**
     * Ferme le menu, la description et la portée, et abandonne le placement des gardes. Sans menu
     * ouvert, ne touche à rien : la description est alors celle d'un combattant.
     *
     * @return vrai s'il y avait quelque chose à fermer
     */
    public boolean close() {
        boolean open = menu != null || rallyingSpot >= 0;
        if (!open) return false;
        if (menu != null) menu.remove();
        menu = null;
        rallyingSpot = -1;
        info.clearInfo();
        range.setVisible(false);
        return true;
    }

    /**
     * Prépare un choix par type de tour, répartis sur le cercle.
     *
     * @param spot rang de l'emplacement libre
     * @return les choix
     */
    private List<MenuOption> buildOptions(int spot) {
        List<MenuOption> options = new ArrayList<>();
        TowerType[] types = TowerType.values();
        for (TowerType type : types) {
            TowerModel model = battle.catalog().towers().get(type);
            int cost = model.levels().get(0).cost();
            float angle = TOP_ANGLE - options.size() * 360f / types.length;
            options.add(new MenuOption(model.name(), UiSkin.STYLE_ROUND, thumbnails.apply(type, 1), String.valueOf(cost), angle,
                () -> battle.gold() >= cost, () -> describe(spot, model, 1), () -> {
                    battle.build(spot, type);
                    close();
                }));
        }
        return options;
    }

    /**
     * Prépare les choix d'une tour construite : améliorer, vendre et, pour un poste, placer les gardes.
     *
     * @param spot  rang de l'emplacement
     * @param tower tour
     * @return les choix
     */
    private List<MenuOption> towerOptions(int spot, Tower tower) {
        List<MenuOption> options = new ArrayList<>();
        TowerStats next = tower.nextStats();
        if (next != null) {
            options.add(new MenuOption("Améliorer", UiSkin.STYLE_UPGRADE, null, String.valueOf(next.cost()), TOP_ANGLE,
                () -> battle.gold() >= next.cost(), () -> describe(spot, tower.model(), tower.level() + 1), () -> {
                    battle.upgrade(spot);
                    close();
                }));
        }
        options.add(new MenuOption("Vendre", UiSkin.STYLE_SELL, null, "+" + tower.refund(), -TOP_ANGLE, () -> true,
            () -> info.show(actionPicture(UiSkin.STYLE_SELL), "Vendre", "Rend " + tower.refund() + " pièces d'or."), () -> {
                battle.sell(spot);
                close();
            }));
        if (tower.stats().guard() != null) {
            options.add(new MenuOption("Ralliement", UiSkin.STYLE_RALLY, null, null, 0f, () -> true,
                () -> startRally(spot, tower), () -> {}));
        }
        return options;
    }

    /**
     * Attend que le joueur montre où poster les gardes.
     *
     * @param spot  rang de l'emplacement du poste
     * @param tower poste de garde
     */
    private void startRally(int spot, Tower tower) {
        close();
        rallyingSpot = spot;
        showRange(spot, tower.stats().range());
        info.show(actionPicture(UiSkin.STYLE_RALLY), "Ralliement", "Clique sur le chemin pour y poster les gardes.");
    }

    /**
     * Décrit un niveau de tour dans la barre et montre sa portée.
     *
     * @param spot  rang de l'emplacement
     * @param model type de tour
     * @param level niveau décrit, à partir de 1
     */
    private void describe(int spot, TowerModel model, int level) {
        TowerStats stats = model.levels().get(level - 1);
        info.show(new TextureRegionDrawable(thumbnails.apply(model.type(), level)), model.name() + ", niveau " + level,
            () -> StatSheet.of(stats));
        showRange(spot, stats.range());
    }

    /**
     * Donne l'image d'une action pour la barre de description.
     *
     * @param style style du bouton de l'action
     * @return l'image du bouton
     */
    private Drawable actionPicture(String style) {
        return skin.get(style, Button.ButtonStyle.class).up;
    }

    /**
     * Montre une portée autour d'un emplacement.
     *
     * @param spot   rang de l'emplacement
     * @param radius rayon
     */
    private void showRange(int spot, float radius) {
        Point center = spots.get(spot);
        range.setBounds(center.x() - radius, center.y() - radius, radius * 2, radius * 2);
        range.setVisible(true);
    }
}
