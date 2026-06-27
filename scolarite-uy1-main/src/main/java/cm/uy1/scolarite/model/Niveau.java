package cm.uy1.scolarite.model;

public enum Niveau {
    L1("L1"), L2("L2"), L3("L3"), M1("M1"), M2("M2");

    private final String libelle;
    Niveau(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }

    @Override public String toString() { return libelle; }
}
