package ma.dentalPro.cabinet.repository;

import ma.dentalPro.cabinet.dto.Section;

final class Projections {
  private Projections() {}

  static String forSection(Section section) {
    return switch (section) {
      case PILOTAGE ->
          throw new IllegalArgumentException("Les indicateurs ont une projection par rôle.");
      case PATIENTS ->
          "SELECT id_patient AS ID,nom AS Nom,prenom AS Prénom,date_naissance AS"
              + " Naissance,telephone AS Téléphone,email AS Email,adresse AS Adresse,archive AS"
              + " Archivé FROM patients";
      case MEDECINS ->
          "SELECT u.id_utilisateur AS ID,u.nom AS Nom,u.prenom AS Prénom FROM utilisateurs u JOIN"
              + " utilisateur_roles ur USING(id_utilisateur) JOIN roles r USING(id_role) WHERE"
              + " r.type='MEDECIN' AND u.actif=1";
      case AGENDA ->
          "SELECT r.id AS ID,r.patient AS Patient,p.nom AS Nom,r.medecin AS Médecin,r.debut AS"
              + " Début,r.fin AS Fin,r.statut AS Statut FROM rdv r JOIN patients p ON"
              + " p.id_patient=r.patient";
      case ATTENTE ->
          "SELECT ROW_NUMBER() OVER(ORDER BY arrivee,id) AS Ordre,id AS RDV,patient AS"
              + " Patient,medecin AS Médecin,arrivee AS Arrivée FROM rdv WHERE statut='ARRIVE'";
      case ABSENCES ->
          "SELECT id AS ID,medecin AS Médecin,debut AS Début,fin AS Fin FROM indisponibilite";
      case DOSSIERS ->
          "SELECT d.id_dossier AS ID,d.id_patient AS Patient,p.nom AS Nom,p.prenom AS"
              + " Prénom,d.numero_dossier AS Numéro FROM dossiers_medicaux d JOIN patients p"
              + " USING(id_patient)";
      case RISQUES ->
          "SELECT a.id_antecedent AS ID,a.libelle AS Antécédent,pa.id_patient AS Patient,pa.risque"
              + " AS Risque,pa.commentaire AS Commentaire FROM antecedents a LEFT JOIN"
              + " patient_antecedents pa USING(id_antecedent)";
      case CONSULTATIONS ->
          "SELECT id AS ID,dossier AS Dossier,medecin AS Médecin,rdv AS RDV,date_visite AS"
              + " Date,observations AS Observations,cloturee AS Clôturée FROM consultation";
      case ACTES ->
          "SELECT id AS ID,libelle AS Libellé,tarif AS Tarif,global_ AS Globalité FROM acte";
      case INTERVENTIONS ->
          "SELECT i.id AS ID,i.consultation AS Consultation,a.libelle AS Acte,i.quantite AS"
              + " Quantité,i.prix AS Prix,i.zone AS Zone FROM intervention i JOIN acte a ON"
              + " a.id=i.acte";
      case MEDICAMENTS -> "SELECT id AS ID,libelle AS Libellé,actif AS Actif FROM medicament";
      case ORDONNANCES ->
          "SELECT o.id AS ID,o.consultation AS Consultation,c.medecin AS Médecin,dm.id_patient AS"
              + " Patient,m.libelle AS Médicament,p.instructions AS Instructions,o.valide AS"
              + " Validée,p.id AS Ligne,p.frequence AS Fréquence,p.duree AS Durée,o.cree_le AS"
              + " Émission FROM ordonnance o JOIN consultation c ON c.id=o.consultation JOIN"
              + " dossiers_medicaux dm ON dm.id_dossier=c.dossier LEFT JOIN prescription p ON"
              + " p.ordonnance=o.id LEFT JOIN medicament m ON m.id=p.medicament";
      case CERTIFICATS ->
          "SELECT f.id AS ID,f.consultation AS Consultation,c.medecin AS Médecin,d.id_patient AS"
              + " Patient,f.debut AS Début,f.fin AS Fin,f.motif AS Motif,f.valide AS"
              + " Validé,f.cree_le AS Émission,DATEDIFF(f.fin,f.debut)+1 AS Jours FROM certificat f"
              + " JOIN consultation c ON c.id=f.consultation JOIN dossiers_medicaux d ON"
              + " d.id_dossier=c.dossier";
      case FACTURES ->
          "SELECT f.id AS Numéro,d.id_patient AS Patient,f.consultation AS Consultation,f.total AS"
              + " Total,f.total-COALESCE((SELECT SUM(montant) FROM paiement WHERE facture=f.id),0)"
              + " AS Reste,f.statut AS Statut FROM facture f JOIN consultation c ON"
              + " c.id=f.consultation JOIN dossiers_medicaux d ON d.id_dossier=c.dossier";
      case AFACTURER ->
          "SELECT c.id AS Consultation,d.id_patient AS Patient,SUM(i.prix*i.quantite) AS Montant"
              + " FROM consultation c JOIN dossiers_medicaux d ON d.id_dossier=c.dossier JOIN"
              + " intervention i ON i.consultation=c.id WHERE c.cloturee AND NOT EXISTS(SELECT 1"
              + " FROM facture f WHERE f.consultation=c.id) GROUP BY c.id,d.id_patient";
      case ENCAISSEMENTS ->
          "SELECT p.id AS Reçu,p.facture AS Facture,d.id_patient AS Patient,p.auteur AS"
              + " Auteur,p.reference AS Référence,p.montant AS Montant,p.date_paiement AS Date FROM"
              + " paiement p JOIN facture f ON f.id=p.facture JOIN consultation c ON"
              + " c.id=f.consultation JOIN dossiers_medicaux d ON d.id_dossier=c.dossier";
      case CHARGES ->
          "SELECT id AS ID,jour AS Jour,motif AS Motif,montant AS Montant FROM charge_cabinet";
      case COMPTES ->
          "SELECT u.id_utilisateur AS ID,u.login AS Identifiant,u.nom AS Nom,u.prenom AS"
              + " Prénom,u.email AS Email,u.actif AS Actif,GROUP_CONCAT(r.type ORDER BY r.type) AS"
              + " Rôles FROM utilisateurs u LEFT JOIN utilisateur_roles ur USING(id_utilisateur)"
              + " LEFT JOIN roles r USING(id_role) GROUP BY u.id_utilisateur";
      case CABINET -> "SELECT id AS ID,nom AS Nom,adresse AS Adresse FROM cabinet";
    };
  }
}
