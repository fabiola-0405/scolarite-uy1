package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.model.Niveau;
import cm.uy1.scolarite.model.UniteEnseignement;
import java.util.List;

public interface IUEDAO {
    void                    inserer(UniteEnseignement ue)               throws DAOException;
    List<UniteEnseignement> lireTous()                                  throws DAOException;
    List<UniteEnseignement> lireParFiliereNiveau(int filiereId, Niveau niveau) throws DAOException;
    void                    mettreAJour(UniteEnseignement ue)           throws DAOException;
    void                    supprimer(int id)                           throws DAOException;
}
