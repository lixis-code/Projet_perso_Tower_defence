package io.github.lixiscode.towerdefense.log;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Journal du jeu : chaque message part dans la console de libGDX et dans le fichier {@value #FILE_NAME},
 * vidé à chaque lancement. Sur ordinateur, ce fichier est dans le dossier d'où le jeu est lancé ; sur
 * Android, dans le stockage privé de l'application.
 * <p>
 * Le journal ne doit jamais faire planter le jeu : si le fichier ne peut pas être écrit, il le signale
 * une seule fois dans la console et continue sans fichier. Avant le démarrage de libGDX, les messages
 * vont sur la sortie d'erreur standard.
 */
public final class GameLog {
    /** Nom du fichier journal, relatif au stockage local de l'application. */
    public static final String FILE_NAME = "journal.log";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Devient faux au premier échec d'écriture, pour ne pas répéter la même erreur à chaque message. */
    private static boolean fileEnabled = true;

    /** Classe utilitaire : aucune instance. */
    private GameLog() {}

    /**
     * Vide le fichier journal et y écrit l'en-tête de la session. À appeler une fois, au démarrage du jeu.
     */
    public static synchronized void startSession() {
        fileEnabled = true;
        writeToFile("=== Session du " + LocalDateTime.now().format(DATE_TIME) + " ===\n", false);
    }

    /**
     * Note une information sur le déroulement normal du jeu.
     *
     * @param tag     origine du message, en général le nom de la classe appelante
     * @param message texte du message
     */
    public static void info(String tag, String message) {
        log("INFO", tag, message, null);
    }

    /**
     * Note un problème dont le jeu se remet, par exemple une image manquante remplacée.
     *
     * @param tag     origine du message
     * @param message ce qui s'est passé et ce que le jeu a fait à la place
     * @param cause   exception d'origine, ou {@code null} s'il n'y en a pas
     */
    public static void error(String tag, String message, Throwable cause) {
        log("ERREUR", tag, message, cause);
    }

    /**
     * Écrit un message dans la console puis dans le fichier.
     *
     * @param level   niveau affiché dans le fichier (INFO, ERREUR)
     * @param tag     origine du message ; {@code null} devient « ? »
     * @param message texte ; {@code null} devient une chaîne vide
     * @param cause   exception à détailler, ou {@code null}
     */
    private static synchronized void log(String level, String tag, String message, Throwable cause) {
        String safeTag = tag == null ? "?" : tag;
        String safeMessage = message == null ? "" : message;
        writeToConsole(level, safeTag, safeMessage, cause);
        StringBuilder line = new StringBuilder()
            .append(LocalTime.now().format(TIME)).append(' ')
            .append(level).append(" [").append(safeTag).append("] ").append(safeMessage).append('\n');
        if (cause != null) line.append(stackTrace(cause));
        writeToFile(line.toString(), true);
    }

    /**
     * Affiche le message dans la console de libGDX, ou sur la sortie d'erreur si libGDX n'est pas encore lancé.
     *
     * @param level   niveau du message
     * @param tag     origine du message
     * @param message texte du message
     * @param cause   exception à afficher, ou {@code null}
     */
    private static void writeToConsole(String level, String tag, String message, Throwable cause) {
        Application app = Gdx.app;
        if (app == null) {
            System.err.println(level + " [" + tag + "] " + message);
            if (cause != null) cause.printStackTrace();
        } else if (cause != null) {
            app.error(tag, message, cause);
        } else if ("INFO".equals(level)) {
            app.log(tag, message);
        } else {
            app.error(tag, message);
        }
    }

    /**
     * Ajoute du texte au fichier journal, ou le remplace. Ne lève jamais d'exception : en cas d'échec,
     * l'écriture dans le fichier est coupée pour le reste de la session.
     *
     * @param text   texte à écrire
     * @param append vrai pour ajouter à la fin, faux pour remplacer le contenu
     */
    private static void writeToFile(String text, boolean append) {
        if (!fileEnabled || Gdx.files == null) return;
        try {
            FileHandle file = Gdx.files.local(FILE_NAME);
            file.writeString(text, append, "UTF-8");
        } catch (RuntimeException e) {
            fileEnabled = false;
            writeToConsole("ERREUR", "GameLog", "Journal fichier désactivé, écriture impossible : " + e.getMessage(), null);
        }
    }

    /**
     * Met en texte la pile d'appels d'une exception, pour le fichier journal.
     *
     * @param cause exception à décrire
     * @return la pile d'appels complète, causes comprises
     */
    private static String stackTrace(Throwable cause) {
        StringWriter out = new StringWriter();
        cause.printStackTrace(new PrintWriter(out));
        return out.toString();
    }
}
