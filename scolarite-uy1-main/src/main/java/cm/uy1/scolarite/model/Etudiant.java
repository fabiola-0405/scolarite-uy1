package cm.uy1.scolarite.model;

import java.time.LocalDate;

public class Etudiant {
    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private Filiere filiere;
    private Niveau niveau;
    private LocalDate dateNaissance;

    public int getId()                 { return id; }
    public void setId(int id)          { this.id = id; }
    public String getMatricule()       { return matricule; }
    public void setMatricule(String m) { this.matricule = m; }
    public String getNom()             { return nom; }
    public void setNom(String n)       { this.nom = n; }
    public String getPrenom()          { return prenom; }
    public void setPrenom(String p)    { this.prenom = p; }
    public Filiere getFiliere()        { return filiere; }
    public void setFiliere(Filiere f)  { this.filiere = f; }
    public Niveau getNiveau()          { return niveau; }
    public void setNiveau(Niveau n)    { this.niveau = n; }
    public LocalDate getDateNaissance(){ return dateNaissance; }
    public void setDateNaissance(LocalDate d) { this.dateNaissance = d; }

    public String getNomComplet() { return nom + " " + prenom; }
}
