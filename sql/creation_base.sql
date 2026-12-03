-- Base ITSupport : creation + jeu de donnees de test (MySQL 8)
DROP DATABASE IF EXISTS itsupport;
CREATE DATABASE itsupport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE itsupport;

CREATE TABLE utilisateur (
    id      VARCHAR(4)   NOT NULL,
    nom     VARCHAR(100) NOT NULL,
    service VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_utilisateur_id CHECK (id REGEXP '^U[0-9]{3}$')
);

CREATE TABLE technicien (
    id         VARCHAR(4)   NOT NULL,
    nom        VARCHAR(100) NOT NULL,
    specialite ENUM('RESEAU','MATERIEL','SERVEUR','LOGICIEL') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_technicien_id CHECK (id REGEXP '^T[0-9]{3}$')
);

CREATE TABLE incident (
    id             VARCHAR(7)   NOT NULL,
    titre          VARCHAR(100) NOT NULL,
    description    VARCHAR(200) NOT NULL,
    categorie      ENUM('RESEAU','MATERIEL','SERVEUR','LOGICIEL') NOT NULL,
    priorite       ENUM('FAIBLE','MOYENNE','HAUTE','CRITIQUE') NOT NULL,
    statut         ENUM('OUVERT','EN_COURS','RESOLU') NOT NULL DEFAULT 'OUVERT',
    utilisateur_id VARCHAR(4)   NOT NULL,
    technicien_id  VARCHAR(4)   NOT NULL,
    date_creation  DATE         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_incident_id CHECK (id REGEXP '^INC-[0-9]{3}$'),
    CONSTRAINT fk_incident_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_incident_technicien  FOREIGN KEY (technicien_id)  REFERENCES technicien (id)
);

INSERT INTO utilisateur (id, nom, service) VALUES
 ('U001', 'Amira Ben Ali',     'Comptabilite'),
 ('U002', 'Youssef Trabelsi',  'Ressources humaines'),
 ('U003', 'Sarra Mansour',     'Informatique');

INSERT INTO technicien (id, nom, specialite) VALUES
 ('T001', 'Ahmed Gharbi',  'MATERIEL'),
 ('T002', 'Sami Ben Amor', 'RESEAU');

INSERT INTO incident (id, titre, description, categorie, priorite, statut,
                      utilisateur_id, technicien_id, date_creation) VALUES
 ('INC-001', 'Panne de connexion Wi-Fi', 'L''utilisateur ne peut pas acceder a Internet.',
  'RESEAU',   'HAUTE',    'EN_COURS', 'U001', 'T002', '2026-10-21'),
 ('INC-002', 'Imprimante en panne', 'L''imprimante ne produit plus de documents.',
  'MATERIEL', 'MOYENNE',  'OUVERT',   'U002', 'T001', '2026-10-21'),
 ('INC-003', 'Probleme de serveur', 'Un service interne est inaccessible.',
  'SERVEUR',  'CRITIQUE', 'OUVERT',   'U003', 'T002', '2026-10-22'),
 ('INC-004', 'Clavier defectueux', 'Certaines touches du clavier ne fonctionnent plus.',
  'MATERIEL', 'FAIBLE',   'RESOLU',   'U001', 'T001', '2026-10-20');
