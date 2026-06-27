package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.model.Etudiant;
import java.util.List;

public interface IEtudiantDAO {
    void           inserer(Etudiant e)         throws DAOException;
    List<Etudiant> lireTous()                  throws DAOException;
    Etudiant       lireParId(int id)           throws DAOException;
    Etudiant       lireParMatricule(String m)  throws DAOException;
    void           mettreAJour(Etudiant e)     throws DAOException;
    void           supprimer(int id)           throws DAOException;
    List<Etudiant> rechercher(String query)    throws DAOException;
}
