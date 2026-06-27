package cm.uy1.scolarite.model;

public class UniteEnseignement {
    private int id;
    private String code;
    private String intitule;
    private int credits;
    private Filiere filiere;
    private Niveau niveau;
    private int semestre;   // 1 ou 2

    public int getId()                { return id; }
    public void setId(int id)         { this.id = id; }
    public String getCode()           { return code; }
    public void setCode(String c)     { this.code = c; }
    public String getIntitule()       { return intitule; }
    public void setIntitule(String i) { this.intitule = i; }
    public int getCredits()           { return credits; }
    public void setCredits(int c)     { this.credits = c; }
    public Filiere getFiliere()       { return filiere; }
    public void setFiliere(Filiere f) { this.filiere = f; }
    public Niveau getNiveau()         { return niveau; }
    public void setNiveau(Niveau n)   { this.niveau = n; }
    public int getSemestre()          { return semestre; }
    public void setSemestre(int s)    { this.semestre = s; }

    @Override public String toString() { return code + " — " + intitule; }
}
