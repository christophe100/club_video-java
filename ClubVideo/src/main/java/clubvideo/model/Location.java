package clubvideo.model;

import java.time.LocalDate;

public class Location {
    private int id;
    private int idAbonne;
    private int idCassette;
    private LocalDate dateLocation;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private String statut; // EN_COURS, RETOURNEE, EN_RETARD
    private double montant;

    // Champs de jointure pour affichage
    private String nomAbonne;
    private String numeroCassette;
    private String nomTitre;
    private String numeroAbonne;

    public Location() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdAbonne() { return idAbonne; }
    public void setIdAbonne(int idAbonne) { this.idAbonne = idAbonne; }
    public int getIdCassette() { return idCassette; }
    public void setIdCassette(int idCassette) { this.idCassette = idCassette; }
    public LocalDate getDateLocation() { return dateLocation; }
    public void setDateLocation(LocalDate d) { this.dateLocation = d; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate d) { this.dateRetourPrevue = d; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate d) { this.dateRetourReelle = d; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getNomAbonne() { return nomAbonne; }
    public void setNomAbonne(String n) { this.nomAbonne = n; }
    public String getNumeroCassette() { return numeroCassette; }
    public void setNumeroCassette(String n) { this.numeroCassette = n; }
    public String getNomTitre() { return nomTitre; }
    public void setNomTitre(String n) { this.nomTitre = n; }
    public String getNumeroAbonne() { return numeroAbonne; }
    public void setNumeroAbonne(String n) { this.numeroAbonne = n; }

    public boolean isEnRetard() {
        return "EN_COURS".equals(statut) && dateRetourPrevue != null
                && LocalDate.now().isAfter(dateRetourPrevue);
    }
}
