package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.function.BooleanSupplier;

/**
 * Choix d'un menu en cercle. Un premier clic le présente, un second, sur l'encoche verte, le valide.
 *
 * @param name      nom, pour le journal
 * @param style     style du bouton dans le skin
 * @param picture   image posée sur le bouton, ou {@code null} si le style suffit
 * @param price     texte de l'étiquette, ou {@code null} pour ne pas en mettre
 * @param angle     place sur le cercle, en degrés, 90 en haut
 * @param available vrai si le choix peut être validé maintenant, par exemple si l'or suffit
 * @param preview   présente le choix, au premier clic
 * @param confirm   applique le choix, au second clic
 */
record MenuOption(String name, String style, TextureRegion picture, String price, float angle, BooleanSupplier available,
                  Runnable preview, Runnable confirm) {}
