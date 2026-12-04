package tn.fss.supervision;

/** Modèle JSON : l'état d'un serveur (équivalent de Operation dans le TP). */
public class StatutServeur {
    private String nom;
    private String hote;
    private int port;
    private String etat;      // "UP" ou "DOWN"
    private long latenceMs;   // -1 si DOWN

    public StatutServeur() { }

    public StatutServeur(String nom, String hote, int port, String etat, long latenceMs) {
        this.nom = nom;
        this.hote = hote;
        this.port = port;
        this.etat = etat;
        this.latenceMs = latenceMs;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getHote() { return hote; }
    public void setHote(String hote) { this.hote = hote; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public long getLatenceMs() { return latenceMs; }
    public void setLatenceMs(long latenceMs) { this.latenceMs = latenceMs; }
}
