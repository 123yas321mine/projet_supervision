package tn.fss.supervision;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;

/** Entité JPA : une ligne de la table "serveurs". */
@Entity
@Table(name = "serveurs")
public class Serveur implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(nullable = false)
    private String hote;

    private int port;

    public Serveur() { }

    public Serveur(String nom, String hote, int port) {
        this.nom = nom;
        this.hote = hote;
        this.port = port;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getHote() { return hote; }
    public void setHote(String hote) { this.hote = hote; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
}
