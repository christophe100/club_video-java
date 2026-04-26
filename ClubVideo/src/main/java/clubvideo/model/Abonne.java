package clubvideo.model;

import java.time.LocalDate;

public class Abonne {
    private int id;
    private String numeroAbonne;
    private String nomAbonne;
    private String prenomAbonne;
    private String adresseAbonne;
    private String telephone;
    private String email;
    private LocalDate dateAbonnement;
    private LocalDate dateExpiration;
    private int nombreLocation;
    private boolean actif;

    public Abonne() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumeroAbonne() { return numeroAbonne; }
    public void setNumeroAbonne(String n) { this.numeroAbonne = n; }
    public String getNomAbonne() { return nomAbonne; }
    public void setNomAbonne(String n) { this.nomAbonne = n; }
    public String getPrenomAbonne() { return prenomAbonne; }
    public void setPrenomAbonne(String p) { this.prenomAbonne = p; }
    public String getAdresseAbonne() { return adresseAbonne; }
    public void setAdresseAbonne(String a) { this.adresseAbonne = a; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String t) { this.telephone = t; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public LocalDate getDateAbonnement() { return dateAbonnement; }
    public void setDateAbonnement(LocalDate d) { this.dateAbonnement = d; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate d) { this.dateExpiration = d; }
    public int getNombreLocation() { return nombreLocation; }
    public void setNombreLocation(int n) { this.nombreLocation = n; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getNomComplet() { return prenomAbonne + " " + nomAbonne; }

    public boolean peutLouer() { return actif && nombreLocation < 3; }

    @Override
    public String toString() { return numeroAbonne + " - " + getNomComplet(); }
}
