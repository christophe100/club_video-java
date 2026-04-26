package clubvideo.model;

public class Titre {
    private int id;
    private String nomTitre;
    private String auteur;
    private int duree; // minutes
    private int idCategorie;
    private String libelleCategorie;
    private int annee;
    private String synopsis;

    public Titre() {}
    public Titre(int id, String nomTitre, String auteur, int duree, int idCategorie, String libelleCategorie, int annee, String synopsis) {
        this.id = id; this.nomTitre = nomTitre; this.auteur = auteur;
        this.duree = duree; this.idCategorie = idCategorie; this.libelleCategorie = libelleCategorie;
        this.annee = annee; this.synopsis = synopsis;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomTitre() { return nomTitre; }
    public void setNomTitre(String nomTitre) { this.nomTitre = nomTitre; }
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }
    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }
    public String getLibelleCategorie() { return libelleCategorie; }
    public void setLibelleCategorie(String libelleCategorie) { this.libelleCategorie = libelleCategorie; }
    public int getAnnee() { return annee; }
    public void setAnnee(int annee) { this.annee = annee; }
    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    @Override
    public String toString() { return nomTitre + " (" + annee + ")"; }
}
