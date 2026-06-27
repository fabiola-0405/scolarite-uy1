package cm.uy1.scolarite.dao.impl;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.IEtudiantDAO;
import cm.uy1.scolarite.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAOImpl implements IEtudiantDAO {

    private final Connection conn;

    public EtudiantDAOImpl(Connection conn) { this.conn = conn; }

    @Override
    public void inserer(Etudiant e) throws DAOException {
        String sql = "INSERT INTO etudiants "
                + "(matricule, nom, prenom, filiere_id, niveau, date_naissance) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setInt(4, e.getFiliere().getId());
            ps.setString(5, e.getNiveau().name());
            ps.setDate(6, e.getDateNaissance() != null ? Date.valueOf(e.getDateNaissance()) : null);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de l'insertion de l'étudiant.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Un étudiant avec le matricule '"
                        + e.getMatricule() + "' existe déjà.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public List<Etudiant> lireTous() throws DAOException {
        String sql = baseSelect() + " ORDER BY e.nom, e.prenom";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Etudiant> liste = new ArrayList<>();
            while (rs.next()) liste.add(mapper(rs));
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des étudiants.", ex);
        }
    }

    @Override
    public Etudiant lireParId(int id) throws DAOException {
        String sql = baseSelect() + " WHERE e.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture de l'étudiant.", ex);
        }
    }

    @Override
    public Etudiant lireParMatricule(String matricule) throws DAOException {
        String sql = baseSelect() + " WHERE e.matricule = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture par matricule.", ex);
        }
    }

    @Override
    public void mettreAJour(Etudiant e) throws DAOException {
        String sql = "UPDATE etudiants SET matricule=?, nom=?, prenom=?, filiere_id=?, "
                + "niveau=?, date_naissance=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getMatricule());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setInt(4, e.getFiliere().getId());
            ps.setString(5, e.getNiveau().name());
            ps.setDate(6, e.getDateNaissance() != null ? Date.valueOf(e.getDateNaissance()) : null);
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DAOException daoEx = new DAOException("Erreur lors de la mise à jour de l'étudiant.", ex);
            if (daoEx.isDuplicateKey()) {
                throw new DAOException("Le matricule '"
                        + e.getMatricule() + "' est déjà utilisé par un autre étudiant.", ex);
            }
            throw daoEx;
        }
    }

    @Override
    public void supprimer(int id) throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM etudiants WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression de l'étudiant.", ex);
        }
    }

    @Override
    public List<Etudiant> rechercher(String query) throws DAOException {
        String sql = baseSelect()
                + " WHERE e.nom LIKE ? OR e.prenom LIKE ? OR e.matricule LIKE ?"
                + " ORDER BY e.nom, e.prenom";
        String motif = "%" + query + "%";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setString(2, motif);
            ps.setString(3, motif);
            try (ResultSet rs = ps.executeQuery()) {
                List<Etudiant> liste = new ArrayList<>();
                while (rs.next()) liste.add(mapper(rs));
                return liste;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche d'étudiants.", ex);
        }
    }

    private String baseSelect() {
        return "SELECT e.id, e.matricule, e.nom, e.prenom, e.niveau, e.date_naissance, "
                + "f.id AS f_id, f.code AS f_code, f.intitule AS f_intitule "
                + "FROM etudiants e JOIN filieres f ON e.filiere_id = f.id";
    }

    private Etudiant mapper(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setNiveau(Niveau.valueOf(rs.getString("niveau")));
        Date d = rs.getDate("date_naissance");
        if (d != null) e.setDateNaissance(d.toLocalDate());
        e.setFiliere(new Filiere(rs.getInt("f_id"), rs.getString("f_code"), rs.getString("f_intitule")));
        return e;
    }
}