package tn.fss.supervision;

/** Un serveur à surveiller (aussi utilisé comme corps JSON du POST). */
public class Serveur {
    private String nom;
    private String hote;
    private int port;

    public Serveur() { }

    public Serveur(String nom, String hote, int port) {
        this.nom = nom;
        this.hote = hote;
        this.port = port;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getHote() { return hote; }
    public void setHote(String hote) { this.hote = hote; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
}
