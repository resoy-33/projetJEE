
DROP DATABASE IF EXISTS gestion_ventes;
CREATE DATABASE gestion_ventes CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_ventes;

-- ---------- Utilisateurs et rôles ----------
CREATE TABLE role (
  id_role INT AUTO_INCREMENT PRIMARY KEY,
  libelle VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE utilisateur (
  id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(50) NOT NULL,
  prenom VARCHAR(50) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  mot_de_passe CHAR(64) NOT NULL,          -- empreinte SHA-256 en hexadécimal
  actif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- Un utilisateur peut avoir plusieurs rôles
CREATE TABLE utilisateur_role (
  id_utilisateur INT NOT NULL,
  id_role INT NOT NULL,
  PRIMARY KEY (id_utilisateur, id_role),
  FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur),
  FOREIGN KEY (id_role) REFERENCES role(id_role)
) ENGINE=InnoDB;

-- ---------- Référentiels ----------
CREATE TABLE client (
  id_client INT AUTO_INCREMENT PRIMARY KEY,
  raison_sociale VARCHAR(100) NOT NULL,
  adresse VARCHAR(200),
  telephone VARCHAR(20),
  email VARCHAR(100),
  identifiant_fiscal VARCHAR(30),
  actif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE produit (
  id_produit INT AUTO_INCREMENT PRIMARY KEY,
  reference VARCHAR(30) NOT NULL UNIQUE,
  designation VARCHAR(100) NOT NULL,
  prix_ht DECIMAL(12,3) NOT NULL CHECK (prix_ht >= 0),
  taux_tva DECIMAL(5,2) NOT NULL CHECK (taux_tva BETWEEN 0 AND 100),
  quantite_stock INT NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
  actif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- ---------- Commandes ----------
CREATE TABLE commande (
  id_commande INT AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(20) UNIQUE,
  date_commande DATE NOT NULL,
  statut VARCHAR(25) NOT NULL DEFAULT 'BROUILLON'
    CHECK (statut IN ('BROUILLON','VALIDEE','PARTIELLEMENT_LIVREE','LIVREE','ANNULEE')),
  id_client INT NOT NULL,
  id_utilisateur INT NOT NULL,
  FOREIGN KEY (id_client) REFERENCES client(id_client),
  FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur)
) ENGINE=InnoDB;

-- Le prix et la TVA sont copiés du produit : ils ne changent plus si le produit change
CREATE TABLE ligne_commande (
  id_ligne INT AUTO_INCREMENT PRIMARY KEY,
  id_commande INT NOT NULL,
  id_produit INT NOT NULL,
  quantite INT NOT NULL CHECK (quantite > 0),
  prix_unitaire_ht DECIMAL(12,3) NOT NULL CHECK (prix_unitaire_ht >= 0),
  taux_tva DECIMAL(5,2) NOT NULL,
  FOREIGN KEY (id_commande) REFERENCES commande(id_commande),
  FOREIGN KEY (id_produit) REFERENCES produit(id_produit)
) ENGINE=InnoDB;

-- ---------- Livraisons ----------
CREATE TABLE bon_livraison (
  id_bl INT AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(20) UNIQUE,
  date_bl DATE NOT NULL,
  statut VARCHAR(15) NOT NULL DEFAULT 'EMIS'
    CHECK (statut IN ('EMIS','FACTURE','ANNULE')),
  id_commande INT NOT NULL,
  FOREIGN KEY (id_commande) REFERENCES commande(id_commande)
) ENGINE=InnoDB;

-- Une ligne de commande peut être livrée en plusieurs fois (livraison partielle)
CREATE TABLE ligne_bl (
  id_ligne_bl INT AUTO_INCREMENT PRIMARY KEY,
  id_bl INT NOT NULL,
  id_ligne_commande INT NOT NULL,
  quantite_livree INT NOT NULL CHECK (quantite_livree > 0),
  FOREIGN KEY (id_bl) REFERENCES bon_livraison(id_bl),
  FOREIGN KEY (id_ligne_commande) REFERENCES ligne_commande(id_ligne)
) ENGINE=InnoDB;

-- ---------- Facturation ----------
CREATE TABLE facture (
  id_facture INT AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(20) UNIQUE,
  date_facture DATE NOT NULL,
  id_client INT NOT NULL,
  montant_ht DECIMAL(12,3) NOT NULL DEFAULT 0,
  montant_tva DECIMAL(12,3) NOT NULL DEFAULT 0,
  montant_ttc DECIMAL(12,3) NOT NULL DEFAULT 0,
  statut VARCHAR(25) NOT NULL DEFAULT 'NON_REGLEE'
    CHECK (statut IN ('NON_REGLEE','PARTIELLEMENT_REGLEE','REGLEE','ANNULEE')),
  FOREIGN KEY (id_client) REFERENCES client(id_client)
) ENGINE=InnoDB;

-- Une ligne de facture correspond à une ligne de BL : on ne facture que du livré
CREATE TABLE ligne_facture (
  id_ligne_facture INT AUTO_INCREMENT PRIMARY KEY,
  id_facture INT NOT NULL,
  id_ligne_bl INT NOT NULL,
  quantite_facturee INT NOT NULL CHECK (quantite_facturee > 0),
  prix_unitaire_ht DECIMAL(12,3) NOT NULL,
  taux_tva DECIMAL(5,2) NOT NULL,
  FOREIGN KEY (id_facture) REFERENCES facture(id_facture),
  FOREIGN KEY (id_ligne_bl) REFERENCES ligne_bl(id_ligne_bl)
) ENGINE=InnoDB;

-- ---------- Règlements ----------
CREATE TABLE reglement (
  id_reglement INT AUTO_INCREMENT PRIMARY KEY,
  date_reglement DATE NOT NULL,
  montant DECIMAL(12,3) NOT NULL CHECK (montant > 0),
  mode_reglement VARCHAR(15) NOT NULL
    CHECK (mode_reglement IN ('ESPECES','VIREMENT','CHEQUE','AUTRE')),
  reference VARCHAR(50),
  id_facture INT NOT NULL,
  FOREIGN KEY (id_facture) REFERENCES facture(id_facture)
) ENGINE=InnoDB;

INSERT INTO role (libelle) VALUES ('ADMIN'), ('COMMERCIAL'), ('MAGASINIER'), ('COMPTABLE');
