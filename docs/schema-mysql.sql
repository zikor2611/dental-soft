-- DentalSoft V1 — schéma MySQL 8 (aligné chapitre 2)
-- Jeu de contraintes : PK, FK, UNIQUE, CHECK. Les chevauchements de RDV
-- sont contrôlés dans RendezVousService, pas uniquement en SQL.

CREATE DATABASE IF NOT EXISTS dentalsoft
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE dentalsoft;

CREATE TABLE utilisateur (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom                 VARCHAR(80)  NOT NULL,
    prenom              VARCHAR(80)  NOT NULL,
    email               VARCHAR(180) NOT NULL,
    mot_de_passe_hash   VARCHAR(100) NOT NULL,
    telephone           VARCHAR(30),
    role                VARCHAR(20)  NOT NULL,
    specialite          VARCHAR(80),
    actif               BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_utilisateur_email UNIQUE (email),
    CONSTRAINT ck_utilisateur_role CHECK (role IN ('ADMIN', 'DENTISTE', 'SECRETAIRE'))
);

CREATE TABLE patient (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom                 VARCHAR(80)  NOT NULL,
    prenom              VARCHAR(80)  NOT NULL,
    date_naissance      DATE,
    sexe                VARCHAR(20)  NOT NULL DEFAULT 'NON_RENSEIGNE',
    cin                 VARCHAR(20),
    telephone           VARCHAR(30),
    email               VARCHAR(180),
    adresse             VARCHAR(255),
    groupe_sanguin      VARCHAR(5),
    allergies           TEXT,
    antecedents         TEXT,
    actif               BOOLEAN      NOT NULL DEFAULT TRUE,
    date_creation       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification   TIMESTAMP    NULL ON UPDATE CURRENT_TIMESTAMP,
    -- BF-14 : deux patients ACTIFS ne peuvent pas partager la même CIN.
    -- BF-15 : archiver un patient doit libérer sa CIN pour un nouveau dossier.
    -- D'où une colonne générée : vaudra cin tant que le patient est actif, NULL une fois
    -- archivé. L'index unique ignore les NULL, donc plusieurs archivés peuvent partager
    -- la même CIN, mais deux actifs ne le peuvent pas.
    cin_active          VARCHAR(20)  GENERATED ALWAYS AS
                            (CASE WHEN actif = TRUE AND cin IS NOT NULL THEN cin ELSE NULL END) STORED,
    CONSTRAINT ck_patient_sexe CHECK (sexe IN ('F', 'M', 'AUTRE', 'NON_RENSEIGNE'))
);

-- Unicité de la CIN parmi les patients actifs uniquement (BF-14).
CREATE UNIQUE INDEX uk_patient_cin_active ON patient (cin_active);
-- Recherche par CIN (BF-12 / BNF-P2) : l'index unique ne couvre plus cin archivée.
CREATE INDEX ix_patient_cin ON patient (cin);
CREATE INDEX ix_patient_nom_prenom ON patient (nom, prenom);
CREATE INDEX ix_patient_telephone ON patient (telephone);

CREATE TABLE rendez_vous (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id          BIGINT       NOT NULL,
    praticien_id        BIGINT       NOT NULL,
    cree_par_id         BIGINT       NOT NULL,
    debut               DATETIME     NOT NULL,
    fin                 DATETIME     NOT NULL,
    motif               VARCHAR(255),
    statut              VARCHAR(20)  NOT NULL,
    motif_annulation    VARCHAR(255),
    CONSTRAINT fk_rdv_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_rdv_praticien FOREIGN KEY (praticien_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_rdv_cree_par FOREIGN KEY (cree_par_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_rdv_periode CHECK (fin > debut),
    CONSTRAINT ck_rdv_statut CHECK (statut IN ('PLANIFIE', 'CONFIRME', 'HONORE', 'ABSENT', 'ANNULE'))
);

CREATE INDEX ix_rdv_praticien_debut ON rendez_vous (praticien_id, debut);
CREATE INDEX ix_rdv_patient_debut ON rendez_vous (patient_id, debut);

CREATE TABLE consultation (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    rendez_vous_id      BIGINT       NOT NULL,
    patient_id          BIGINT       NOT NULL,
    praticien_id        BIGINT       NOT NULL,
    date                DATETIME     NOT NULL,
    motif               TEXT,
    diagnostic          TEXT,
    observations        TEXT,
    prescription        TEXT,
    CONSTRAINT uk_consultation_rdv UNIQUE (rendez_vous_id),
    CONSTRAINT fk_cons_rdv FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous (id),
    CONSTRAINT fk_cons_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_cons_praticien FOREIGN KEY (praticien_id) REFERENCES utilisateur (id)
);

CREATE TABLE acte (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    code                VARCHAR(20)  NOT NULL,
    libelle             VARCHAR(160) NOT NULL,
    categorie           VARCHAR(80),
    prix_unitaire       DECIMAL(10,2) NOT NULL,
    duree_estimee_min   INT          NOT NULL DEFAULT 30,
    actif               BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_acte_code UNIQUE (code),
    CONSTRAINT ck_acte_prix CHECK (prix_unitaire >= 0)
);

CREATE TABLE ligne_acte (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    consultation_id     BIGINT       NOT NULL,
    acte_id             BIGINT       NOT NULL,
    dent_fdi            VARCHAR(2),
    quantite            INT          NOT NULL DEFAULT 1,
    prix_unitaire       DECIMAL(10,2) NOT NULL,
    remarque            VARCHAR(255),
    CONSTRAINT fk_la_cons FOREIGN KEY (consultation_id) REFERENCES consultation (id) ON DELETE CASCADE,
    CONSTRAINT fk_la_acte FOREIGN KEY (acte_id) REFERENCES acte (id),
    CONSTRAINT ck_la_qte CHECK (quantite >= 1)
);

CREATE TABLE facture (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero              VARCHAR(20)  NOT NULL,
    patient_id          BIGINT       NOT NULL,
    consultation_id     BIGINT       NOT NULL,
    emise_par_id        BIGINT       NOT NULL,
    date_emission       DATE         NOT NULL,
    montant_total       DECIMAL(10,2) NOT NULL,
    statut              VARCHAR(24)  NOT NULL,
    -- BF-42 : au plus une facture NON ANNULÉE par consultation.
    -- BF-45 : une facture annulée est conservée (historique) et libère la consultation,
    -- ce que l'ancien UNIQUE (consultation_id) rendait impossible : la consultation ne
    -- pouvait plus jamais être facturée.
    consultation_active_id BIGINT    GENERATED ALWAYS AS
                            (CASE WHEN statut <> 'ANNULEE' THEN consultation_id ELSE NULL END) STORED,
    CONSTRAINT uk_facture_numero UNIQUE (numero),
    CONSTRAINT fk_fa_patient FOREIGN KEY (patient_id) REFERENCES patient (id),
    CONSTRAINT fk_fa_cons FOREIGN KEY (consultation_id) REFERENCES consultation (id),
    CONSTRAINT fk_fa_emise FOREIGN KEY (emise_par_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_fa_montant CHECK (montant_total >= 0),
    CONSTRAINT ck_fa_statut CHECK (statut IN ('EMISE', 'PARTIELLEMENT_PAYEE', 'PAYEE', 'ANNULEE'))
);

-- Implémente BF-42 en base : deux factures actives sur la même consultation sont refusées,
-- plusieurs factures ANNULEE restent possibles (BF-45).
CREATE UNIQUE INDEX uk_facture_consultation_active ON facture (consultation_active_id);

CREATE INDEX ix_facture_statut ON facture (statut);
CREATE INDEX ix_facture_patient ON facture (patient_id);

CREATE TABLE ligne_facture (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    facture_id          BIGINT       NOT NULL,
    designation         VARCHAR(160) NOT NULL,
    dent_fdi            VARCHAR(2),
    quantite            INT          NOT NULL,
    prix_unitaire       DECIMAL(10,2) NOT NULL,
    montant_ligne       DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_lf_facture FOREIGN KEY (facture_id) REFERENCES facture (id) ON DELETE CASCADE,
    CONSTRAINT ck_lf_qte CHECK (quantite >= 1)
);

CREATE TABLE paiement (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    facture_id          BIGINT       NOT NULL,
    date                DATETIME     NOT NULL,
    montant             DECIMAL(10,2) NOT NULL,
    mode                VARCHAR(20)  NOT NULL,
    reference           VARCHAR(80),
    CONSTRAINT fk_pa_facture FOREIGN KEY (facture_id) REFERENCES facture (id),
    CONSTRAINT ck_pa_montant CHECK (montant > 0),
    CONSTRAINT ck_pa_mode CHECK (mode IN ('ESPECES', 'CARTE', 'CHEQUE', 'VIREMENT'))
);

CREATE TABLE journal_audit (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    utilisateur_id      BIGINT,
    date                TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    action              VARCHAR(80)  NOT NULL,
    entite              VARCHAR(80),
    entite_id           BIGINT,
    details             TEXT,
    CONSTRAINT fk_audit_user FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id) ON DELETE SET NULL
);
