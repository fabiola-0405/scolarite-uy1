package cm.uy1.scolarite.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.UIScale;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Look & Feel de l'application — direction « Material / Google » : surfaces blanches sur
 * fond gris très clair, une seule couleur primaire, coins arrondis, typographie humaniste.
 *
 * <p>Gère aussi la mise à l'échelle de l'interface (HiDPI). Java sur Linux/Wayland (XWayland)
 * ignore souvent le facteur d'agrandissement du système : l'interface paraît alors minuscule
 * sur les écrans denses. {@link #configurerEchelle()} détecte le facteur réel et l'applique via
 * {@code flatlaf.uiScale}, qui met toute l'IHM à l'échelle de façon homogène.</p>
 */
public final class AppTheme {
    private AppTheme() {}

    private static final Preferences PREFS = Preferences.userRoot().node("cm/uy1/scolarite");
    private static final String CLE_ECHELLE = "uiScale"; // 0 = automatique

    private static boolean darkMode = false;
    private static String policeUI = "Dialog";

    /** Facteur d'échelle « système » déjà appliqué par la JVM (transform HiDPI), ≥ 1. */
    private static double echelleJvm = 1.0;
    /** Facteur physique total souhaité (1.0 = 100 %). 0 dans les préférences = automatique. */
    private static double echelleTotale = 1.0;

    public static void apply() {
        configurerEchelle();
        policeUI = choisirPolice();
        FlatLightLaf.setup();
        appliquerReglages();
    }

    public static void toggleDark(Window root) {
        darkMode = !darkMode;
        if (darkMode) FlatDarkLaf.setup(); else FlatLightLaf.setup();
        appliquerReglages();
        FlatLaf.updateUI();
        if (root != null) SwingUtilities.updateComponentTreeUI(root);
    }

    public static boolean isDark() { return darkMode; }

    // ============================================================ Mise à l'échelle

    /**
     * Détermine le facteur d'échelle réel et le pousse dans {@code flatlaf.uiScale} AVANT
     * l'initialisation du Look & Feel (la propriété est lue à ce moment-là).
     */
    private static void configurerEchelle() {
        echelleJvm = echelleJvm();
        double stockee = lirePref();
        echelleTotale = stockee > 0 ? stockee : detecterEchelleTotale();
        appliquerProprieteEchelle();
    }

    private static void appliquerProprieteEchelle() {
        // flatlaf.uiScale = facteur « utilisateur » par-dessus l'échelle déjà gérée par la JVM.
        double ui = clamp(echelleTotale / echelleJvm, 0.5, 3.0);
        System.setProperty("flatlaf.uiScale", String.format(java.util.Locale.ROOT, "%.3f", ui));
    }

    /** Facteur total détecté automatiquement (échelle système × agrandissement texte). */
    private static double detecterEchelleTotale() {
        double texte = facteurTexteGnome();           // 1.0 par défaut
        double appareil;
        if (echelleJvm > 1.05) {
            appareil = echelleJvm;                     // la JVM gère déjà le HiDPI
        } else {
            appareil = echelleLogiqueGnome();          // Wayland : natif / logique
            if (appareil <= 0) {
                double dpi = dpiPhysique();
                appareil = dpi > 0 ? dpi / 96.0 : 1.0;
            }
        }
        return clamp(arrondi(appareil * texte, 0.25), 1.0, 3.0);
    }

    /** Échelle HiDPI déjà appliquée par la JVM (≥ 1). */
    private static double echelleJvm() {
        try {
            return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration().getDefaultTransform().getScaleX();
        } catch (Exception e) {
            return 1.0;
        }
    }

    /** Facteur d'agrandissement du texte GNOME (gsettings text-scaling-factor). */
    private static double facteurTexteGnome() {
        String v = sortieCommande("gsettings", "get", "org.gnome.desktop.interface",
            "text-scaling-factor");
        try {
            return v != null ? clamp(Double.parseDouble(v.trim()), 0.5, 3.0) : 1.0;
        } catch (NumberFormatException e) {
            return 1.0;
        }
    }

    /**
     * Échelle « périphérique » telle que GNOME la calcule sous Wayland :
     * pixels natifs (xrandr) ÷ pixels logiques (mode ÷ scale de {@code ~/.config/monitors.xml}).
     */
    private static double echelleLogiqueGnome() {
        try {
            Path f = Path.of(System.getProperty("user.home"), ".config", "monitors.xml");
            if (!Files.isReadable(f)) return 0;
            String xml = Files.readString(f);
            String bloc = blocPrimaire(xml);
            if (bloc == null) return 0;
            Matcher ms = Pattern.compile("<scale>([\\d.]+)</scale>").matcher(bloc);
            Matcher mw = Pattern.compile("<width>(\\d+)</width>").matcher(bloc);
            if (!ms.find() || !mw.find()) return 0;
            double scale = Double.parseDouble(ms.group(1));
            double modeLargeur = Double.parseDouble(mw.group(1));
            double logique = modeLargeur / scale;
            double natif = largeurNativeXrandr();
            if (logique <= 0 || natif <= 0) return scale;       // au moins le scale fractionnaire
            return natif / logique;
        } catch (Exception e) {
            return 0;
        }
    }

    private static String blocPrimaire(String xml) {
        String[] blocs = xml.split("<logicalmonitor>");
        String premier = null;
        for (String b : blocs) {
            if (!b.contains("<scale>")) continue;
            if (premier == null) premier = b;
            if (b.contains("<primary>yes</primary>")) return b;
        }
        return premier;
    }

    private static double largeurNativeXrandr() {
        String out = sortieCommande("sh", "-c", "xrandr --query");
        if (out == null) return 0;
        Matcher m = Pattern.compile("connected\\s+(?:primary\\s+)?(\\d+)x(\\d+)").matcher(out);
        return m.find() ? Double.parseDouble(m.group(1)) : 0;
    }

    /** DPI physique réel via xrandr (taille mm + résolution native). 0 si indéterminé. */
    private static double dpiPhysique() {
        String out = sortieCommande("sh", "-c", "xrandr --query");
        if (out == null) return 0;
        Matcher geo = Pattern.compile("connected\\s+(?:primary\\s+)?(\\d+)x(\\d+)").matcher(out);
        Matcher mm  = Pattern.compile("(\\d+)mm x (\\d+)mm").matcher(out);
        if (geo.find() && mm.find()) {
            double px = Double.parseDouble(geo.group(1));
            double largeurMm = Double.parseDouble(mm.group(1));
            if (largeurMm > 0) return px / (largeurMm / 25.4);
        }
        return 0;
    }

    private static String sortieCommande(String... cmd) {
        if (!System.getProperty("os.name", "").toLowerCase().contains("linux")) return null;
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String l;
                while ((l = r.readLine()) != null) sb.append(l).append('\n');
            }
            p.waitFor();
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private static double lirePref() {
        // Priorité : propriété système > variables d'environnement > préférences enregistrées.
        Double p = parse(System.getProperty("scolarite.uiScale"));
        if (p != null) return p;
        p = parse(System.getenv("SCOLARITE_UI_SCALE"));
        if (p != null) return p;
        p = parse(System.getenv("GDK_SCALE"));
        if (p != null) return p;
        return PREFS.getDouble(CLE_ECHELLE, 0);
    }

    private static Double parse(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            double v = Double.parseDouble(s.trim());
            return v > 0 ? clamp(v, 0.5, 3.0) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Facteur total courant (1.0 = 100 %). */
    public static double echelleCourante() { return echelleTotale; }

    /** {@code true} si l'échelle suit la détection automatique (aucune valeur fixée). */
    public static boolean echelleAutomatique() { return lirePref() <= 0; }

    /**
     * Change l'échelle d'affichage. {@code total <= 0} rétablit la détection automatique.
     * La valeur est enregistrée ; l'appelant doit reconstruire l'IHM pour la voir appliquée.
     */
    public static void definirEchelle(double total) {
        if (total <= 0) {
            PREFS.remove(CLE_ECHELLE);
            echelleTotale = detecterEchelleTotale();
        } else {
            double v = clamp(total, 0.5, 3.0);
            PREFS.putDouble(CLE_ECHELLE, v);
            echelleTotale = v;
        }
        appliquerProprieteEchelle();
        if (darkMode) FlatDarkLaf.setup(); else FlatLightLaf.setup();
        appliquerReglages();
    }

    // ================================================================ Réglages LAF

    /** Première police disponible la plus proche de l'esprit Google (humaniste, géométrique). */
    private static String choisirPolice() {
        var dispo = java.util.Set.of(GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getAvailableFontFamilyNames());
        for (String f : new String[]{"Inter", "Roboto", "Google Sans", "Adwaita Sans",
                                     "Cantarell", "Noto Sans", "Segoe UI", "DejaVu Sans"}) {
            if (dispo.contains(f)) return f;
        }
        return "Dialog";
    }

    private static void appliquerReglages() {
        // Typographie de base (≈ corps Material 14). Cette police est posée APRÈS l'init du LAF :
        // FlatLaf ne la met donc plus à l'échelle automatiquement → on applique UIScale nous-mêmes,
        // sinon les composants standard (tables, combos, boutons) resteraient en 14 px alors que
        // les libellés dessinés via police() sont, eux, à l'échelle.
        UIManager.put("defaultFont", police(Font.PLAIN, 14f));

        // Coins arrondis généralisés
        UIManager.put("Button.arc", 18);
        UIManager.put("Component.arc", 12);
        UIManager.put("ProgressBar.arc", 8);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.track", clair());

        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);

        if (!darkMode) {
            UIManager.put("Panel.background", ColorPalette.CANVAS);
            UIManager.put("Viewport.background", ColorPalette.BG_CARD);
            UIManager.put("ScrollPane.background", ColorPalette.BG_CARD);
            UIManager.put("Component.focusColor", ColorPalette.PRIMARY);
            UIManager.put("Component.borderColor", ColorPalette.BORDER);

            UIManager.put("Table.background", ColorPalette.BG_CARD);
            UIManager.put("Table.foreground", ColorPalette.TEXT_PRIMARY);
            UIManager.put("Table.gridColor", Color.decode("#ECEDEF"));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
            UIManager.put("Table.selectionBackground", ColorPalette.PRIMARY_SOFT);
            UIManager.put("Table.selectionForeground", ColorPalette.TEXT_PRIMARY);
            UIManager.put("TableHeader.background", ColorPalette.BG_CARD);
            UIManager.put("TableHeader.foreground", ColorPalette.TEXT_MUTED);
            UIManager.put("TableHeader.separatorColor", Color.decode("#ECEDEF"));
            UIManager.put("TableHeader.bottomSeparatorColor", ColorPalette.BORDER);

            UIManager.put("List.selectionBackground", ColorPalette.PRIMARY_SOFT);
            UIManager.put("List.selectionForeground", ColorPalette.TEXT_PRIMARY);
            UIManager.put("ComboBox.selectionBackground", ColorPalette.PRIMARY_SOFT);
            UIManager.put("ComboBox.selectionForeground", ColorPalette.TEXT_PRIMARY);

            UIManager.put("Button.default.background", ColorPalette.PRIMARY);
            UIManager.put("Button.default.foreground", Color.WHITE);
            UIManager.put("Button.default.focusedBackground", ColorPalette.PRIMARY_DARK);
            UIManager.put("Button.default.hoverBackground", ColorPalette.PRIMARY_DARK);

            UIManager.put("TabbedPane.selectedBackground", ColorPalette.BG_CARD);
            UIManager.put("TabbedPane.underlineColor", ColorPalette.PRIMARY);
            UIManager.put("TabbedPane.contentAreaColor", ColorPalette.BORDER);
        }

        UIManager.put("Table.rowHeight", 40);
        UIManager.put("TableHeader.height", 40);
    }

    private static Color clair() { return Color.decode("#F1F3F4"); }

    // ==================================================================== Helpers

    /**
     * Police mise à l'échelle de l'IHM. Les polices créées manuellement ne sont pas
     * mises à l'échelle automatiquement par FlatLaf : on applique {@link UIScale} ici pour
     * rester cohérent avec la police par défaut.
     */
    public static Font police(int style, float taille) {
        return new Font(policeUI, style, Math.round(UIScale.scale(taille)));
    }

    /** Met une dimension en pixels à l'échelle de l'IHM (pour les composants dessinés main). */
    public static int px(int valeur) { return Math.round(UIScale.scale((float) valeur)); }

    /** Transforme un bouton en action primaire bleue pleine (style « Material filled »). */
    public static JButton primaire(JButton b) {
        b.setBackground(ColorPalette.PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static double arrondi(double v, double pas) {
        return Math.round(v / pas) * pas;
    }
}
