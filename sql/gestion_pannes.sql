-- =============================================================
--  Base de donnees : GestionPannes  (SQL Server LocalDB ou Express)
--  A executer dans SSMS connecte a (localdb)\MSSQLLocalDB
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

-- Tout le monde se connecte avec email + mot de passe. Le role decide de ce qu'on peut faire :
--   ADMIN : gere les utilisateurs, les equipements et tout le reste
--   TECHNICIEN : prend une panne et change son statut
--   EMPLOYE : declare une panne
CREATE TABLE Utilisateur (
    id           INT IDENTITY(1,1) PRIMARY KEY,
    nom          NVARCHAR(50)  NOT NULL,
    prenom       NVARCHAR(50)  NOT NULL,
    email        NVARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe NVARCHAR(255) NOT NULL,
    role         NVARCHAR(20)  NOT NULL DEFAULT 'EMPLOYE'
                 CHECK (role IN ('ADMIN', 'TECHNICIEN', 'EMPLOYE'))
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
    id_employe       INT NOT NULL REFERENCES Utilisateur(id),  -- qui a declare
    id_technicien    INT NULL REFERENCES Utilisateur(id)       -- qui la traite (null au debut)
);
GO

-- ---------- Donnees de test ----------
INSERT INTO Utilisateur (nom, prenom, email, mot_de_passe, role) VALUES
 ('Admin', 'Principal', 'admin@gpanne.local', 'admin123', 'ADMIN'),
 ('Bennani', 'Youssef', 'tech@gpanne.local', 'tech123', 'TECHNICIEN'),
 ('Alaoui', 'Sara', 'employe@gpanne.local', 'employe123', 'EMPLOYE');

INSERT INTO Equipement (reference, nom, type, localisation, date_acquisition, etat) VALUES
 ('PC-001', 'PC Bureau Dell', 'PC', 'Salle 101', '2024-09-01', 'EN_REPARATION'),
 ('IMP-001', 'Imprimante HP', 'Imprimante', 'Secretariat', '2023-02-15', 'EN_PANNE');

INSERT INTO Panne (description, priorite, statut, id_equipement, id_employe, id_technicien) VALUES
 ('L''ordinateur ne demarre plus', 'HAUTE', 'EN_COURS', 1, 3, 2),
 ('Bourrage papier frequent', 'BASSE', 'DECLAREE', 2, 3, NULL);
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
