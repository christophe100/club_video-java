# 🎬 Club Vidéo — Système de Gestion
**Projet HIT-T | JavaFX + JDBC + MySQL**

---

## 📁 Structure du projet

```
ClubVideo/
├── pom.xml                                ← Configuration Maven
├── sql/
│   └── club_video.sql                     ← Script BDD complet (MySQL)
└── src/main/java/
    └── clubvideo/
        ├── MainApp.java                   ← Point d'entrée (extends Application)
        ├── model/                         ← JavaBeans (7 classes)
        │   ├── Categorie.java
        │   ├── Titre.java
        │   ├── Cassette.java
        │   ├── Abonne.java
        │   ├── Location.java
        │   ├── Retour.java
        │   └── Utilisateur.java
        ├── dao/                           ← Accès base de données JDBC (6 classes)
        │   ├── CategorieDAO.java
        │   ├── TitreDAO.java
        │   ├── CassetteDAO.java
        │   ├── AbonneDAO.java
        │   ├── LocationDAO.java           ← inclut enregistrerRetour()
        │   └── UtilisateurDAO.java
        ├── util/                          ← Utilitaires (2 classes)
        │   ├── DatabaseConnection.java    ← Singleton JDBC
        │   └── SecurityUtil.java          ← Hachage SHA-256
        └── view/                          ← Interfaces JavaFX (12 classes)
            ├── BaseView.java              ← Styles et helpers communs
            ├── LoginView.java             ← Page d'authentification
            ├── MainView.java              ← Fenêtre principale + sidebar
            ├── AccueilView.java           ← Tableau de bord (KPIs)
            ├── CassetteView.java          ← CRUD Cassettes
            ├── TitreView.java             ← CRUD Titres
            ├── CategorieView.java         ← CRUD Catégories
            ├── AbonneView.java            ← CRUD Abonnés
            ├── LocationView.java          ← Gestion des locations
            ├── RetourView.java            ← Enregistrement des retours
            ├── HistoriqueView.java        ← Historique complet
            └── ContactView.java           ← Page de contact
```

---

## ⚙️ Installation et configuration

### 1. Base de données (DBeaver / MySQL)

1. Ouvrir DBeaver et se connecter à MySQL (localhost:3306)
2. Ouvrir le fichier `sql/club_video.sql`
3. Exécuter le script entier (F5 ou bouton Execute)
4. La base `club_video` est créée avec toutes les tables, triggers et données de test

**Comptes de test :**
| Login | Mot de passe | Rôle |
|-------|-------------|------|
| admin | admin123 | ADMINISTRATEUR |
| gestionnaire | (vide) | GESTIONNAIRE |

### 2. Configuration de la connexion BD

Éditer le fichier `src/main/java/clubvideo/util/DatabaseConnection.java` :
```java
private static final String URL      = "jdbc:mysql://localhost:3306/club_video?useSSL=false&serverTimezone=UTC";
private static final String USER     = "root";       // ← votre utilisateur MySQL
private static final String PASSWORD = "root";        // ← votre mot de passe MySQL
```

### 3a. Avec Maven (recommandé)

```bash
# Dans le répertoire ClubVideo/
mvn clean javafx:run
```

### 3b. Sans Maven (Eclipse manuel)

1. **File → Import → Existing Java Project** → sélectionner le dossier `ClubVideo`
2. Ajouter au Build Path :
   - `mysql-connector-java-8.x.jar` (télécharger sur https://dev.mysql.com/downloads/connector/j/)
   - Dossier `lib/` du SDK JavaFX 17 (télécharger sur https://openjfx.io/)
3. **Run Configurations** → Arguments VM :
   ```
   --module-path /chemin/vers/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Lancer `MainApp.java`

---

## 🎯 Fonctionnalités

| Page | Description |
|------|-------------|
| 🔐 **Login** | Authentification SHA-256, comptes admin/gestionnaire |
| 🏠 **Accueil** | Tableau de bord avec statistiques en temps réel |
| 📼 **Cassettes** | CRUD complet, recherche, états colorés |
| 🎞️ **Titres** | Catalogue des films avec synopsis |
| 🏷️ **Catégories** | Gestion des genres de films |
| 👥 **Abonnés** | CRUD + quota 3 cassettes max |
| 📋 **Locations** | Nouvelle location, filtres, alertes retard |
| ↩️ **Retours** | Retour avec calcul automatique des pénalités |
| 📊 **Historique** | Filtre par abonné, vue complète |
| 📞 **Contact** | Informations HIT-T |

---

## 📌 Règles métier implémentées

- **RG-01** : Un abonné ne peut pas avoir plus de **3 cassettes** simultanément (trigger SQL + contrôle Java)
- **RG-02** : Un même titre peut avoir **plusieurs exemplaires** (cassettes)
- **RG-03** : Chaque titre appartient à **une seule catégorie**
- **RG-04** : On conserve uniquement la **dernière date** de location pour un abonné + cassette (UNIQUE constraint)
- **RG-05** : Un abonné peut louer **plusieurs fois la même cassette**
- **RG-06** : Les retards génèrent une **pénalité** (100 FCFA/jour par défaut)

---

## 🏗️ Technologies

- **Java 17** avec **JavaFX 17**
- **JDBC** pour la connexion MySQL
- **MySQL 8** via DBeaver
- **Architecture MVC** (Model / DAO / View)
- **Patron Singleton** pour DatabaseConnection
- **SHA-256** pour les mots de passe

---

*HIT-T — Formation Facile | formationfacile.hitt.tg@gmail.com | 97 31 77 52*
