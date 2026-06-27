package cm.uy1.scolarite;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.DatabaseConnection;
import cm.uy1.scolarite.ui.MainFrame;
import cm.uy1.scolarite.ui.theme.AppTheme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppTheme.apply();
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection db = DatabaseConnection.getInstance();
                AppContext ctx = new AppContext(db.getConnection());
                Runtime.getRuntime().addShutdownHook(new Thread(db::fermer));
                new MainFrame(ctx).setVisible(true);
            } catch (DAOException e) {
                JOptionPane.showMessageDialog(null,
                    "Impossible de démarrer l'application :\n" + e.getMessage()
                    + "\n\nVérifiez que MySQL est démarré (docker compose up -d) "
                    + "et que config.properties est correct.",
                    "Erreur de démarrage", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
