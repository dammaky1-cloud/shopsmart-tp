-- À exécuter une fois avec un compte administrateur MySQL sur une instance locale.
-- Utilise une base neuve et ne supprime aucune base existante.
CREATE DATABASE shopsmart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'shopsmart'@'localhost' IDENTIFIED BY 'shopsmart';
GRANT SELECT, INSERT, UPDATE, DELETE ON shopsmart.* TO 'shopsmart'@'localhost';

USE shopsmart;

-- ---------- Tables ----------
CREATE TABLE clients (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nom        VARCHAR(100) NOT NULL,
    prenom     VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    telephone VARCHAR(20),
    PRIMARY KEY (id),
    CONSTRAINT uk_clients_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE produits (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    reference   VARCHAR(30)    NOT NULL,
    nom         VARCHAR(150)   NOT NULL,
    description VARCHAR(500),
    prix        DECIMAL(10,2) NOT NULL,
    stock       INT            NOT NULL,
    categorie   VARCHAR(50),
    PRIMARY KEY (id),
    CONSTRAINT uk_produits_reference UNIQUE (reference)
) ENGINE=InnoDB;

CREATE TABLE commandes (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    date_commande DATETIME(6) NOT NULL,
    statut         VARCHAR(20) NOT NULL,
    client_id      BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_commandes_client FOREIGN KEY (client_id) REFERENCES clients (id)
) ENGINE=InnoDB;

CREATE TABLE lignes_commande (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    commande_id    BIGINT       NOT NULL,
    produit_id     BIGINT       NOT NULL,
    quantite       INT          NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,



    PRIMARY KEY (id),
    CONSTRAINT fk_lignes_commande FOREIGN KEY (commande_id) REFERENCES commandes (id),
    CONSTRAINT fk_lignes_produit FOREIGN KEY (produit_id) REFERENCES produits (id)
) ENGINE=InnoDB;

-- ---------- Données de démonstration ----------
INSERT INTO clients (id, nom, prenom, email, telephone) VALUES
 (1, 'Ben Salah', 'Amine', 'amine.bensalah@mail.com', '20111222'),
 (2, 'Trabelsi', 'Sarra', 'sarra.trabelsi@mail.com', '21333444'),
 (3, 'Gharbi',    'Youssef','youssef.gharbi@mail.com', '22555666'),
 (4, 'Mansouri', 'Ines',    'ines.mansouri@mail.com', '23777888'),
 (5, 'Jebali',    'Karim', 'karim.jebali@mail.com',    NULL),
 (6, 'Hamdi',     'Lina',   'lina.hamdi@mail.com',     '25999000');

INSERT INTO produits (id, reference, nom, description, prix, stock, categorie) VALUES
 (1, 'LIV-001', 'Architecture logicielle',   'Manuel de référence',            45.00, 30, 'Livre'),
 (2, 'LIV-002', 'Java en pratique',          'Guide pour développeurs',        38.50, 25, 'Livre'),
 (3, 'SPO-001', 'Ballon de football',        'Taille 5, usage loisir',         29.90, 40, 'Sport'),
 (4, 'SPO-002', 'Tapis de yoga',             'Antidérapant, 6 mm',             24.00, 15, 'Sport'),
 (5, 'ELE-001', 'Clavier mécanique',         'Disposition AZERTY',            120.00, 12, 'Électronique'),
 (6, 'ELE-002', 'Souris sans fil',           'Batterie 12 mois',               35.00, 50, 'Électronique'),
 (7, 'MAI-001', 'Lampe de bureau',           'LED, intensité réglable',        42.00, 18, 'Maison'),
 (8, 'MAI-002', 'Tasse isotherme',           '350 ml, inox',                   19.90, 60, 'Maison');

INSERT INTO commandes (id, date_commande, statut, client_id) VALUES
 (1, '2026-09-15 10:30:00', 'LIVREE',     1),
 (2, '2026-10-02 14:05:00', 'EN_ATTENTE', 2);

INSERT INTO lignes_commande (id, commande_id, produit_id, quantite, prix_unitaire) VALUES
 (1, 1, 1, 1, 45.00),
 (2, 1, 6, 2, 35.00),
 (3, 2, 3, 1, 29.90);
