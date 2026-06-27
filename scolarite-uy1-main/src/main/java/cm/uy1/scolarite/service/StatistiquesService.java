package cm.uy1.scolarite.service;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.INoteDAO;
import cm.uy1.scolarite.model.Session;

public class StatistiquesService {
    private final INoteDAO noteDAO;

    public StatistiquesService(INoteDAO noteDAO) {
        this.noteDAO = noteDAO;
    }

    public StatistiquesUE calculer(int ueId, int anneeId, Session session) throws DAOException {
        return noteDAO.getStatistiques(ueId, anneeId, session);
    }
}
