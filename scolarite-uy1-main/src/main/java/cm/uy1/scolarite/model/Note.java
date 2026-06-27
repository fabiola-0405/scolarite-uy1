package cm.uy1.scolarite.model;

import java.time.LocalDateTime;

public class Note {
    private int id;
    private Etudiant etudiant;
    private UniteEnseignement ue;
    private AnneeAcademique annee;
    private Double noteCC;       // null = non saisi
    private Double noteExamen;   // null = non saisi
    private double moyenne;
    private Mention mention;
    private Statut statut;
    private Session session;
    private LocalDateTime dateSaisie;

    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }
    public Etudiant getEtudiant()       { return etudiant; }
    public void setEtudiant(Etudiant e) { this.etudiant = e; }
    public UniteEnseignement getUe()    { return ue; }
    public void setUe(UniteEnseignement u) { this.ue = u; }
    public AnneeAcademique getAnnee()   { return annee; }
    public void setAnnee(AnneeAcademique a) { this.annee = a; }
    public Double getNoteCC()           { return noteCC; }
    public void setNoteCC(Double n)     { this.noteCC = n; }
    public Double getNoteExamen()       { return noteExamen; }
    public void setNoteExamen(Double n) { this.noteExamen = n; }
    public double getMoyenne()          { return moyenne; }
    public void setMoyenne(double m)    { this.moyenne = m; }
    public Mention getMention()         { return mention; }
    public void setMention(Mention m)   { this.mention = m; }
    public Statut getStatut()           { return statut; }
    public void setStatut(Statut s)     { this.statut = s; }
    public Session getSession()         { return session; }
    public void setSession(Session s)   { this.session = s; }
    public LocalDateTime getDateSaisie(){ return dateSaisie; }
    public void setDateSaisie(LocalDateTime d) { this.dateSaisie = d; }

    public boolean isSaisieComplete() {
        return noteCC != null && noteExamen != null;
    }
}
