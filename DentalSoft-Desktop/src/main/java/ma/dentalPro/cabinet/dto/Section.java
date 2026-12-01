package ma.dentalPro.cabinet.dto;

public enum Section {
  PILOTAGE("Tableau de bord", "SM"),
  PATIENTS("Patients", "SM"),
  MEDECINS("Médecins", "SM"),
  AGENDA("Agenda", "SM"),
  ATTENTE("File d’attente", "SM"),
  ABSENCES("Indisponibilités", "SM"),
  DOSSIERS("Dossiers médicaux", "M"),
  RISQUES("Antécédents", "M"),
  CONSULTATIONS("Consultations", "M"),
  ACTES("Catalogue des actes", "M"),
  INTERVENTIONS("Interventions", "M"),
  MEDICAMENTS("Médicaments", "M"),
  ORDONNANCES("Ordonnances", "M"),
  CERTIFICATS("Certificats", "M"),
  FACTURES("Factures", "SM"),
  AFACTURER("Consultations à facturer", "S"),
  ENCAISSEMENTS("Reçus", "SM"),
  CHARGES("Charges du cabinet", "M"),
  COMPTES("Comptes du personnel", "A"),
  CABINET("Paramètres du cabinet", "A");
  public final String title, roles;

  Section(String title, String roles) {
    this.title = title;
    this.roles = roles;
  }

  public String toString() {
    return title;
  }
}
