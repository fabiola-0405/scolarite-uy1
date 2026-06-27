package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.model.Session;
import cm.uy1.scolarite.service.StatistiquesUE;
import java.util.List;

public interface INoteDAO {
    void           inserer(Note n)                                                        throws DAOException;
    List<Note>     lireParUE(int ueId, int anneeId, Session session)                     throws DAOException;
    List<Note>     lireParEtudiant(int etudiantId)                                       throws DAOException;
    Note           lireUnique(int etudiantId, int ueId, int anneeId, Session session)    throws DAOException;
    void           mettreAJour(Note n)                                                   throws DAOException;
    void           supprimer(int id)                                                     throws DAOException;
    StatistiquesUE getStatistiques(int ueId, int anneeId, Session session)               throws DAOException;
    void           exporterCSV(int ueId, int anneeId, Session session, String cheminFichier) throws DAOException;
}