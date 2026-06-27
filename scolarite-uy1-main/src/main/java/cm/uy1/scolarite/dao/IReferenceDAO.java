package cm.uy1.scolarite.dao;

import cm.uy1.scolarite.model.AnneeAcademique;
import cm.uy1.scolarite.model.Filiere;
import java.util.List;

public interface IReferenceDAO {
    List<Filiere>         lireFilieres() throws DAOException;
    void                  insererFiliere(Filiere f)     throws DAOException;
    void                  mettreAJourFiliere(Filiere f) throws DAOException;
    void                  supprimerFiliere(int id)      throws DAOException;

    List<AnneeAcademique> lireAnnees()   throws DAOException;
    void                  insererAnnee(AnneeAcademique a)     throws DAOException;
    void                  mettreAJourAnnee(AnneeAcademique a) throws DAOException;
    void                  supprimerAnnee(int id)              throws DAOException;
}
