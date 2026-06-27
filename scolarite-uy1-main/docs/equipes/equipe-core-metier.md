# Équipe Core & Métier

**Membres :** 3 étudiants  
**Périmètre :** `model/` + `service/` + `util/ValidationUtil.java`

## Responsabilités

Modéliser les entités du domaine et implémenter toute la logique métier :
calculs de moyennes, détermination des statuts/mentions, validation des saisies.

**Contrat envers les autres équipes :**  
- Fournir des POJO stables et documentés (getters/setters, `toString()`)
- Fournir `NoteService.traiterNote(Note)` avant que l'équipe IHM commence `NoteDialog`
- Fournir `ValidationUtil` avant que l'équipe IHM intègre les formulaires

---

## Fichiers assignés

### model/

| Fichier | Membre |
|---|---|
| `Statut.java` | Membre 1 |
| `Mention.java` | Membre 1 |
| `Niveau.java` | Membre 1 |
| `Session.java` | Membre 1 |
| `AnneeAcademique.java` | Membre 1 |
| `Filiere.java` | Membre 2 |
| `Etudiant.java` | Membre 2 |
| `UniteEnseignement.java` | Membre 3 |
| `Note.java` | Membre 3 |

### service/

| Fichier | Membres |
|---|---|
| `NoteService.java` | Membres 1 + 2 |
| `StatistiquesService.java` | Membre 3 |
| `StatistiquesUE.java` *(DTO)* | Membre 3 |

### util/

| Fichier | Membre |
|---|---|
| `ValidationUtil.java` | Membre 2 |

---

## Spécifications des classes

### `Statut.java` (enum)

```java
public enum Statut {
    ADMIS("Admis", "#27AE60"),
    RATTRAPAGE("Rattrapage", "#F39C12"),
    AJOURNE("Ajourné", "#E74C3C"),
    EN_ATTENTE("—", "#95A5A6");

    private final String libelle;
    private final String couleurHex;

    Statut(String libelle, String couleurHex) { ... }
    public String getLibelle()    { return libelle; }
    public String getCouleurHex() { return couleurHex; }
}
```

### `Mention.java` (enum)

```java
public enum Mention {
    TRES_BIEN("Très Bien"),
    BIEN("Bien"),
    ASSEZ_BIEN("Assez Bien"),
    PASSABLE("Passable"),
    INSUFFISANT("Insuffisant");

    private final String libelle;
    Mention(String libelle) { ... }
    public String getLibelle() { return libelle; }
}
```

### `Niveau.java` (enum)

```java
public enum Niveau {
    L1("L1"), L2("L2"), L3("L3"), M1("M1"), M2("M2");

    private final String libelle;
    Niveau(String libelle) { ... }
    public String getLibelle() { return libelle; }
}
```

### `Filiere.java`

Programme pur, sans niveau. Un même enregistrement (ex: "ICT") sert toute la promotion.

```java
public class Filiere {
    private int    id;
    private String code;      // "ICT"
    private String intitule;  // "Informatique & Télécommunications"
    // toString() → code  (pour affichage dans les JComboBox)
}
```

### `Etudiant.java`

Le `niveau` appartient à l'étudiant (niveau courant), pas à la filière.

```java
public class Etudiant {
    private int       id;
    private String    matricule;
    private String    nom;
    private String    prenom;
    private Filiere   filiere;
    private Niveau    niveau;        // L1..M2
    private LocalDate dateNaissance;

    public String getNomComplet() { return nom + " " + prenom; }
}
```

### `UniteEnseignement.java`

L'UE porte `filiere` + `niveau` + `semestre` (int 1 ou 2, année-agnostique).

```java
public class UniteEnseignement {
    private int     id;
    private String  code;       // "ICT308"
    private String  intitule;   // "Technologies Internet"
    private int     credits;    // 3
    private Filiere filiere;
    private Niveau  niveau;
    private int     semestre;   // 1 ou 2
    // toString() → code + " — " + intitule
}
```

### `Note.java`

Champs `noteCC` et `noteExamen` en **`Double` boxé** (pas `double`) pour autoriser `null` quand la note n'est pas encore saisie.

```java
public class Note {
    private int             id;
    private Etudiant        etudiant;
    private UniteEnseignement ue;
    private AnneeAcademique annee;     // année du relevé
    private Double          noteCC;     // null = non saisi
    private Double          noteExamen; // null = non saisi
    private double          moyenne;
    private Mention         mention;
    private Statut          statut;
    private Session         session;    // SESSION_NORMALE ou SESSION_RATTRAPAGE
    private LocalDateTime   dateSaisie;

    public boolean isSaisieComplete() {
        return noteCC != null && noteExamen != null;
    }

    // getters / setters pour tous les champs
    // toString() → "Note[etudiant=..., ue=..., annee=..., moy=...]"
}
```

> `session` est un enum `Session { SESSION_NORMALE, SESSION_RATTRAPAGE }` — préfixé
> `SESSION_` pour ne pas confondre avec `Statut.RATTRAPAGE` (le résultat de l'étudiant).
> `Session.java` est assigné au Membre 1.

### `NoteService.java`

```java
public class NoteService {

    public double calculerMoyenne(double noteCC, double noteExamen) {
        // Arrondi à 2 décimales
        return Math.round(((noteCC * 0.30) + (noteExamen * 0.70)) * 100.0) / 100.0;
    }

    public Statut determinerStatut(double moyenne) {
        if (moyenne >= 10.0) return Statut.ADMIS;
        if (moyenne >= 7.0)  return Statut.RATTRAPAGE;
        return Statut.AJOURNE;
    }

    public Mention determinerMention(double moyenne) {
        if (moyenne >= 16.0) return Mention.TRES_BIEN;
        if (moyenne >= 14.0) return Mention.BIEN;
        if (moyenne >= 12.0) return Mention.ASSEZ_BIEN;
        if (moyenne >= 10.0) return Mention.PASSABLE;
        return Mention.INSUFFISANT;
    }

    // Calcule et affecte moyenne/mention/statut sur la note passée en paramètre
    public Note traiterNote(Note note) {
        if (!note.isSaisieComplete()) {
            note.setStatut(Statut.EN_ATTENTE);
            return note;
        }
        double moy = calculerMoyenne(note.getNoteCC(), note.getNoteExamen());
        note.setMoyenne(moy);
        note.setMention(determinerMention(moy));
        note.setStatut(determinerStatut(moy));
        return note;
    }
}
```

### `ValidationUtil.java`

```java
public class ValidationUtil {

    // Lance IllegalArgumentException si hors [0.0, 20.0] ou non parsable
    public static double validerNote(String texte, String nomChamp) { ... }

    // Lance IllegalArgumentException si vide ou > 20 caractères
    public static String validerMatricule(String matricule) { ... }

    // Lance IllegalArgumentException si null ou blank
    public static String validerObligatoire(String valeur, String nomChamp) { ... }
}
```

---

## Dépendances vers les autres équipes

| Équipe | Ce que Core & Métier fournit | Ce que Core & Métier attend |
|---|---|---|
| Persistance | Classes `model.*` complètes | `INoteDAO`, `IEtudiantDAO` (interfaces) |
| IHM | `NoteService`, `ValidationUtil`, enums avec `getCouleurHex()` | Rien |
| Multithreading | `StatistiquesUE` (DTO) | Rien |
