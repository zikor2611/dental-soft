package ma.dentalPro.cabinet.dto;

public enum Operation {
  PATIENT(
      Section.PATIENTS,
      "SM",
      "Créer une fiche",
      "Nom",
      "Prénom",
      "Naissance (AAAA-MM-JJ)",
      "Téléphone",
      "Email facultatif",
      "Adresse facultative"),
  EDIT_PATIENT(
      Section.PATIENTS,
      "SM",
      "Modifier la fiche",
      "ID patient",
      "Nom",
      "Prénom",
      "Naissance (AAAA-MM-JJ)",
      "Téléphone",
      "Email facultatif",
      "Adresse facultative"),
  ARCHIVE(Section.PATIENTS, "SM", "Archiver / réactiver", "ID patient"),
  BOOK(
      Section.AGENDA,
      "SM",
      "Planifier",
      "ID patient",
      "ID médecin",
      "Début (AAAA-MM-JJ HH:MM)",
      "Fin (AAAA-MM-JJ HH:MM)"),
  MOVE(
      Section.AGENDA,
      "SM",
      "Déplacer",
      "ID rendez-vous",
      "Début (AAAA-MM-JJ HH:MM)",
      "Fin (AAAA-MM-JJ HH:MM)"),
  STATE(
      Section.AGENDA,
      "SM",
      "Changer le statut",
      "ID rendez-vous",
      "Statut:CONFIRME/ANNULE/ARRIVE/ABSENT"),
  BLOCK(
      Section.ABSENCES,
      "M",
      "Déclarer une indisponibilité",
      "Début (AAAA-MM-JJ HH:MM)",
      "Fin (AAAA-MM-JJ HH:MM)"),
  RISK(
      Section.RISQUES,
      "M",
      "Associer un antécédent",
      "ID antécédent",
      "ID patient",
      "Niveau de risque",
      "Commentaire"),
  VISIT(
      Section.CONSULTATIONS,
      "M",
      "Ouvrir une consultation",
      "ID dossier",
      "ID rendez-vous facultatif",
      "Observation"),
  NOTE(Section.CONSULTATIONS, "M", "Modifier les observations", "ID consultation", "Observation"),
  CLOSE(Section.CONSULTATIONS, "M", "Clôturer", "ID consultation"),
  ACT(Section.ACTES, "M", "Ajouter un acte", "Libellé", "Tarif MAD", "Portée:LOCAL/GLOBAL"),
  PRICE(Section.ACTES, "M", "Modifier le tarif", "ID acte", "Tarif MAD"),
  CARE(
      Section.INTERVENTIONS,
      "M",
      "Enregistrer une intervention",
      "ID consultation",
      "ID acte",
      "Quantité",
      "Dent ou zone facultative"),
  DRUG(Section.MEDICAMENTS, "M", "Ajouter un médicament", "Libellé"),
  DRUG_STATE(Section.MEDICAMENTS, "M", "Activer / désactiver", "ID médicament"),
  RX(Section.ORDONNANCES, "M", "Créer une ordonnance", "ID consultation"),
  RX_LINE(
      Section.ORDONNANCES,
      "M",
      "Ajouter une prescription",
      "ID ordonnance",
      "ID médicament",
      "Quantité / consignes",
      "Fréquence",
      "Durée"),
  RX_EDIT(
      Section.ORDONNANCES,
      "M",
      "Modifier une prescription",
      "ID ordonnance",
      "ID ligne",
      "Quantité / consignes",
      "Fréquence",
      "Durée"),
  RX_OK(Section.ORDONNANCES, "M", "Valider", "ID ordonnance"),
  CERT(
      Section.CERTIFICATS,
      "M",
      "Créer un certificat",
      "ID consultation",
      "Du (AAAA-MM-JJ)",
      "Au (AAAA-MM-JJ)",
      "Motif"),
  CERT_EDIT(
      Section.CERTIFICATS,
      "M",
      "Modifier le certificat",
      "ID certificat",
      "Du (AAAA-MM-JJ)",
      "Au (AAAA-MM-JJ)",
      "Motif"),
  CERT_OK(Section.CERTIFICATS, "M", "Valider", "ID certificat"),
  BILL(Section.AFACTURER, "S", "Générer la facture", "ID consultation"),
  VALIDATE(Section.FACTURES, "S", "Valider", "Numéro facture"),
  CANCEL(Section.FACTURES, "S", "Annuler", "Numéro facture"),
  PAY(Section.FACTURES, "S", "Encaisser", "Numéro facture", "Montant MAD", "Référence unique"),
  EXPENSE(Section.CHARGES, "M", "Saisir une charge", "Jour (AAAA-MM-JJ)", "Motif", "Montant MAD"),
  USER(
      Section.COMPTES,
      "A",
      "Créer un compte",
      "Identifiant",
      "Nom",
      "Prénom",
      "Email",
      "Mot de passe",
      "Rôle:SECRETAIRE/MEDECIN/ADMIN"),
  USER_EDIT(Section.COMPTES, "A", "Modifier un compte", "ID compte", "Nom", "Prénom", "Email"),
  ENABLE(Section.COMPTES, "A", "Activer / désactiver", "ID compte"),
  ROLE_ADD(Section.COMPTES, "A", "Attribuer un rôle", "ID compte", "Rôle:SECRETAIRE/MEDECIN/ADMIN"),
  ROLE_DEL(Section.COMPTES, "A", "Retirer un rôle", "ID compte", "Rôle:SECRETAIRE/MEDECIN/ADMIN"),
  SETTINGS(Section.CABINET, "A", "Modifier le cabinet", "Nom", "Adresse");
  public final Section section;
  public final String roles, title;
  public final java.util.List<String> fields;

  Operation(Section section, String roles, String title, String... fields) {
    this.section = section;
    this.roles = roles;
    this.title = title;
    this.fields = java.util.List.of(fields);
  }
}
