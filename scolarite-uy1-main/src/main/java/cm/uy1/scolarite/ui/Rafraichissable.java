package cm.uy1.scolarite.ui;

/**
 * Implémenté par un panneau qui doit recharger ses données chaque fois qu'il
 * redevient visible (les panneaux sont conservés en mémoire par le CardLayout,
 * donc une donnée modifiée ailleurs — nouvelle UE, nouvel étudiant, nouvelle
 * filière — ne s'y reflète pas sans rafraîchissement explicite).
 */
public interface Rafraichissable {
    void rafraichir();
}
