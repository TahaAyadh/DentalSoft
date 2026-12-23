CREATE DATABASE IF NOT EXISTS dentalsoft CHARACTER SET utf8mb4;
USE dentalsoft;

CREATE TABLE IF NOT EXISTS cabinet (
    id TINYINT PRIMARY KEY CHECK (id = 1),
    nom VARCHAR(150) NOT NULL,
    adresse VARCHAR(255),
    telephone VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nom VARCHAR(100),
    prenom VARCHAR(100),
    email VARCHAR(255),
    telephone VARCHAR(50),
    adresse VARCHAR(255),
    specialite VARCHAR(100),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS role (
    code VARCHAR(50) PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utilisateur_role (
    utilisateur_id BIGINT NOT NULL,
    role_code VARCHAR(50) NOT NULL,
    PRIMARY KEY (utilisateur_id, role_code),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
    FOREIGN KEY (role_code) REFERENCES role(code)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS patient (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE,
    sexe VARCHAR(20),
    cin VARCHAR(30) UNIQUE,
    passeport VARCHAR(30) UNIQUE,
    telephone VARCHAR(30),
    adresse VARCHAR(255),
    assurance VARCHAR(80),
    archive BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_patient_nom (nom, prenom, id),
    INDEX idx_patient_telephone (telephone)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dossier_medical (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL UNIQUE,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes_cliniques TEXT,
    FOREIGN KEY (patient_id) REFERENCES patient(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rendez_vous (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    medecin_id BIGINT NOT NULL,
    debut DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    motif VARCHAR(255),
    statut VARCHAR(30) NOT NULL,
    heure_arrivee DATETIME,
    CHECK (fin > debut),
    FOREIGN KEY (patient_id) REFERENCES patient(id),
    FOREIGN KEY (medecin_id) REFERENCES utilisateur(id),
    INDEX idx_rdv_medecin_creneau (medecin_id, debut, fin),
    INDEX idx_rdv_patient_creneau (patient_id, debut, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS indisponibilite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medecin_id BIGINT NOT NULL,
    debut DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    motif VARCHAR(255),
    CHECK (fin > debut),
    FOREIGN KEY (medecin_id) REFERENCES utilisateur(id),
    INDEX idx_indisponibilite_medecin_creneau (medecin_id, debut, fin)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS antecedent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(150) NOT NULL UNIQUE,
    actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dossier_antecedent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dossier_id BIGINT NOT NULL,
    antecedent_id BIGINT NOT NULL,
    niveau_risque VARCHAR(30) NOT NULL,
    commentaire TEXT,
    date_association DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_fin DATETIME,
    CHECK (date_fin IS NULL OR date_fin >= date_association),
    FOREIGN KEY (dossier_id) REFERENCES dossier_medical(id),
    FOREIGN KEY (antecedent_id) REFERENCES antecedent(id),
    INDEX idx_antecedents_dossier (dossier_id, date_association, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS consultation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dossier_id BIGINT NOT NULL,
    rendez_vous_id BIGINT UNIQUE,
    medecin_id BIGINT NOT NULL,
    date_consultation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motif VARCHAR(255) NOT NULL,
    observations TEXT,
    statut VARCHAR(30) NOT NULL,
    FOREIGN KEY (dossier_id) REFERENCES dossier_medical(id),
    FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id),
    FOREIGN KEY (medecin_id) REFERENCES utilisateur(id),
    INDEX idx_consultation_dossier_date (dossier_id, date_consultation, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS acte (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    libelle VARCHAR(150) NOT NULL,
    tarif DECIMAL(12,2) NOT NULL CHECK (tarif > 0),
    actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS intervention (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consultation_id BIGINT NOT NULL,
    acte_id BIGINT NOT NULL,
    libelle_acte_snapshot VARCHAR(150) NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    prix_unitaire DECIMAL(12,2) NOT NULL CHECK (prix_unitaire >= 0),
    dent VARCHAR(10),
    zone VARCHAR(80),
    FOREIGN KEY (consultation_id) REFERENCES consultation(id),
    FOREIGN KEY (acte_id) REFERENCES acte(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS medicament (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL UNIQUE,
    actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ordonnance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consultation_id BIGINT NOT NULL,
    date_emission DATETIME,
    statut VARCHAR(20) NOT NULL CHECK (statut IN ('BROUILLON', 'VALIDEE')),
    FOREIGN KEY (consultation_id) REFERENCES consultation(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS prescription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ordonnance_id BIGINT NOT NULL,
    medicament_id BIGINT NOT NULL,
    nom_medicament_snapshot VARCHAR(150) NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    frequence VARCHAR(150) NOT NULL,
    duree_jours INT NOT NULL CHECK (duree_jours > 0),
    FOREIGN KEY (ordonnance_id) REFERENCES ordonnance(id),
    FOREIGN KEY (medicament_id) REFERENCES medicament(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS certificat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consultation_id BIGINT NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    motif VARCHAR(255) NOT NULL,
    CHECK (date_fin >= date_debut),
    FOREIGN KEY (consultation_id) REFERENCES consultation(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facture (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consultation_id BIGINT NOT NULL UNIQUE,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_facture DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(12,2) NOT NULL CHECK (total > 0),
    statut VARCHAR(10) NOT NULL CHECK (statut IN ('BROUILLON', 'VALIDEE', 'ANNULEE')),
    motif_annulation VARCHAR(255),
    FOREIGN KEY (consultation_id) REFERENCES consultation(id),
    INDEX idx_facture_date (date_facture, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS paiement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facture_id BIGINT NOT NULL,
    auteur_id BIGINT NOT NULL,
    reference VARCHAR(36) NOT NULL UNIQUE,
    date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant DECIMAL(12,2) NOT NULL CHECK (montant > 0),
    mode VARCHAR(10) NOT NULL CHECK (mode IN ('ESPECES', 'CARTE', 'CHEQUE', 'VIREMENT', 'AUTRE')),
    FOREIGN KEY (facture_id) REFERENCES facture(id),
    FOREIGN KEY (auteur_id) REFERENCES utilisateur(id),
    INDEX idx_paiement_facture_date (facture_id, date_paiement, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS charge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    auteur_id BIGINT NOT NULL,
    titre VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    montant DECIMAL(12,2) NOT NULL CHECK (montant > 0),
    date_charge DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (auteur_id) REFERENCES utilisateur(id),
    INDEX idx_charge_date (date_charge, id)
) ENGINE=InnoDB;
