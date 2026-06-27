package cm.uy1.scolarite.model;

public class Filiere {
    private int id;
    private String code;
    private String intitule;

    public Filiere() {}
    public Filiere(int id, String code, String intitule) {
        this.id = id; this.code = code; this.intitule = intitule;
    }

    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }
    public String getCode()         { return code; }
    public void setCode(String c)   { this.code = c; }
    public String getIntitule()     { return intitule; }
    public void setIntitule(String i) { this.intitule = i; }

    @Override public String toString() { return code; }
}
