package clubvideo.model;

import java.time.LocalDate;

public class Retour {
    private int id;
    private int idLocation;
    private int idAbonne;
    private int idCassette;
    private LocalDate dateRetour;
    private double penalite;
    private String observations;

    // Champs jointure
    private String nomAbonne;
    private String numeroCassette;
    private String nomTitre;

    public Retour() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdLocation() { return idLocation; }
    public void setIdLocation(int idLocation) { this.idLocation = idLocation; }
    public int getIdAbonne() { return idAbonne; }
    public void setIdAbonne(int idAbonne) { this.idAbonne = idAbonne; }
    public int getIdCassette() { return idCassette; }
    public void setIdCassette(int idCassette) { this.idCassette = idCassette; }
    public LocalDate getDateRetour() { return dateRetour; }
    public void setDateRetour(LocalDate dateRetour) { this.dateRetour = dateRetour; }
    public double getPenalite() { return penalite; }
    public void setPenalite(double penalite) { this.penalite = penalite; }
    public String getObservations() { return observations; }
    public void setObservations(String o) { this.observations = o; }
    public String getNomAbonne() { return nomAbonne; }
    public void setNomAbonne(String n) { this.nomAbonne = n; }
    public String getNumeroCassette() { return numeroCassette; }
    public void setNumeroCassette(String n) { this.numeroCassette = n; }
    public String getNomTitre() { return nomTitre; }
    public void setNomTitre(String n) { this.nomTitre = n; }
}
