
USE gestion_ventes;

-- SHA-256("1234")
SET @mdp = '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4';

INSERT INTO utilisateur (nom, prenom, email, mot_de_passe) VALUES
  ('Admin',      'Sami',   'admin@ventes.tn',      @mdp),   -- id 1
  ('Commercial', 'Amira',  'commercial@ventes.tn', @mdp),   -- id 2
  ('Magasinier', 'Karim',  'magasinier@ventes.tn', @mdp),   -- id 3
  ('Comptable',  'Leila',  'comptable@ventes.tn',  @mdp);   -- id 4

-- rôles : 1 ADMIN, 2 COMMERCIAL, 3 MAGASINIER, 4 COMPTABLE
INSERT INTO utilisateur_role (id_utilisateur, id_role) VALUES (1, 1), (2, 2), (3, 3), (4, 4);

INSERT INTO client (raison_sociale, adresse, telephone, email, identifiant_fiscal) VALUES
  ('Société Test',        'Rue de Marseille, Tunis', '71 000 000', 'contact@societetest.tn', '1234567A'),
  ('Librairie El Manar',  'Avenue Habib Bourguiba, Ariana', '70 111 222', 'manar@librairie.tn', '7654321B');

INSERT INTO produit (reference, designation, prix_ht, taux_tva, quantite_stock) VALUES
  ('P1', 'Imprimante laser',      100.000, 19.00,  50),
  ('P2', 'Ramette papier A4',      20.000,  7.00, 100),
  ('P3', 'Cartouche d''encre',     45.500, 19.00,  30);
