package cm.uy1.scolarite.dao.impl;

import cm.uy1.scolarite.dao.DAOException;
import cm.uy1.scolarite.dao.INoteDAO;
import cm.uy1.scolarite.model.*;
import cm.uy1.scolarite.service.StatistiquesUE;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDAOImpl implements INoteDAO {

    private final Connection conn;

    public NoteDAOImpl(Connection conn) { this.conn = conn; }

    @Override
    public void inserer(Note n) throws DAOException {
        String sql = "INSERT INTO notes "
                + "(etudiant_id, ue_id, annee_id, note_cc, note_examen, moyenne, mention, statut, session) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            lierParametres(ps, n);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) n.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de l'insertion de la note.", ex);
        }
    }

    @Override
    public void mettreAJour(Note n) throws DAOException {
        String sql = "UPDATE notes SET note_cc=?, note_examen=?, moyenne=?, mention=?, statut=? "
                + "WHERE etudiant_id=? AND ue_id=? AND annee_id=? AND session=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, n.getNoteCC());
            ps.setObject(2, n.getNoteExamen());
            ps.setDouble(3, n.getMoyenne());
            ps.setString(4, n.getMention() != null ? n.getMention().name() : null);
            ps.setString(5, n.getStatut() != null ? n.getStatut().name() : null);
            ps.setInt(6, n.getEtudiant().getId());
            ps.setInt(7, n.getUe().getId());
            ps.setInt(8, n.getAnnee().getId());
            ps.setString(9, n.getSession().name());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la mise à jour de la note.", ex);
        }
    }

    @Override
    public void supprimer(int id) throws DAOException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM notes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression de la note.", ex);
        }
    }

    @Override
    public List<Note> lireParUE(int ueId, int anneeId, Session session) throws DAOException {
        String sql = baseSelect() + " WHERE n.ue_id=? AND n.annee_id=? AND n.session=? "
                + "ORDER BY e.nom, e.prenom";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ueId);
            ps.setInt(2, anneeId);
            ps.setString(3, session.name());
            return lireListe(ps);
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des notes de l'UE.", ex);
        }
    }

    @Override
    public List<Note> lireParEtudiant(int etudiantId) throws DAOException {
        String sql = baseSelect() + " WHERE n.etudiant_id=? ORDER BY u.code";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            return lireListe(ps);
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des notes de l'étudiant.", ex);
        }
    }

    @Override
    public Note lireUnique(int etudiantId, int ueId, int anneeId, Session session)
            throws DAOException {
        String sql = baseSelect()
                + " WHERE n.etudiant_id=? AND n.ue_id=? AND n.annee_id=? AND n.session=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, ueId);
            ps.setInt(3, anneeId);
            ps.setString(4, session.name());
            List<Note> res = lireListe(ps);
            return res.isEmpty() ? null : res.get(0);
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture de la note.", ex);
        }
    }

    @Override
    public StatistiquesUE getStatistiques(int ueId, int anneeId, Session session)
            throws DAOException {
        String sql =
                "SELECT COUNT(*) AS total, "
                        + "SUM(CASE WHEN statut='ADMIS' THEN 1 ELSE 0 END) AS nb_admis, "
                        + "SUM(CASE WHEN statut='RATTRAPAGE' THEN 1 ELSE 0 END) AS nb_rattrapage, "
                        + "SUM(CASE WHEN statut='AJOURNE' THEN 1 ELSE 0 END) AS nb_ajourne, "
                        + "ROUND(AVG(moyenne),2) AS moyenne_generale, "
                        + "MAX(moyenne) AS note_max, "
                        + "MIN(moyenne) AS note_min "
                        + "FROM notes WHERE ue_id=? AND annee_id=? AND session=? AND moyenne IS NOT NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ueId);
            ps.setInt(2, anneeId);
            ps.setString(3, session.name());
            try (ResultSet rs = ps.executeQuery()) {
                StatistiquesUE s = new StatistiquesUE();
                if (rs.next()) {
                    s.setTotal(rs.getInt("total"));
                    s.setNbAdmis(rs.getInt("nb_admis"));
                    s.setNbRattrapage(rs.getInt("nb_rattrapage"));
                    s.setNbAjourne(rs.getInt("nb_ajourne"));
                    s.setMoyenneGenerale(rs.getDouble("moyenne_generale"));
                    s.setNoteMax(rs.getDouble("note_max"));
                    s.setNoteMin(rs.getDouble("note_min"));
                }
                return s;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du calcul des statistiques.", ex);
        }
    }

    @Override
    public void exporterCSV(int ueId, int anneeId, Session session, String cheminFichier)
            throws DAOException {
        List<Note> notes = lireParUE(ueId, anneeId, session);
        try (PrintWriter pw = new PrintWriter(
                new FileWriter(cheminFichier, StandardCharsets.UTF_8))) {
            pw.println("Matricule,Nom,Prénom,Note CC,Note Examen,Moyenne,Mention,Statut");
            for (Note n : notes) {
                pw.printf("%s,%s,%s,%.2f,%.2f,%.2f,%s,%s%n",
                        n.getEtudiant().getMatricule(),
                        n.getEtudiant().getNom(),
                        n.getEtudiant().getPrenom(),
                        n.getNoteCC()     != null ? n.getNoteCC()     : 0.0,
                        n.getNoteExamen() != null ? n.getNoteExamen() : 0.0,
                        n.getMoyenne(),
                        n.getMention() != null ? n.getMention().name() : "N/A",
                        n.getStatut()  != null ? n.getStatut().name()  : "N/A"
                );
            }
        } catch (IOException ex) {
            throw new DAOException("Erreur lors de l'export CSV : " + cheminFichier);
        }
    }

    private void lierParametres(PreparedStatement ps, Note n) throws SQLException {
        ps.setInt(1, n.getEtudiant().getId());
        ps.setInt(2, n.getUe().getId());
        ps.setInt(3, n.getAnnee().getId());
        ps.setObject(4, n.getNoteCC());
        ps.setObject(5, n.getNoteExamen());
        ps.setDouble(6, n.getMoyenne());
        ps.setString(7, n.getMention() != null ? n.getMention().name() : null);
        ps.setString(8, n.getStatut() != null ? n.getStatut().name() : null);
        ps.setString(9, n.getSession().name());
    }

    private List<Note> lireListe(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Note> liste = new ArrayList<>();
            while (rs.next()) liste.add(mapper(rs));
            return liste;
        }
    }

    private String baseSelect() {
        return "SELECT n.id, n.note_cc, n.note_examen, n.moyenne, n.mention, n.statut, n.session, "
                + "e.id AS e_id, e.matricule, e.nom, e.prenom, "
                + "u.id AS u_id, u.code AS u_code, u.intitule AS u_intitule, "
                + "a.id AS a_id, a.libelle AS a_libelle "
                + "FROM notes n "
                + "JOIN etudiants e ON n.etudiant_id = e.id "
                + "JOIN unites_enseignement u ON n.ue_id = u.id "
                + "JOIN annees_academiques a ON n.annee_id = a.id";
    }

    private Note mapper(ResultSet rs) throws SQLException {
        Note n = new Note();
        n.setId(rs.getInt("id"));
        java.math.BigDecimal cc = rs.getBigDecimal("note_cc");
        n.setNoteCC(cc != null ? cc.doubleValue() : null);
        java.math.BigDecimal examen = rs.getBigDecimal("note_examen");
        n.setNoteExamen(examen != null ? examen.doubleValue() : null);
        n.setMoyenne(rs.getDouble("moyenne"));
        String mention = rs.getString("mention");
        if (mention != null) n.setMention(Mention.valueOf(mention));
        String statut = rs.getString("statut");
        if (statut != null) n.setStatut(Statut.valueOf(statut));
        n.setSession(Session.valueOf(rs.getString("session")));

        Etudiant e = new Etudiant();
        e.setId(rs.getInt("e_id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        n.setEtudiant(e);

        UniteEnseignement u = new UniteEnseignement();
        u.setId(rs.getInt("u_id"));
        u.setCode(rs.getString("u_code"));
        u.setIntitule(rs.getString("u_intitule"));
        n.setUe(u);

        n.setAnnee(new AnneeAcademique(rs.getInt("a_id"), rs.getString("a_libelle")));
        return n;
    }
}