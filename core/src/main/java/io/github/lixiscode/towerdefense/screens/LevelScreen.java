package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Catalog;
import io.github.lixiscode.towerdefense.hud.BattleHud;
import io.github.lixiscode.towerdefense.hud.EndPanel;
import io.github.lixiscode.towerdefense.hud.InfoBar;
import io.github.lixiscode.towerdefense.hud.TowerControls;
import io.github.lixiscode.towerdefense.hud.WaveButton;
import io.github.lixiscode.towerdefense.level.LevelFiles;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import io.github.lixiscode.towerdefense.view.BattleView;
import io.github.lixiscode.towerdefense.view.StillView;
import java.util.ArrayList;
import java.util.List;

/**
 * Écran d'un niveau : assemble la partie, son affichage et ses commandes.
 * <p>
 * La carte a sa propre scène, toujours visible en entier : si l'écran n'est pas en 16:9, des bandes
 * unies la bordent. Les compteurs et la description restent dans la scène de {@link BaseScreen}, par-dessus.
 */
public class LevelScreen extends BaseScreen {
    /** Image d'un emplacement de tour libre. */
    private static final String TOWER_SPOT = "cartes/emplacement";
    /** Marge entre les bords de l'écran et l'interface, en unités d'interface. */
    private static final float MARGIN = 16f;
    /** Distance entre le haut de la carte et le bouton de vague, posé sur l'entrée du chemin. */
    private static final float WAVE_BUTTON_TOP = 50f;

    /** Numéro du niveau, pour le rejouer. */
    private final int number;
    /** Carte et règles du niveau. */
    private final LevelMap map;
    /** Images du niveau, libérées avec l'écran. */
    private final LevelImages images;
    /** Scène de la carte, en unités de jeu. */
    private final Stage world;
    /** Partie en cours. */
    private final Battle battle;
    /** Commandes des tours. */
    private final TowerControls controls;
    /** Image de chaque emplacement, cachée quand une tour l'occupe. */
    private final List<Actor> freeSpots = new ArrayList<>();
    /** Vrai une fois le panneau de fin affiché. */
    private boolean ended;

    /**
     * Charge un niveau et prépare la partie.
     *
     * @param game   jeu auquel appartient l'écran
     * @param number numéro du niveau (1 ou plus)
     * @throws RuntimeException si le fichier du niveau ou des statistiques manque ou est incorrect
     */
    public LevelScreen(Main game, int number) {
        this(game, number, LevelFiles.loadMap(number), Catalog.load());
    }

    /**
     * Construit l'écran à partir de données déjà chargées : elles sont lues avant de créer la moindre
     * ressource graphique, pour ne rien laisser en mémoire si elles sont incorrectes.
     *
     * @param game    jeu auquel appartient l'écran
     * @param number  numéro du niveau
     * @param map     carte et règles du niveau
     * @param catalog statistiques des tours et des monstres
     */
    private LevelScreen(Main game, int number, LevelMap map, Catalog catalog) {
        super(game);
        this.number = number;
        this.map = map;
        images = new LevelImages(LevelFiles.loadAnchors());
        world = new Stage(new FitViewport(LevelMap.WIDTH, LevelMap.HEIGHT), stage.getBatch());
        BattleView view = new BattleView(map, images);
        battle = new Battle(map, catalog, System.nanoTime(), view);
        InfoBar info = new InfoBar(skin);
        controls = new TowerControls(skin, battle, map, info, view::thumbnail, images.disc());
        addGround();
        world.addActor(controls.rangeDisc());
        world.addActor(view);
        world.addActor(controls);
        addWaveButton();
        addInterface(info);
    }

    /** Pose ce qui est à plat sur le sol : le fond, s'il existe, puis les emplacements de tours. */
    private void addGround() {
        Image background = images.background(map.background());
        if (background != null) world.addActor(background);
        for (Point spot : map.towerSpots()) {
            Actor free = new StillView(images.sprite(TOWER_SPOT), spot, 1f);
            free.setTouchable(Touchable.disabled);
            world.addActor(free);
            freeSpots.add(free);
        }
    }

    /** Pose le bouton de vague à l'entrée du chemin. */
    private void addWaveButton() {
        WaveButton button = new WaveButton(skin, battle);
        float entry = battle.route().xAtHeight(LevelMap.HEIGHT - WAVE_BUTTON_TOP);
        button.setPosition(entry, LevelMap.HEIGHT - WAVE_BUTTON_TOP);
        world.addActor(button);
    }

    /**
     * Pose les compteurs en haut à gauche, le retour en haut à droite et la description en bas.
     *
     * @param info barre de description
     */
    private void addInterface(InfoBar info) {
        Table root = createRoot();
        root.pad(MARGIN);
        root.add(new BattleHud(skin, battle, map.rules().waves().size())).left().expandX();
        root.add(Clicks.imageButton(skin, UiSkin.STYLE_BACK, "Retour", this::leave)).size(UiSkin.TOP_BUTTON_SIZE).row();
        root.add(info).colspan(2).expandY().bottom();
    }

    /** Ferme le menu ouvert, ou revient au menu principal s'il n'y en a pas. */
    @Override
    protected void onBack() {
        if (!controls.close()) leave();
    }

    /** Revient au menu principal. */
    private void leave() {
        game.showMainMenu();
    }

    /**
     * Fait avancer la partie et affiche le résultat quand elle se termine.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    protected void update(float delta) {
        battle.update(delta);
        for (int i = 0; i < freeSpots.size(); i++) freeSpots.get(i).setVisible(battle.tower(i) == null);
        world.act(delta);
        if (battle.isOver() && !ended) showResult();
    }

    /** Affiche le panneau de fin au centre de l'écran. */
    private void showResult() {
        ended = true;
        controls.close();
        createRoot().add(new EndPanel(skin, battle, () -> game.showLevel(number), this::leave));
    }

    /** Dessine la carte sous l'interface. */
    @Override
    protected void drawBehindInterface() {
        world.getViewport().apply();
        world.draw();
    }

    /**
     * Donne la carte, qui reçoit les clics que l'interface n'a pas pris.
     *
     * @return la scène de la carte
     */
    @Override
    protected InputProcessor inputBehindInterface() {
        return world;
    }

    /**
     * Adapte la carte et l'interface à la nouvelle taille de la fenêtre.
     *
     * @param width  largeur de la fenêtre en pixels
     * @param height hauteur de la fenêtre en pixels
     */
    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (width > 0 && height > 0) world.getViewport().update(width, height, true);
    }

    /** Libère la carte et ses images, puis l'interface, qui possède le pinceau partagé. */
    @Override
    public void dispose() {
        world.dispose();
        images.dispose();
        super.dispose();
    }
}
