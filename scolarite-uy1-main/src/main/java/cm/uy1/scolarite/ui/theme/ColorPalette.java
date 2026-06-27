package cm.uy1.scolarite.ui.theme;

import java.awt.Color;

/**
 * Jeton de couleurs — inspiration Material / Google. Une seule couleur primaire
 * (bleu Google), des surfaces blanches posées sur un fond gris très clair, et des
 * couleurs sémantiques restreintes pour les statuts.
 */
public final class ColorPalette {
    private ColorPalette() {}

    // Primaire (bleu Google) et ses déclinaisons
    public static final Color PRIMARY      = Color.decode("#1A73E8");
    public static final Color PRIMARY_DARK = Color.decode("#1763CC");
    public static final Color PRIMARY_SOFT = Color.decode("#E8F0FE"); // pastille active, sélection

    // La barre latérale est désormais claire (look Gmail / Classroom)
    public static final Color SIDEBAR_BG   = Color.WHITE;
    public static final Color ACCENT       = Color.decode("#1A73E8");

    // Fond applicatif (canvas) et surfaces
    public static final Color CANVAS       = Color.decode("#F6F8FC");
    public static final Color BG_CARD      = Color.WHITE;
    public static final Color BORDER       = Color.decode("#DADCE0");
    public static final Color HOVER        = Color.decode("#F1F3F4");

    // Couleurs de statut (palette Material)
    public static final Color ADMIS        = Color.decode("#1E8E3E");
    public static final Color RATTRAPAGE   = Color.decode("#F9AB00");
    public static final Color AJOURNE      = Color.decode("#D93025");
    public static final Color EN_ATTENTE   = Color.decode("#80868B");

    // Texte
    public static final Color TEXT_PRIMARY = Color.decode("#202124");
    public static final Color TEXT_MUTED   = Color.decode("#5F6368");
}
