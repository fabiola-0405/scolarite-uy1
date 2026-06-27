package cm.uy1.scolarite.model;

public enum Session {
    SESSION_NORMALE("Normale"),
    SESSION_RATTRAPAGE("Rattrapage");

    private final String libelle;
    Session(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }

    @Override public String toString() { return libelle; }
}
