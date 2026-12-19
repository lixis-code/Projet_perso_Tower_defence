package io.github.lixiscode.towerdefense.tools;

import java.util.List;

/**
 * Page web qui joue toutes les planches d'animation, pour juger un mouvement sans lancer le jeu.
 * Elle lit directement les PNG de assets/textures : il suffit de la recharger après un rendu.
 */
final class AnimationPreview {
    /** Durée d'affichage d'une image de l'animation, en millisecondes. */
    private static final int FRAME_MILLIS = 110;

    private static final String HEAD = """
        <!DOCTYPE html>
        <html lang="fr"><head><meta charset="utf-8"><title>Animations</title><style>
        body { background: #86c23a; color: #2b1f1a; font: 14px sans-serif; margin: 16px; }
        main { display: flex; flex-wrap: wrap; gap: 16px; }
        figure { margin: 0; text-align: center; }
        .image { display: inline-block; animation: lecture steps(1) infinite; }
        @keyframes lecture { to { background-position-x: var(--fin); } }
        </style></head><body><main>
        """;

    /** Classe utilitaire : aucune instance. */
    private AnimationPreview() {}

    /**
     * Planche à jouer ; chaque ligne de la planche est une action.
     *
     * @param category catégorie, nom du dossier
     * @param id nom du fichier sans extension
     * @param frameWidth largeur d'une case, en pixels
     * @param frameHeight hauteur d'une case, en pixels
     * @param columns images par action
     * @param rows nombre d'actions
     */
    record Sheet(String category, String id, int frameWidth, int frameHeight, int columns, int rows) {
    }

    /**
     * Écrit la page.
     *
     * @param sheets planches à montrer, dans l'ordre
     * @return le contenu HTML, prévu pour un fichier de art/apercu
     */
    static String html(List<Sheet> sheets) {
        StringBuilder page = new StringBuilder(HEAD);
        for (Sheet sheet : sheets) {
            page.append("<figure>");
            for (int row = 0; row < sheet.rows(); row++) page.append(animatedRow(sheet, row));
            page.append("<figcaption>").append(sheet.id()).append("</figcaption></figure>\n");
        }
        return page.append("</main></body></html>\n").toString();
    }

    /**
     * Écrit la balise qui joue une ligne de la planche en boucle.
     *
     * @param sheet planche
     * @param row ligne, à partir de 0
     * @return la balise
     */
    private static String animatedRow(Sheet sheet, int row) {
        return "<span class=\"image\" style=\"width:" + sheet.frameWidth() + "px;height:" + sheet.frameHeight()
            + "px;background:url(../../assets/textures/" + sheet.category() + "/" + sheet.id() + ".png) 0 -"
            + row * sheet.frameHeight() + "px;--fin:-" + sheet.columns() * sheet.frameWidth()
            + "px;animation-duration:" + sheet.columns() * FRAME_MILLIS + "ms;animation-timing-function:steps("
            + sheet.columns() + ")\"></span>";
    }
}
