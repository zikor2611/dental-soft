START TRANSACTION;
INSERT INTO rdv(patient,medecin,debut,fin,statut,arrivee) VALUES
(1,2,TIMESTAMP(CURRENT_DATE,'09:00'),TIMESTAMP(CURRENT_DATE,'09:30'),'RECU',TIMESTAMP(CURRENT_DATE,'08:55')),
(2,2,TIMESTAMP(CURRENT_DATE,'09:30'),TIMESTAMP(CURRENT_DATE,'10:00'),'ARRIVE',TIMESTAMP(CURRENT_DATE,'09:20')),
(4,2,TIMESTAMP(CURRENT_DATE,'10:00'),TIMESTAMP(CURRENT_DATE,'10:30'),'CONFIRME',NULL),
(5,2,TIMESTAMP(CURRENT_DATE,'10:30'),TIMESTAMP(CURRENT_DATE,'11:00'),'PLANIFIE',NULL);
SET @visit_rdv=LAST_INSERT_ID();
INSERT INTO consultation(dossier,medecin,rdv,observations,cloturee,date_visite)
SELECT id_dossier,2,@visit_rdv,'Consultation fictive pour la présentation.',1,TIMESTAMP(CURRENT_DATE,'09:00')
FROM dossiers_medicaux WHERE id_patient=1;
SET @visit=LAST_INSERT_ID();
INSERT INTO intervention(consultation,acte,quantite,prix,zone) VALUES(@visit,1,1,400,NULL),(@visit,2,1,450,'26');
INSERT INTO facture(consultation,total,statut) VALUES(@visit,850,'VALIDEE');
SET @invoice=LAST_INSERT_ID();
INSERT INTO paiement(facture,auteur,montant,reference,date_paiement) VALUES(@invoice,3,300,'DEMO-300',TIMESTAMP(CURRENT_DATE,'09:30'));
INSERT INTO charge_cabinet(auteur,jour,motif,montant) VALUES(2,CURRENT_DATE,'Fournitures de démonstration',200);
COMMIT;
