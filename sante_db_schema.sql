-- ============================================================
--  SanteDigital — SQL Server Schema
--  Database : sante_db
-- ============================================================

-- ── 1. CREATE DATABASE ────────────────────────────────────────────────────────
IF NOT EXISTS (
    SELECT name FROM sys.databases WHERE name = N'sante_db'
)
BEGIN
    CREATE DATABASE sante_db
        COLLATE French_CI_AS;   -- accent-insensitive, case-insensitive, French locale
END;
GO

USE sante_db;
GO

-- ── 2. TABLES ─────────────────────────────────────────────────────────────────
-- Drop order respects FK dependencies (children first)

IF OBJECT_ID('dbo.dispensation',     'U') IS NOT NULL DROP TABLE dbo.dispensation;
IF OBJECT_ID('dbo.resultat_analyse', 'U') IS NOT NULL DROP TABLE dbo.resultat_analyse;
IF OBJECT_ID('dbo.demande_analyse',  'U') IS NOT NULL DROP TABLE dbo.demande_analyse;
IF OBJECT_ID('dbo.ordonnance',       'U') IS NOT NULL DROP TABLE dbo.ordonnance;
IF OBJECT_ID('dbo.consultation',     'U') IS NOT NULL DROP TABLE dbo.consultation;
IF OBJECT_ID('dbo.utilisateur',      'U') IS NOT NULL DROP TABLE dbo.utilisateur;
IF OBJECT_ID('dbo.pharmacie',        'U') IS NOT NULL DROP TABLE dbo.pharmacie;
IF OBJECT_ID('dbo.patient',          'U') IS NOT NULL DROP TABLE dbo.patient;
IF OBJECT_ID('dbo.medecin',          'U') IS NOT NULL DROP TABLE dbo.medecin;
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- medecin
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.medecin (
    medecin_id       INT          IDENTITY(1,1)  NOT NULL,
    utilisateur_id   INT                             NULL,   -- FK → utilisateur (nullable, unique)
    nom              VARCHAR(50)                   NOT NULL,
    prenom           VARCHAR(50)                   NOT NULL,
    specialite       VARCHAR(100)                  NOT NULL,
    num_ordre        VARCHAR(50)                   NOT NULL,
    telephone        VARCHAR(20)                       NULL,
    email            VARCHAR(100)                  NOT NULL,
    cabinet_adresse  VARCHAR(255)                      NULL,
    created_at       DATETIME                   NOT NULL,
    updated_at       DATETIME                   NOT NULL,

    CONSTRAINT PK_medecin           PRIMARY KEY (medecin_id),
    CONSTRAINT UQ_medecin_email     UNIQUE      (email),
    CONSTRAINT UQ_medecin_num_ordre UNIQUE      (num_ordre),
    CONSTRAINT UQ_medecin_util_id   UNIQUE      (utilisateur_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- patient
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.patient (
    patient_id      INT        IDENTITY(1,1)  NOT NULL,
    nin             VARCHAR(20)                 NOT NULL,   -- Numéro d'Identification National
    nom             VARCHAR(50)                 NOT NULL,
    prenom          VARCHAR(50)                 NOT NULL,
    date_naissance  DATE                         NOT NULL,
    groupe_sanguin  VARCHAR(5)                      NULL,
    telephone       VARCHAR(50)                     NULL,
    email           VARCHAR(100)                    NULL,
    adresse         VARCHAR(255)                    NULL,
    carte_qr_token  VARCHAR(255)                    NULL,   -- UUID generated on insert
    created_at      DATETIME                 NOT NULL,
    updated_at      DATETIME                 NOT NULL,

    CONSTRAINT PK_patient       PRIMARY KEY (patient_id),
    CONSTRAINT UQ_patient_nin   UNIQUE      (nin),
    CONSTRAINT UQ_patient_email UNIQUE      (email)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- pharmacie
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.pharmacie (
    pharmacie_id      INT        IDENTITY(1,1)  NOT NULL,
    utilisateur_id    INT                           NULL,   -- FK → utilisateur (nullable, unique)
    nom               VARCHAR(100)                NOT NULL,
    adresse           VARCHAR(255)                NOT NULL,
    telephone         VARCHAR(20)                     NULL,
    email             VARCHAR(100)                NOT NULL,
    num_autorisation  VARCHAR(50)                 NOT NULL,
    created_at        DATETIME                 NOT NULL,
    updated_at        DATETIME                 NOT NULL,

    CONSTRAINT PK_pharmacie                PRIMARY KEY (pharmacie_id),
    CONSTRAINT UQ_pharmacie_email          UNIQUE      (email),
    CONSTRAINT UQ_pharmacie_num_auto       UNIQUE      (num_autorisation),
    CONSTRAINT UQ_pharmacie_utilisateur_id UNIQUE      (utilisateur_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- utilisateur  (Spring Security UserDetails)
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.utilisateur (
    utilisateur_id  INT        IDENTITY(1,1)  NOT NULL,
    nom             VARCHAR(50)                 NOT NULL,
    prenom          VARCHAR(50)                 NOT NULL,
    email           VARCHAR(100)                NOT NULL,
    password_hash   VARCHAR(255)                NOT NULL,   -- BCrypt hash
    role            VARCHAR(20)                 NOT NULL,   -- ADMIN | MEDECIN | PATIENT | PHARMACIEN
    medecin_id      INT                           NULL,   -- FK → medecin
    patient_id      INT                           NULL,   -- FK → patient
    pharmacie_id    INT                           NULL,   -- FK → pharmacie
    enabled         BIT                          NOT NULL  DEFAULT 1,
    created_at      DATETIME                 NOT NULL,
    updated_at      DATETIME                 NOT NULL,

    CONSTRAINT PK_utilisateur       PRIMARY KEY (utilisateur_id),
    CONSTRAINT UQ_utilisateur_email UNIQUE      (email),
    CONSTRAINT CK_utilisateur_role  CHECK (role IN ('ADMIN', 'MEDECIN', 'PATIENT', 'PHARMACIEN')),
    CONSTRAINT FK_util_medecin      FOREIGN KEY (medecin_id)   REFERENCES dbo.medecin  (medecin_id),
    CONSTRAINT FK_util_patient      FOREIGN KEY (patient_id)   REFERENCES dbo.patient  (patient_id),
    CONSTRAINT FK_util_pharmacie    FOREIGN KEY (pharmacie_id) REFERENCES dbo.pharmacie(pharmacie_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- consultation
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.consultation (
    consultation_id  INT        IDENTITY(1,1)  NOT NULL,
    patient_id       INT                       NOT NULL,   -- FK → patient
    medecin_id       INT                       NOT NULL,   -- FK → medecin
    date_heure       DATETIME                 NOT NULL,
    motif            VARCHAR(255)                NOT NULL,
    diagnostic_cim10 VARCHAR(100)                    NULL,
    compte_rendu     VARCHAR(MAX)                    NULL,
    created_at       DATETIME                 NOT NULL,
    updated_at       DATETIME                 NOT NULL,

    CONSTRAINT PK_consultation    PRIMARY KEY (consultation_id),
    CONSTRAINT FK_consult_patient FOREIGN KEY (patient_id) REFERENCES dbo.patient (patient_id),
    CONSTRAINT FK_consult_medecin FOREIGN KEY (medecin_id) REFERENCES dbo.medecin (medecin_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- ordonnance
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.ordonnance (
    ordonnance_id    INT       IDENTITY(1,1)  NOT NULL,
    consultation_id  INT                      NOT NULL,   -- FK → consultation
    patient_id       INT                      NOT NULL,   -- FK → patient
    date_emission    DATETIME                NOT NULL,   -- set on insert, not updatable
    date_expiration  DATE                        NOT NULL,
    statut           VARCHAR(20)                NOT NULL  DEFAULT 'ACTIVE',
    created_at       DATETIME                NOT NULL,
    updated_at       DATETIME                NOT NULL,

    CONSTRAINT PK_ordonnance         PRIMARY KEY (ordonnance_id),
    CONSTRAINT CK_ordonnance_statut  CHECK (statut IN ('ACTIVE', 'USED', 'EXPIRED', 'EN_ATTENTE')),
    CONSTRAINT FK_ord_consultation   FOREIGN KEY (consultation_id) REFERENCES dbo.consultation(consultation_id),
    CONSTRAINT FK_ord_patient        FOREIGN KEY (patient_id)      REFERENCES dbo.patient     (patient_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- demande_analyse
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.demande_analyse (
    demande_id       INT       IDENTITY(1,1)  NOT NULL,
    consultation_id  INT                      NOT NULL,   -- FK → consultation
    patient_id       INT                      NOT NULL,   -- FK → patient
    type_analyse     VARCHAR(100)               NOT NULL,
    statut           VARCHAR(20)                    NULL  DEFAULT 'EN_ATTENTE',
    created_at       DATETIME                NOT NULL,
    updated_at       DATETIME                NOT NULL,

    CONSTRAINT PK_demande_analyse        PRIMARY KEY (demande_id),
    CONSTRAINT CK_demande_statut         CHECK (statut IN ('EN_ATTENTE', 'EN_COURS', 'TERMINE', 'ANNULE')),
    CONSTRAINT FK_demande_consultation   FOREIGN KEY (consultation_id) REFERENCES dbo.consultation(consultation_id),
    CONSTRAINT FK_demande_patient        FOREIGN KEY (patient_id)      REFERENCES dbo.patient     (patient_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- resultat_analyse
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.resultat_analyse (
    resultat_id       INT        IDENTITY(1,1)  NOT NULL,
    demande_id        INT                       NOT NULL,   -- FK → demande_analyse (1-to-1)
    valeurs_json      VARCHAR(MAX)                NOT NULL,   -- JSON text or plain values
    alerte_critique   BIT                          NOT NULL  DEFAULT 0,
    fichier_url       VARCHAR(255)                    NULL,
    date_publication  DATETIME                 NOT NULL,
    created_at        DATETIME                 NOT NULL,
    updated_at        DATETIME                 NOT NULL,

    CONSTRAINT PK_resultat_analyse    PRIMARY KEY (resultat_id),
    CONSTRAINT UQ_resultat_demande_id UNIQUE      (demande_id),   -- one result per request
    CONSTRAINT FK_resultat_demande    FOREIGN KEY (demande_id) REFERENCES dbo.demande_analyse(demande_id)
);
GO

-- ─────────────────────────────────────────────────────────────────────────────
-- dispensation
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE dbo.dispensation (
    dispensation_id   INT        IDENTITY(1,1)  NOT NULL,
    ordonnance_id     INT                       NOT NULL,   -- FK → ordonnance (1-to-1)
    pharmacie_id      INT                       NOT NULL,   -- FK → pharmacie
    date_dispensation DATETIME                 NOT NULL,
    interactions_ok   BIT                          NOT NULL  DEFAULT 1,
    pharmacien_nom    VARCHAR(100)                NOT NULL,
    created_at        DATETIME                 NOT NULL,
    updated_at        DATETIME                 NOT NULL,

    CONSTRAINT PK_dispensation          PRIMARY KEY (dispensation_id),
    CONSTRAINT UQ_dispensation_ord_id   UNIQUE      (ordonnance_id),   -- one dispensation per ordonnance
    CONSTRAINT FK_dispen_ordonnance     FOREIGN KEY (ordonnance_id) REFERENCES dbo.ordonnance(ordonnance_id),
    CONSTRAINT FK_dispen_pharmacie      FOREIGN KEY (pharmacie_id)  REFERENCES dbo.pharmacie (pharmacie_id)
);
GO

-- ── 3. INDEXES (covering common query patterns) ───────────────────────────────

-- consultation lookups by patient / medecin
CREATE INDEX IX_consultation_patient_id ON dbo.consultation (patient_id);
CREATE INDEX IX_consultation_medecin_id ON dbo.consultation (medecin_id);

-- ordonnance lookups by patient / statut
CREATE INDEX IX_ordonnance_patient_id   ON dbo.ordonnance (patient_id);
CREATE INDEX IX_ordonnance_statut       ON dbo.ordonnance (statut);

-- demande lookups by patient / statut
CREATE INDEX IX_demande_patient_id      ON dbo.demande_analyse (patient_id);
CREATE INDEX IX_demande_statut          ON dbo.demande_analyse (statut);

-- dispensation lookups by pharmacie
CREATE INDEX IX_dispensation_pharmacie  ON dbo.dispensation (pharmacie_id);

-- resultat lookup by alerte critique
CREATE INDEX IX_resultat_alerte         ON dbo.resultat_analyse (alerte_critique);
GO

-- ── Done ──────────────────────────────────────────────────────────────────────
-- Tables created: medecin, patient, pharmacie, utilisateur,
--                 consultation, ordonnance, demande_analyse,
--                 resultat_analyse, dispensation
-- ─────────────────────────────────────────────────────────────────────────────
