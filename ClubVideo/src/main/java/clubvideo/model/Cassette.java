package clubvideo.model;

import java.time.LocalDate;

public class Cassette {
    private int id;
    private String numeroCassette;
    private LocalDate dateAchat;
    private double prix;
    private String etat; // DISPONIBLE, LOUEE, HORS_SERVICE
    private int idTitre;
    private String nomTitre;
    private String auteur;
    private String libelleCategorie;
    private int duree;

    public Cassette() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumeroCassette() { return numeroCassette; }
    public void setNumeroCassette(String n) { this.numeroCassette = n; }
    public LocalDate getDateAchat() { return dateAchat; }
    public void setDateAchat(LocalDate d) { this.dateAchat = d; }
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public int getIdTitre() { return idTitre; }
    public void setIdTitre(int idTitre) { this.idTitre = idTitre; }
    public String getNomTitre() { return nomTitre; }
    public void setNomTitre(String nomTitre) { this.nomTitre = nomTitre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public String getLibelleCategorie() { return libelleCategorie; }
    public void setLibelleCategorie(String s) { this.libelleCategorie = s; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    @Override
    public String toString() { return numeroCassette + " - " + nomTitre; }
}
