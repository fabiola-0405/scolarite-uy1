package cm.uy1.scolarite.dao.impl;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IUEDAO;
import cm.uy1.scolarite.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UEDAOImpl implements IUEDAO {

    private final Connection conn;

    public UEDAOImpl(Connection conn) { this.conn = conn; }

    @Override
    public void inserer(UniteEnseignement ue) throws DAOException {
        String sql = "INSERT INTO unites_enseignement "
                + "(code, intitule, credits, filiere_id, niveau, semestre) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ue.getCode());
            ps.setString(2, ue.getIntitule());
            ps.setInt(3, ue.getCredits());
            ps.setInt(4, ue.getFiliere().getId());
            ps.setString(5, ue.getNiveau().name());
            ps.setInt(6, ue.getSemestre());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) ue.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de l'insertion de l'UE.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Une UE avec le code '"
                        + ue.getCode() + "' existe déjà.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public List<UniteEnseignement> lireTous() throws DAOException {
        return executer(baseSelect() + " ORDER BY u.code", null, null);
    }

    @Override
    public List<UniteEnseignement> lireParFiliereNiveau(int filiereId, Niveau niveau)
            throws DAOException {
        return executer(baseSelect() + " WHERE u.filiere_id = ? AND u.niveau = ? ORDER BY u.code",
                filiereId, niveau);
    }

    @Override
    public void mettreAJour(UniteEnseignement ue) throws DAOException {
        String sql = "UPDATE unites_enseignement SET code=?, intitule=?, credits=?, "
                + "filiere_id=?, niveau=?, semestre=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ue.getCode());
            ps.setString(2, ue.getIntitule());
            ps.setInt(3, ue.getCredits());
            ps.setInt(4, ue.getFiliere().getId());
            ps.setString(5, ue.getNiveau().name());
            ps.setInt(6, ue.getSemestre());
            ps.setInt(7, ue.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de la mise à jour de l'UE.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Le code '"
                        + ue.getCode() + "' est déjà utilisé par une autre UE.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void supprimer(int id) throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM unites_enseignement WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new DAOException(
                        "Impossible de supprimer cette UE : des notes y sont rattachées.", ex);
            }
            throw new DAOException("Erreur lors de la suppression de l'UE.", ex);
        }
    }

    private List<UniteEnseignement> executer(String sql, Integer filiereId, Niveau niveau)
            throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filiereId != null) {
                ps.setInt(1, filiereId);
                ps.setString(2, niveau.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<UniteEnseignement> liste = new ArrayList<>();
                while (rs.next()) liste.add(mapper(rs));
                return liste;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des UE.", ex);
        }
    }

    private String baseSelect() {
        return "SELECT u.id, u.code, u.intitule, u.credits, u.niveau, u.semestre, "
                + "f.id AS f_id, f.code AS f_code, f.intitule AS f_intitule "
                + "FROM unites_enseignement u JOIN filieres f ON u.filiere_id = f.id";
    }

    private UniteEnseignement mapper(ResultSet rs) throws SQLException {
        UniteEnseignement u = new UniteEnseignement();
        u.setId(rs.getInt("id"));
        u.setCode(rs.getString("code"));
        u.setIntitule(rs.getString("intitule"));
        u.setCredits(rs.getInt("credits"));
        u.setNiveau(Niveau.valueOf(rs.getString("niveau")));
        u.setSemestre(rs.getInt("semestre"));
        u.setFiliere(new Filiere(rs.getInt("f_id"), rs.getString("f_code"),
                rs.getString("f_intitule")));
        return u;
    }
}