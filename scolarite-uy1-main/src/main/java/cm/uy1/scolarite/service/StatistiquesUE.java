package cm.uy1.scolarite.service;

public class StatistiquesUE {
    private int total;
    private int nbAdmis;
    private int nbRattrapage;
    private int nbAjourne;
    private double moyenneGenerale;
    private double noteMax;
    private double noteMin;

    public int getTotal()              { return total; }
    public void setTotal(int t)        { this.total = t; }
    public int getNbAdmis()            { return nbAdmis; }
    public void setNbAdmis(int n)      { this.nbAdmis = n; }
    public int getNbRattrapage()       { return nbRattrapage; }
    public void setNbRattrapage(int n) { this.nbRattrapage = n; }
    public int getNbAjourne()          { return nbAjourne; }
    public void setNbAjourne(int n)    { this.nbAjourne = n; }
    public double getMoyenneGenerale() { return moyenneGenerale; }
    public void setMoyenneGenerale(double m) { this.moyenneGenerale = m; }
    public double getNoteMax()         { return noteMax; }
    public void setNoteMax(double m)   { this.noteMax = m; }
    public double getNoteMin()         { return noteMin; }
    public void setNoteMin(double m)   { this.noteMin = m; }

    public double getTauxAdmission() {
        return total == 0 ? 0.0 : (double) nbAdmis / total * 100.0;
    }
}
