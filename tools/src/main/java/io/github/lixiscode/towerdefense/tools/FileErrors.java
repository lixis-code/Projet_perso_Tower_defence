package io.github.lixiscode.towerdefense.tools;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;

/**
 * Traduit les erreurs de fichiers en messages lisibles qui nomment toujours le fichier en cause.
 * Les exceptions de Java donnent souvent un message réduit au chemin, ou rien d'utile
 * (« Input length = 1 » pour un fichier mal encodé) : l'outil doit dire quoi corriger.
 */
final class FileErrors {
    /** Classe utilitaire : pas d'instance. */
    private FileErrors() {
    }

    /**
     * Chemin écrit avec des « / », comme dans la documentation, quel que soit le système.
     *
     * @param path chemin à afficher
     * @return le chemin avec des barres obliques
     */
    static String display(Path path) {
        return path.toString().replace('\\', '/');
    }

    /**
     * Cause d'une erreur de fichier, en français et sans le chemin (déjà donné par l'appelant).
     *
     * @param error erreur levée par une opération sur un fichier
     * @return la cause en quelques mots
     */
    static String reason(IOException error) {
        if (error instanceof NoSuchFileException) return "fichier ou dossier introuvable";
        if (error instanceof AccessDeniedException) return "accès refusé (fichier ouvert ailleurs ou protégé ?)";
        if (error instanceof NotDirectoryException) return "ce n'est pas un dossier";
        if (error instanceof FileAlreadyExistsException) return "un fichier du même nom existe déjà";
        if (error instanceof CharacterCodingException) return "encodage invalide (UTF-8 attendu)";
        String message = error.getMessage();
        return error.getClass().getSimpleName() + (message == null ? "" : " : " + message);
    }

    /**
     * Enveloppe une erreur de fichier dans une autre dont le message suffit à l'utilisateur.
     * La cause d'origine est gardée pour le débogage.
     *
     * @param path fichier ou dossier en cause
     * @param action ce que l'outil essayait de faire (« lecture », « écriture »...)
     * @param error erreur d'origine
     * @return l'erreur à lever, de message « chemin : action impossible, cause »
     */
    static IOException wrap(Path path, String action, IOException error) {
        return new IOException(display(path) + " : " + action + " impossible, " + reason(error), error);
    }
}
