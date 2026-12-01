package ma.dentalPro.cabinet.repository;

/** Requêtes paramétrées du DAO du cabinet. */
public enum PracticeStatement {
  PATIENT_APPOINTMENTS(
      "SELECT debut AS Début,fin AS Fin,medecin AS Médecin,statut AS Statut FROM rdv WHERE"
          + " patient=? ORDER BY debut DESC,id DESC"),
  PATIENT_FINANCE(
      "SELECT f.id AS Facture,f.statut AS Statut,f.total AS Facturé,COALESCE(SUM(p.montant),0) AS"
          + " Encaissé,f.total-COALESCE(SUM(p.montant),0) AS Reste FROM facture f JOIN consultation"
          + " c ON c.id=f.consultation JOIN dossiers_medicaux d ON d.id_dossier=c.dossier LEFT JOIN"
          + " paiement p ON p.facture=f.id WHERE d.id_patient=? GROUP BY f.id ORDER BY f.id DESC"),
  PATIENT_CLINICAL(
      "SELECT c.id AS Consultation,c.date_visite AS Date,c.observations AS Observation,c.cloturee"
          + " AS Clôturée FROM consultation c JOIN dossiers_medicaux d ON d.id_dossier=c.dossier"
          + " WHERE d.id_patient=? ORDER BY c.date_visite DESC,c.id DESC"),
  PATIENT_RISKS(
      "SELECT a.libelle AS Antécédent,pa.risque AS Risque,pa.commentaire AS Commentaire FROM"
          + " patient_antecedents pa JOIN antecedents a USING(id_antecedent) WHERE pa.id_patient=?"
          + " ORDER BY a.libelle"),
  PATIENT_TEETH(
      "SELECT i.zone AS Zone,a.libelle AS Acte,c.date_visite AS Date,i.quantite AS Quantité FROM"
          + " intervention i JOIN acte a ON a.id=i.acte JOIN consultation c ON c.id=i.consultation"
          + " JOIN dossiers_medicaux d ON d.id_dossier=c.dossier WHERE d.id_patient=? ORDER BY"
          + " c.date_visite DESC,i.id"),
  ACTIVE_ROLES(
      "SELECT r.type FROM utilisateurs u JOIN utilisateur_roles ur USING(id_utilisateur) JOIN roles"
          + " r USING(id_role) WHERE u.id_utilisateur=? AND u.actif=1"),
  DASHBOARD_APPOINTMENTS(
      """
      SELECT DATE_FORMAT(r.debut,'%d/%m %H:%i') AS Début,
             CONCAT_WS(' ', p.prenom, p.nom) AS Patient,
             CONCAT_WS(' ', u.prenom, u.nom) AS Médecin,
             CASE r.statut WHEN 'PLANIFIE' THEN 'Planifié' WHEN 'CONFIRME' THEN 'Confirmé'
               WHEN 'ARRIVE' THEN 'Arrivé' WHEN 'EN_COURS' THEN 'En consultation'
               WHEN 'RECU' THEN 'Reçu' WHEN 'ABSENT' THEN 'Absent' WHEN 'ANNULE' THEN 'Annulé'
               ELSE r.statut END AS État
      FROM rdv r JOIN patients p ON p.id_patient=r.patient
      JOIN utilisateurs u ON u.id_utilisateur=r.medecin
      WHERE r.debut>=? AND r.debut<? ORDER BY r.debut,r.id LIMIT 8
      """),
  DASHBOARD_WAITING(
      """
      SELECT CONCAT_WS(' ', p.prenom, p.nom) AS Patient,
             DATE_FORMAT(r.arrivee,'%d/%m %H:%i') AS Arrivée,
             CONCAT_WS(' ', u.prenom, u.nom) AS Médecin
      FROM rdv r JOIN patients p ON p.id_patient=r.patient
      JOIN utilisateurs u ON u.id_utilisateur=r.medecin
      WHERE r.statut='ARRIVE' ORDER BY r.arrivee,r.id LIMIT 8
      """),
  ACTIVITY_TOTALS(
      "SELECT (SELECT COUNT(*) FROM rdv WHERE debut>=? AND debut<?),(SELECT COUNT(*) FROM rdv WHERE"
          + " statut='RECU' AND debut>=? AND debut<?),(SELECT COUNT(*) FROM consultation WHERE"
          + " date_visite>=? AND date_visite<?),(SELECT COALESCE(SUM(montant),0) FROM paiement"
          + " WHERE date_paiement>=? AND date_paiement<?)"),
  EXPENSE_TOTAL("SELECT COALESCE(SUM(montant),0) FROM charge_cabinet WHERE jour BETWEEN ? AND ?"),
  UPDATE_PATIENT(
      "UPDATE patients SET nom=?,prenom=?,date_naissance=?,telephone=?,email=?,adresse=? WHERE"
          + " id_patient=?"),
  INSERT_PATIENT(
      "INSERT INTO patients(nom,prenom,date_naissance,telephone,email,adresse)"
          + " VALUES(?,?,?,?,?,?)"),
  CREATE_RECORD("INSERT INTO dossiers_medicaux(numero_dossier,id_patient) VALUES(?,?)"),
  TOGGLE_ARCHIVE("UPDATE patients SET archive=1-archive WHERE id_patient=?"),
  SET_APPOINTMENT_STATE(
      "UPDATE rdv SET statut=?,arrivee=IF(?='ARRIVE',CURRENT_TIMESTAMP(6),NULL) WHERE id=? AND"
          + " statut IN ('PLANIFIE','CONFIRME')"),
  SET_HISTORY(
      "INSERT INTO patient_antecedents(id_antecedent,id_patient,risque,commentaire) VALUES(?,?,?,?)"
          + " ON DUPLICATE KEY UPDATE risque=?,commentaire=?"),
  LOCK_RECORD("SELECT id_patient FROM dossiers_medicaux WHERE id_dossier=? FOR UPDATE"),
  BEGIN_APPOINTMENT(
      "UPDATE rdv SET statut='EN_COURS' WHERE id=? AND patient=? AND medecin=? AND"
          + " statut='ARRIVE'"),
  CREATE_VISIT("INSERT INTO consultation(dossier,medecin,rdv,observations) VALUES(?,?,?,?)"),
  UPDATE_NOTE("UPDATE consultation SET observations=? WHERE id=? AND medecin=? AND NOT cloturee"),
  CLOSE_VISIT("UPDATE consultation SET cloturee=1 WHERE id=? AND medecin=? AND NOT cloturee"),
  FINISH_APPOINTMENT(
      "UPDATE rdv JOIN consultation c ON c.rdv=rdv.id SET rdv.statut='RECU' WHERE c.id=?"),
  CREATE_ACT("INSERT INTO acte(libelle,tarif,global_) VALUES(?,?,?)"),
  SET_PRICE("UPDATE acte SET tarif=? WHERE id=?"),
  LOCK_ACT("SELECT tarif,global_ FROM acte WHERE id=? FOR UPDATE"),
  RECORD_INTERVENTION(
      "INSERT INTO intervention(consultation,acte,quantite,prix,zone) VALUES(?,?,?,?,?)"),
  CREATE_DRUG("INSERT INTO medicament(libelle) VALUES(?)"),
  TOGGLE_DRUG("UPDATE medicament SET actif=1-actif WHERE id=?"),
  CREATE_ORDER("INSERT INTO ordonnance(consultation) VALUES(?)"),
  LOCK_ORDER(
      "SELECT o.id FROM ordonnance o JOIN consultation c ON c.id=o.consultation WHERE o.id=? AND"
          + " NOT o.valide AND c.medecin=? AND NOT c.cloturee FOR UPDATE"),
  ADD_PRESCRIPTION(
      "INSERT INTO prescription(ordonnance,medicament,instructions,frequence,duree) SELECT"
          + " ?,id,?,?,? FROM medicament WHERE id=? AND actif"),
  UPDATE_PRESCRIPTION(
      "UPDATE prescription SET instructions=?,frequence=?,duree=? WHERE ordonnance=? AND id=?"),
  VALIDATE_ORDER(
      "UPDATE ordonnance SET valide=1 WHERE id=? AND EXISTS(SELECT 1 FROM prescription WHERE"
          + " ordonnance=?)"),
  LOCK_CERTIFICATE(
      "SELECT f.id FROM certificat f JOIN consultation c ON c.id=f.consultation WHERE f.id=? AND"
          + " NOT f.valide AND NOT c.cloturee AND c.medecin=? FOR UPDATE"),
  VALIDATE_CERTIFICATE("UPDATE certificat SET valide=1 WHERE id=?"),
  CREATE_CERTIFICATE("INSERT INTO certificat(consultation,debut,fin,motif) VALUES(?,?,?,?)"),
  UPDATE_CERTIFICATE("UPDATE certificat SET debut=?,fin=?,motif=? WHERE id=?"),
  LOCK_CLOSED_VISIT("SELECT id FROM consultation WHERE id=? AND cloturee FOR UPDATE"),
  GENERATE_INVOICE(
      "INSERT INTO facture(consultation,total) SELECT consultation,SUM(prix*quantite) FROM"
          + " intervention WHERE consultation=? GROUP BY consultation"),
  VALIDATE_INVOICE("UPDATE facture SET statut='VALIDEE' WHERE id=? AND statut='BROUILLON'"),
  LOCK_INVOICE("SELECT total,statut FROM facture WHERE id=? FOR UPDATE"),
  LOCK_PAYMENTS("SELECT montant FROM paiement WHERE facture=? FOR UPDATE"),
  CANCEL_INVOICE("UPDATE facture SET statut='ANNULEE' WHERE id=?"),
  INSERT_PAYMENT("INSERT INTO paiement(facture,auteur,montant,reference) VALUES(?,?,?,?)"),
  INSERT_EXPENSE("INSERT INTO charge_cabinet(auteur,jour,motif,montant) VALUES(?,?,?,?)"),
  UPDATE_PRACTICE("UPDATE cabinet SET nom=?,adresse=? WHERE id=1"),
  LOCK_OPEN_VISIT(
      "SELECT id FROM consultation WHERE id=? AND medecin=? AND NOT cloturee FOR UPDATE"),
  LOCK_MOVABLE_APPOINTMENT(
      "SELECT patient,medecin FROM rdv WHERE id=? AND statut IN ('PLANIFIE','CONFIRME') FOR"
          + " UPDATE"),
  LOCK_DOCTOR(
      "SELECT u.id_utilisateur FROM utilisateurs u JOIN utilisateur_roles ur USING(id_utilisateur)"
          + " JOIN roles r USING(id_role) WHERE u.id_utilisateur=? AND u.actif AND r.type='MEDECIN'"
          + " FOR UPDATE"),
  FIND_OVERLAPS(
      "SELECT id FROM rdv WHERE medecin=? AND debut<? AND fin>? AND statut NOT IN"
          + " ('ANNULE','ABSENT') AND id<>? FOR UPDATE"),
  BLOCK_SLOT("INSERT INTO indisponibilite(medecin,debut,fin) VALUES(?,?,?)"),
  LOCK_ACTIVE_PATIENT(
      "SELECT id_patient FROM patients WHERE id_patient=? AND NOT archive FOR UPDATE"),
  FIND_ABSENCES("SELECT id FROM indisponibilite WHERE medecin=? AND debut<? AND fin>? FOR UPDATE"),
  MOVE_APPOINTMENT("UPDATE rdv SET debut=?,fin=? WHERE id=?"),
  INSERT_APPOINTMENT("INSERT INTO rdv(patient,medecin,debut,fin) VALUES(?,?,?,?)"),
  LOCK_PRACTICE("SELECT id FROM cabinet WHERE id=1 FOR UPDATE"),
  CREATE_USER("INSERT INTO utilisateurs(login,nom,prenom,email,mot_de_passe) VALUES(?,?,?,?,?)"),
  ASSIGN_ROLE("INSERT INTO utilisateur_roles SELECT ?,id_role FROM roles WHERE type=?"),
  UPDATE_USER("UPDATE utilisateurs SET nom=?,prenom=?,email=? WHERE id_utilisateur=?"),
  TOGGLE_ACCOUNT("UPDATE utilisateurs SET actif=1-actif WHERE id_utilisateur=?"),
  REMOVE_ROLE(
      "DELETE ur FROM utilisateur_roles ur JOIN roles r USING(id_role) WHERE ur.id_utilisateur=?"
          + " AND r.type=?"),
  LOCK_ACTIVE_ADMINS(
      "SELECT u.id_utilisateur FROM utilisateurs u JOIN utilisateur_roles ur USING(id_utilisateur)"
          + " JOIN roles r USING(id_role) WHERE r.type='ADMIN' AND u.actif FOR UPDATE");
  final String sql;

  PracticeStatement(String sql) {
    this.sql = sql;
  }
}
