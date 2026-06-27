package cm.uy1.scolarite.dao.impl;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IReferenceDAO;
import cm.uy1.scolarite.model.AnneeAcademique;
import cm.uy1.scolarite.model.Filiere;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReferenceDAOImpl implements IReferenceDAO {

    private final Connection conn;

    public ReferenceDAOImpl(Connection conn) { this.conn = conn; }

    // ----------------------------------------------------------------- Filières

    @Override
    public List<Filiere> lireFilieres() throws DAOException {
        String sql = "SELECT id, code, intitule FROM filieres ORDER BY code";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Filiere> liste = new ArrayList<>();
            while (rs.next()) {
                liste.add(new Filiere(rs.getInt("id"), rs.getString("code"), rs.getString("intitule")));
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des filières.", ex);
        }
    }

    @Override
    public void insererFiliere(Filiere f) throws DAOException {
        String sql = "INSERT INTO filieres (code, intitule) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getCode());
            ps.setString(2, f.getIntitule());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de l'insertion de la filière.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Une filière avec le code '"
                        + f.getCode() + "' existe déjà.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void mettreAJourFiliere(Filiere f) throws DAOException {
        String sql = "UPDATE filieres SET code=?, intitule=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getCode());
            ps.setString(2, f.getIntitule());
            ps.setInt(3, f.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de la mise à jour de la filière.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Le code '"
                        + f.getCode() + "' est déjà utilisé par une autre filière.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void supprimerFiliere(int id) throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM filieres WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new DAOException(
                        "Impossible de supprimer cette filière : des étudiants ou des UE y sont rattachés.", ex);
            }
            throw new DAOException("Erreur lors de la suppression de la filière.", ex);
        }
    }

    // ----------------------------------------------------------- Années académiques

    @Override
    public List<AnneeAcademique> lireAnnees() throws DAOException {
        String sql = "SELECT id, libelle FROM annees_academiques ORDER BY libelle DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AnneeAcademique> liste = new ArrayList<>();
            while (rs.next()) {
                liste.add(new AnneeAcademique(rs.getInt("id"), rs.getString("libelle")));
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des années.", ex);
        }
    }

    @Override
    public void insererAnnee(AnneeAcademique a) throws DAOException {
        String sql = "INSERT INTO annees_academiques (libelle) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getLibelle());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de l'insertion de l'année académique.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("L'année académique '"
                        + a.getLibelle() + "' existe déjà.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void mettreAJourAnnee(AnneeAcademique a) throws DAOException {
        String sql = "UPDATE annees_academiques SET libelle=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getLibelle());
            ps.setInt(2, a.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de la mise à jour de l'année académique.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("L'année académique '"
                        + a.getLibelle() + "' existe déjà.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void supprimerAnnee(int id) throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM annees_academiques WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new DAOException(
                        "Impossible de supprimer cette année : des notes y sont rattachées.", ex);
            }
            throw new DAOException("Erreur lors de la suppression de l'année académique.", ex);
        }
    }
}