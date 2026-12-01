-- Extension additive de la base de démonstration Auth/Patient. Exécuter une seule fois.
CREATE TABLE cabinet (id INT PRIMARY KEY CHECK(id=1), nom VARCHAR(120) NOT NULL, adresse VARCHAR(255) NOT NULL);
INSERT INTO cabinet VALUES(1,'YOU SMILE','Casablanca');
ALTER TABLE utilisateurs ADD actif BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE patients ADD archive BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE patient_antecedents ADD risque VARCHAR(40), ADD commentaire VARCHAR(500);
CREATE TABLE rdv (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, patient BIGINT NOT NULL, medecin BIGINT NOT NULL,
 debut DATETIME NOT NULL, fin DATETIME NOT NULL, statut VARCHAR(20) NOT NULL DEFAULT 'PLANIFIE', arrivee DATETIME(6),
 FOREIGN KEY(patient) REFERENCES patients(id_patient), FOREIGN KEY(medecin) REFERENCES utilisateurs(id_utilisateur),
 CHECK(fin>debut), INDEX(medecin,debut,fin), INDEX(statut,arrivee));
CREATE TABLE indisponibilite (id BIGINT PRIMARY KEY AUTO_INCREMENT, medecin BIGINT NOT NULL,
 debut DATETIME NOT NULL, fin DATETIME NOT NULL, FOREIGN KEY(medecin) REFERENCES utilisateurs(id_utilisateur), CHECK(fin>debut));
CREATE TABLE consultation (id BIGINT PRIMARY KEY AUTO_INCREMENT, dossier BIGINT NOT NULL, medecin BIGINT NOT NULL,
 rdv BIGINT UNIQUE, observations TEXT NOT NULL, cloturee BOOLEAN NOT NULL DEFAULT FALSE, date_visite DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(dossier) REFERENCES dossiers_medicaux(id_dossier), FOREIGN KEY(medecin) REFERENCES utilisateurs(id_utilisateur), FOREIGN KEY(rdv) REFERENCES rdv(id));
CREATE TABLE acte (id BIGINT PRIMARY KEY AUTO_INCREMENT, libelle VARCHAR(150) UNIQUE NOT NULL, tarif DECIMAL(12,2) NOT NULL CHECK(tarif>0), global_ BOOLEAN NOT NULL);
INSERT INTO acte(libelle,tarif,global_) VALUES('Consultation',400,TRUE),('Soin localisé',450,FALSE);
CREATE TABLE intervention (id BIGINT PRIMARY KEY AUTO_INCREMENT, consultation BIGINT NOT NULL, acte BIGINT NOT NULL,
 quantite INT NOT NULL CHECK(quantite>0), prix DECIMAL(12,2) NOT NULL CHECK(prix>0), zone VARCHAR(60),
 FOREIGN KEY(consultation) REFERENCES consultation(id), FOREIGN KEY(acte) REFERENCES acte(id));
CREATE TABLE medicament (id BIGINT PRIMARY KEY AUTO_INCREMENT, libelle VARCHAR(150) UNIQUE NOT NULL, actif BOOLEAN NOT NULL DEFAULT TRUE);
CREATE TABLE ordonnance (id BIGINT PRIMARY KEY AUTO_INCREMENT, cree_le DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, consultation BIGINT NOT NULL, valide BOOLEAN NOT NULL DEFAULT FALSE,
 FOREIGN KEY(consultation) REFERENCES consultation(id));
CREATE TABLE prescription (id BIGINT PRIMARY KEY AUTO_INCREMENT, ordonnance BIGINT NOT NULL, medicament BIGINT NOT NULL,
 instructions VARCHAR(500) NOT NULL, frequence VARCHAR(100), duree VARCHAR(100), FOREIGN KEY(ordonnance) REFERENCES ordonnance(id), FOREIGN KEY(medicament) REFERENCES medicament(id));
CREATE TABLE certificat (id BIGINT PRIMARY KEY AUTO_INCREMENT, cree_le DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, consultation BIGINT NOT NULL, debut DATE NOT NULL, fin DATE NOT NULL, motif VARCHAR(500) NOT NULL,
 valide BOOLEAN NOT NULL DEFAULT FALSE, CHECK(fin>=debut), FOREIGN KEY(consultation) REFERENCES consultation(id));
CREATE TABLE facture (id BIGINT PRIMARY KEY AUTO_INCREMENT, cree_le DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, consultation BIGINT UNIQUE NOT NULL, total DECIMAL(12,2) NOT NULL CHECK(total>0),
 statut VARCHAR(16) NOT NULL DEFAULT 'BROUILLON', FOREIGN KEY(consultation) REFERENCES consultation(id));
CREATE TABLE paiement (id BIGINT PRIMARY KEY AUTO_INCREMENT, facture BIGINT NOT NULL, auteur BIGINT NOT NULL, montant DECIMAL(12,2) NOT NULL CHECK(montant>0),
 reference VARCHAR(100) NOT NULL UNIQUE, date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(facture) REFERENCES facture(id), FOREIGN KEY(auteur) REFERENCES utilisateurs(id_utilisateur));
CREATE TABLE charge_cabinet (id BIGINT PRIMARY KEY AUTO_INCREMENT, auteur BIGINT NOT NULL, jour DATE NOT NULL, motif VARCHAR(150) NOT NULL,
 montant DECIMAL(12,2) NOT NULL CHECK(montant>0), FOREIGN KEY(auteur) REFERENCES utilisateurs(id_utilisateur));
