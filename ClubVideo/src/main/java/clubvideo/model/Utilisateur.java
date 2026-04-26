package clubvideo.model;

import java.time.LocalDateTime;

public class Utilisateur {
    private int id;
    private String login;
    private String motDePasse;
    private String role;
    private String nomComplet;
    private boolean actif;
    private LocalDateTime derniereConnexion;

    public Utilisateur() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime d) { this.derniereConnexion = d; }
}
