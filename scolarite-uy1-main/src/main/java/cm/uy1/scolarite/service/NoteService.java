package cm.uy1.scolarite.service;

import cm.uy1.scolarite.model.Mention;
import cm.uy1.scolarite.model.Note;
import cm.uy1.scolarite.model.Statut;

public class NoteService {

    public double calculerMoyenne(double noteCC, double noteExamen) {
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
