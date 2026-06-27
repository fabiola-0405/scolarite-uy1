package cm.uy1.scolarite;

import cm.uy1.scolarite.dao.*;
import cm.uy1.scolarite.dao.impl.*;
import cm.uy1.scolarite.service.NoteService;
import cm.uy1.scolarite.service.StatistiquesService;

import java.sql.Connection;

/**
 * Contexte applicatif partagé : une seule connexion JDBC, et les DAO/services qui s'appuient
 * dessus. Construit une fois au démarrage et transmis aux écrans.
 */
public class AppContext {
    public final IEtudiantDAO etudiantDAO;
    public final IUEDAO ueDAO;
    public final INoteDAO noteDAO;
    public final IReferenceDAO referenceDAO;
    public final NoteService noteService;
    public final StatistiquesService statistiquesService;

    public AppContext(Connection conn) {
        this.etudiantDAO = new EtudiantDAOImpl(conn);
        this.ueDAO = new UEDAOImpl(conn);
        this.noteDAO = new NoteDAOImpl(conn);
        this.referenceDAO = new ReferenceDAOImpl(conn);
        this.noteService = new NoteService();
        this.statistiquesService = new StatistiquesService(noteDAO);
    }
}
