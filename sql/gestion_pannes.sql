-- =============================================================
--  Base de donnees : GestionPannes  (SQL Server Express)
--  A executer dans SSMS connecte a localhost\SQLEXPRESS
-- =============================================================

IF DB_ID('GestionPannes') IS NULL
    CREATE DATABASE GestionPannes;
GO

USE GestionPannes;
GO

-- ---------- Tables ----------
IF OBJECT_ID('dbo.Panne', 'U') IS NOT NULL DROP TABLE dbo.Panne;
IF OBJECT_ID('dbo.Equipement', 'U') IS NOT NULL DROP TABLE dbo.Equipement;
IF OBJECT_ID('dbo.Technicien', 'U') IS NOT NULL DROP TABLE dbo.Technicien;
IF OBJECT_ID('dbo.Utilisateur', 'U') IS NOT NULL DROP TABLE dbo.Utilisateur;
GO

CREATE TABLE Utilisateur (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    nom          NVARCHAR(50)  NOT NULL,
    prenom       NVARCHAR(50)  NOT NULL,
    email        NVARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe NVARCHAR(255) NOT NULL,
    role         NVARCHAR(20)  NOT NULL DEFAULT 'UTILISATEUR'
                 CHECK (role IN ('ADMIN', 'UTILISATEUR'))
);

CREATE TABLE Technicien (
    id         INT IDENTITY(1,1) PRIMARY KEY,
    nom        NVARCHAR(50)  NOT NULL,
    prenom     NVARCHAR(50)  NOT NULL,
    telephone  NVARCHAR(20)  NULL,
    email      NVARCHAR(100) NULL,
    specialite NVARCHAR(100) NULL,
    disponible BIT NOT NULL DEFAULT 1
);

CREATE TABLE Equipement (
    id               INT IDENTITY(1,1) PRIMARY KEY,
    reference        NVARCHAR(50)  NOT NULL UNIQUE,
    nom              NVARCHAR(100) NOT NULL,
    type             NVARCHAR(50)  NULL,
    localisation     NVARCHAR(100) NULL,
    date_acquisition DATE NULL,
    etat             NVARCHAR(20)  NOT NULL DEFAULT 'EN_SERVICE'
                     CHECK (etat IN ('EN_SERVICE', 'EN_PANNE', 'EN_REPARATION', 'HORS_SERVICE'))
);

CREATE TABLE Panne (
    id               INT IDENTITY(1,1) PRIMARY KEY,
    description      NVARCHAR(500) NOT NULL,
    date_declaration DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    date_resolution  DATE NULL,
    priorite         NVARCHAR(10) NOT NULL DEFAULT 'MOYENNE'
                     CHECK (priorite IN ('BASSE', 'MOYENNE', 'HAUTE', 'CRITIQUE')),
    statut           NVARCHAR(20) NOT NULL DEFAULT 'DECLAREE'
                     CHECK (statut IN ('DECLAREE', 'EN_COURS', 'RESOLUE', 'ANNULEE')),
    id_equipement    INT NOT NULL REFERENCES Equipement(id),
    id_technicien    INT NULL REFERENCES Technicien(id),
    id_utilisateur   INT NULL REFERENCES Utilisateur(id)
);
GO

-- ---------- Donnees de test ----------
INSERT INTO Utilisateur (nom, prenom, email, mot_de_passe, role) VALUES
 ('Admin', 'Principal', 'admin@gpanne.local', 'admin123', 'ADMIN'),
 ('Alaoui', 'Sara', 'sara@gpanne.local', 'user123', 'UTILISATEUR');

INSERT INTO Technicien (nom, prenom, telephone, email, specialite) VALUES
 ('Bennani', 'Youssef', '0600000001', 'youssef@gpanne.local', 'Informatique'),
 ('Idrissi', 'Karim', '0600000002', 'karim@gpanne.local', 'Electricite');

INSERT INTO Equipement (reference, nom, type, localisation, date_acquisition) VALUES
 ('PC-001', 'PC Bureau Dell', 'Ordinateur', 'Salle 101', '2024-09-01'),
 ('IMP-001', 'Imprimante HP', 'Imprimante', 'Secretariat', '2023-02-15');

INSERT INTO Panne (description, priorite, statut, id_equipement, id_technicien, id_utilisateur) VALUES
 ('L''ordinateur ne demarre plus', 'HAUTE', 'EN_COURS', 1, 1, 2);
GO

-- ---------- Login SQL utilise par l'application Java ----------
-- Mettre le meme mot de passe que dans src/main/resources/db.properties
-- (le serveur doit etre en mode d'authentification "SQL Server et Windows")
USE master;
GO
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'gpanne_user')
    CREATE LOGIN gpanne_user WITH PASSWORD = 'CHANGER_MOT_DE_PASSE', CHECK_POLICY = OFF, DEFAULT_DATABASE = GestionPannes;
GO
USE GestionPannes;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'gpanne_user')
    CREATE USER gpanne_user FOR LOGIN gpanne_user;
ALTER ROLE db_datareader ADD MEMBER gpanne_user;
ALTER ROLE db_datawriter ADD MEMBER gpanne_user;
GO
