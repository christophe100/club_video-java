-- ============================================================
-- BASE DE DONNÉES : CLUB VIDEO
-- Outil : DBeaver / MySQL
-- Auteur : Projet HIT-T
-- ============================================================

DROP DATABASE IF EXISTS club_video;
CREATE DATABASE club_video CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE club_video;

-- ============================================================
-- TABLE : CATEGORIE
-- ============================================================
CREATE TABLE CATEGORIE (
    id_categorie    INT AUTO_INCREMENT PRIMARY KEY,
    code_categorie  VARCHAR(10)  NOT NULL UNIQUE,
    libelle         VARCHAR(100) NOT NULL,
    description     TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE : TITRE
-- Chaque titre appartient à une seule catégorie
-- Pour un même titre, il peut exister plusieurs cassettes
-- ============================================================
CREATE TABLE TITRE (
    id_titre        INT AUTO_INCREMENT PRIMARY KEY,
    nom_titre       VARCHAR(200) NOT NULL,
    auteur          VARCHAR(150) NOT NULL,
    duree           INT          NOT NULL COMMENT 'Durée en minutes',
    id_categorie    INT          NOT NULL,
    annee           YEAR,
    synopsis        TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_titre_categorie FOREIGN KEY (id_categorie)
        REFERENCES CATEGORIE(id_categorie) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- TABLE : CASSETTE
-- Chaque cassette est un exemplaire physique d'un titre
-- ============================================================
CREATE TABLE CASSETTE (
    id_cassette     INT AUTO_INCREMENT PRIMARY KEY,
    numero_cassette VARCHAR(20)     NOT NULL UNIQUE COMMENT 'Code barre ou numéro physique',
    date_achat      DATE           NOT NULL,
    prix            DECIMAL(10,2)  NOT NULL,
    etat            ENUM('DISPONIBLE','LOUEE','HORS_SERVICE') DEFAULT 'DISPONIBLE',
    id_titre        INT            NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cassette_titre FOREIGN KEY (id_titre)
        REFERENCES TITRE(id_titre) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- TABLE : ABONNE
-- Un abonné ne peut pas avoir plus de 3 cassettes en même temps
-- ============================================================
CREATE TABLE ABONNE (
    id_abonne           INT AUTO_INCREMENT PRIMARY KEY,
    numero_abonne       VARCHAR(20)  NOT NULL UNIQUE,
    nom_abonne          VARCHAR(100) NOT NULL,
    prenom_abonne       VARCHAR(100),
    adresse_abonne      VARCHAR(255) NOT NULL,
    telephone           VARCHAR(20),
    email               VARCHAR(150),
    date_abonnement     DATE         NOT NULL,
    date_expiration     DATE,
    nombre_location     INT          DEFAULT 0 CHECK (nombre_location >= 0 AND nombre_location <= 3),
    actif               BOOLEAN      DEFAULT TRUE,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE : LOCATION
-- On ne garde que la dernière date de location pour un abonné
-- et une cassette donnée (clé unique composée)
-- ============================================================
CREATE TABLE LOCATION (
    id_location     INT AUTO_INCREMENT PRIMARY KEY,
    id_abonne       INT  NOT NULL,
    id_cassette     INT  NOT NULL,
    date_location   DATE NOT NULL,
    date_retour_prevue DATE NOT NULL COMMENT 'Date de retour prévue',
    date_retour_reelle DATE NULL     COMMENT 'Date de retour effective (NULL = pas encore rendu)',
    statut          ENUM('EN_COURS','RETOURNEE','EN_RETARD') DEFAULT 'EN_COURS',
    montant         DECIMAL(10,2),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- Un abonné + une cassette => on garde seulement la dernière location
    CONSTRAINT uq_location UNIQUE (id_abonne, id_cassette),
    CONSTRAINT fk_location_abonne  FOREIGN KEY (id_abonne)
        REFERENCES ABONNE(id_abonne) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_location_cassette FOREIGN KEY (id_cassette)
        REFERENCES CASSETTE(id_cassette) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ============================================================
-- TABLE : RETOUR (saisie des retours)
-- ============================================================
CREATE TABLE RETOUR (
    id_retour       INT AUTO_INCREMENT PRIMARY KEY,
    id_location     INT  NOT NULL,
    id_abonne       INT  NOT NULL,
    id_cassette     INT  NOT NULL,
    date_retour     DATE NOT NULL,
    penalite        DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Pénalité pour retard',
    observations    TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_retour_location FOREIGN KEY (id_location)
        REFERENCES LOCATION(id_location) ON DELETE RESTRICT,
    CONSTRAINT fk_retour_abonne   FOREIGN KEY (id_abonne)
        REFERENCES ABONNE(id_abonne) ON DELETE RESTRICT,
    CONSTRAINT fk_retour_cassette FOREIGN KEY (id_cassette)
        REFERENCES CASSETTE(id_cassette) ON DELETE RESTRICT
);

-- ============================================================
-- TABLE : UTILISATEUR (authentification)
-- ============================================================
CREATE TABLE UTILISATEUR (
    id_user     INT AUTO_INCREMENT PRIMARY KEY,
    login       VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL COMMENT 'Mot de passe hashé SHA-256',
    role        ENUM('ADMIN','GESTIONNAIRE','CAISSIER') DEFAULT 'GESTIONNAIRE',
    nom_complet VARCHAR(150),
    actif       BOOLEAN DEFAULT TRUE,
    derniere_connexion TIMESTAMP NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- TRIGGERS
-- ============================================================

DELIMITER $$

-- Trigger : Incrémenter nombre_location à la création d'une location
CREATE TRIGGER trg_incr_location
AFTER INSERT ON LOCATION
FOR EACH ROW
BEGIN
    UPDATE ABONNE
    SET nombre_location = nombre_location + 1
    WHERE id_abonne = NEW.id_abonne;

    UPDATE CASSETTE
    SET etat = 'LOUEE'
    WHERE id_cassette = NEW.id_cassette;
END$$

-- Trigger : Décrémenter nombre_location au retour
CREATE TRIGGER trg_decr_location
AFTER INSERT ON RETOUR
FOR EACH ROW
BEGIN
    UPDATE ABONNE
    SET nombre_location = nombre_location - 1
    WHERE id_abonne = NEW.id_abonne AND nombre_location > 0;

    UPDATE CASSETTE
    SET etat = 'DISPONIBLE'
    WHERE id_cassette = NEW.id_cassette;

    UPDATE LOCATION
    SET statut = 'RETOURNEE', date_retour_reelle = NEW.date_retour
    WHERE id_location = NEW.id_location;
END$$

-- Trigger : Vérifier la limite de 3 cassettes avant insertion d'une location
CREATE TRIGGER trg_check_limit
BEFORE INSERT ON LOCATION
FOR EACH ROW
BEGIN
    DECLARE nb INT;
    SELECT nombre_location INTO nb FROM ABONNE WHERE id_abonne = NEW.id_abonne;
    IF nb >= 3 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Cet abonné a déjà atteint la limite de 3 cassettes louées.';
    END IF;
END$$

DELIMITER ;

-- ============================================================
-- VUES UTILES
-- ============================================================

-- Vue : Locations en cours avec détails
CREATE VIEW v_locations_en_cours AS
SELECT
    l.id_location,
    a.numero_abonne,
    CONCAT(a.prenom_abonne, ' ', a.nom_abonne) AS abonne,
    a.telephone,
    c.numero_cassette,
    t.nom_titre AS titre,
    t.auteur,
    cat.libelle AS categorie,
    l.date_location,
    l.date_retour_prevue,
    DATEDIFF(CURDATE(), l.date_retour_prevue) AS jours_retard
FROM LOCATION l
JOIN ABONNE  a   ON l.id_abonne   = a.id_abonne
JOIN CASSETTE c  ON l.id_cassette = c.id_cassette
JOIN TITRE    t  ON c.id_titre    = t.id_titre
JOIN CATEGORIE cat ON t.id_categorie = cat.id_categorie
WHERE l.statut = 'EN_COURS';

-- Vue : Stock de cassettes disponibles
CREATE VIEW v_cassettes_disponibles AS
SELECT
    c.id_cassette,
    c.numero_cassette,
    t.nom_titre,
    t.auteur,
    t.duree,
    c.prix,
    cat.libelle AS categorie,
    c.date_achat
FROM CASSETTE c
JOIN TITRE t     ON c.id_titre      = t.id_titre
JOIN CATEGORIE cat ON t.id_categorie = cat.id_categorie
WHERE c.etat = 'DISPONIBLE';

-- Vue : Historique complet des locations par abonné
CREATE VIEW v_historique_locations AS
SELECT
    a.numero_abonne,
    CONCAT(a.prenom_abonne, ' ', a.nom_abonne) AS abonne,
    t.nom_titre,
    c.numero_cassette,
    l.date_location,
    l.date_retour_prevue,
    COALESCE(r.date_retour, 'Non rendu') AS date_retour,
    l.statut,
    COALESCE(r.penalite, 0) AS penalite
FROM LOCATION l
JOIN ABONNE   a ON l.id_abonne   = a.id_abonne
JOIN CASSETTE c ON l.id_cassette = c.id_cassette
JOIN TITRE    t ON c.id_titre    = t.id_titre
LEFT JOIN RETOUR r ON r.id_location = l.id_location
ORDER BY l.date_location DESC;

-- ============================================================
-- DONNÉES DE TEST
-- ============================================================

-- Catégories
INSERT INTO CATEGORIE (code_categorie, libelle, description) VALUES
('ACT', 'Action', 'Films d''action et aventure'),
('COM', 'Comédie', 'Films comiques et humoristiques'),
('DRA', 'Drame', 'Films dramatiques'),
('HOR', 'Horreur', 'Films d''horreur et suspense'),
('SF',  'Science-Fiction', 'Films de science-fiction'),
('DOC', 'Documentaire', 'Documentaires et reportages'),
('ANI', 'Animation', 'Films d''animation');

-- Titres
INSERT INTO TITRE (nom_titre, auteur, duree, id_categorie, annee) VALUES
('Terminator 2', 'James Cameron', 137, 1, 1991),
('Matrix', 'Wachowski', 136, 5, 1999),
('Le Roi Lion', 'Roger Allers', 88, 7, 1994),
('Titanic', 'James Cameron', 194, 3, 1997),
('Scary Movie', 'Keenen Ivory Wayans', 88, 4, 2000),
('Jurassic Park', 'Steven Spielberg', 127, 1, 1993),
('Le Silence des Agneaux', 'Jonathan Demme', 118, 4, 1991),
('Forrest Gump', 'Robert Zemeckis', 142, 3, 1994);

-- Cassettes
INSERT INTO CASSETTE (numero_cassette, date_achat, prix, etat, id_titre) VALUES
('CAS-001', '2020-01-15', 1500, 'DISPONIBLE', 1),
('CAS-002', '2020-01-15', 1500, 'DISPONIBLE', 1),
('CAS-003', '2020-02-10', 1500, 'DISPONIBLE', 2),
('CAS-004', '2020-02-10', 1500, 'DISPONIBLE', 2),
('CAS-005', '2020-03-05', 1200, 'DISPONIBLE', 3),
('CAS-006', '2020-03-05', 1800, 'DISPONIBLE', 4),
('CAS-007', '2020-04-12', 1000, 'DISPONIBLE', 5),
('CAS-008', '2020-05-20', 1500, 'DISPONIBLE', 6),
('CAS-009', '2020-06-08', 1700, 'DISPONIBLE', 7),
('CAS-010', '2020-07-15', 1600, 'DISPONIBLE', 8);

-- Abonnés
INSERT INTO ABONNE (numero_abonne, nom_abonne, prenom_abonne, adresse_abonne, telephone, email, date_abonnement, date_expiration, nombre_location) VALUES
('AB-001', 'KOKOU', 'Ama', '12 Rue du Marché, Lomé', '90112233', 'ama.kokou@email.com', '2023-01-10', '2024-01-10', 0),
('AB-002', 'MENSAH', 'Koffi', '45 Blvd de la Paix, Lomé', '91223344', 'koffi.mensah@email.com', '2023-02-15', '2024-02-15', 0),
('AB-003', 'AGBEKO', 'Yawa', '78 Av. des Cocotiers, Lomé', '92334455', 'yawa.agbeko@email.com', '2023-03-20', '2024-03-20', 0),
('AB-004', 'DOSSOU', 'Kossi', '22 Rue Anécho, Lomé', '93445566', 'kossi.dossou@email.com', '2023-04-05', '2024-04-05', 0),
('AB-005', 'TSEVI', 'Afua', '55 Cité Akodésséwa, Lomé', '94556677', 'afua.tsevi@email.com', '2023-05-12', '2024-05-12', 0);

-- Compte administrateur (mot de passe: admin123 en SHA-256)
INSERT INTO UTILISATEUR (login, mot_de_passe, role, nom_complet) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 'Administrateur Système'),
('gestionnaire', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 'GESTIONNAIRE', 'Gestionnaire Club');

-- ============================================================
-- INDEX POUR OPTIMISATION
-- ============================================================
CREATE INDEX idx_cassette_etat     ON CASSETTE(etat);
CREATE INDEX idx_cassette_titre    ON CASSETTE(id_titre);
CREATE INDEX idx_location_abonne   ON LOCATION(id_abonne);
CREATE INDEX idx_location_statut   ON LOCATION(statut);
CREATE INDEX idx_abonne_numero     ON ABONNE(numero_abonne);
CREATE INDEX idx_titre_categorie   ON TITRE(id_categorie);

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================
SELECT 'Base de données CLUB_VIDEO créée avec succès !' AS MESSAGE;
