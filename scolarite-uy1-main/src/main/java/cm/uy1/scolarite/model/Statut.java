package cm.uy1.scolarite.model;

public enum Statut {
    ADMIS("Admis", "#1E8E3E"),
    RATTRAPAGE("Rattrapage", "#F9AB00"),
    AJOURNE("Ajourné", "#D93025"),
    EN_ATTENTE("—", "#80868B");

    private final String libelle;
    private final String couleurHex;

    Statut(String libelle, String couleurHex) {
        this.libelle = libelle;
        this.couleurHex = couleurHex;
    }

    public String getLibelle()    { return libelle; }
    public String getCouleurHex() { return couleurHex; }
}
