package cm.uy1.scolarite.model;

public enum Mention {
    TRES_BIEN("Très Bien"),
    BIEN("Bien"),
    ASSEZ_BIEN("Assez Bien"),
    PASSABLE("Passable"),
    INSUFFISANT("Insuffisant");

    private final String libelle;
    Mention(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
