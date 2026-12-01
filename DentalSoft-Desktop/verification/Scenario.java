import java.time.*;
import java.util.*;
import ma.dentalPro.cabinet.dto.*;
import ma.dentalPro.cabinet.repository.*;
import ma.dentalPro.cabinet.service.*;
import ma.dentalPro.cabinet.ui.*;
import ma.dentalPro.config.ApplicationContext;
import ma.dentalPro.dto.security.authentication.*;
import ma.dentalPro.service.security.authentication.api.AuthService;

public class Scenario {
  static final ApplicationContext context = ApplicationContext.getInstance();
  static final CabinetService app = context.getBean(CabinetService.class);
  static final AuthService auth = context.getBean(AuthService.class);
  static final LocalDate day = LocalDate.now();
  static final String run = UUID.randomUUID().toString().substring(0, 8);

  static void check(boolean value, String message) {
    if (!value) throw new AssertionError(message);
  }

  interface Step {
    void run() throws Exception;
  }

  static void refused(Step step) throws Exception {
    try {
      step.run();
    } catch (IllegalArgumentException expected) {
      return;
    }
    throw new AssertionError("Refus attendu");
  }

  static void login(String user, String pass) {
    auth.logout();
    check(auth.authenticate(new AuthRequest(user, pass)).isSuccess(), "Connexion " + user);
  }

  static TablePage page(Section s, String filter) throws Exception {
    return app.page(s, filter, 0, day.minusYears(2), day.plusYears(2), null);
  }

  static String id(String result) {
    return result.substring(result.lastIndexOf(' ') + 1);
  }

  static void pages() throws Exception {
    var roles = app.roles();
    for (var section : Section.values())
      if (roles.stream().anyMatch(section.roles::contains)) page(section, "");
  }

  // Deux connexions physiques, deux transactions, un même créneau ou solde.
  static void race(Operation op, String[] first, String[] second) throws Exception {
    var settings = new Properties();
    try (var input =
        java.nio.file.Files.newInputStream(
            java.nio.file.Path.of(System.getProperty("dentalpro.config")))) {
      settings.load(input);
    }
    try (var connection = ma.dentalPro.config.JdbcConnectionFactory.createConnection(settings);
        var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
      var other = new PracticeService(new JdbcCabinetRepository(connection), auth);
      var gate = new java.util.concurrent.CyclicBarrier(2);
      var outcomes = new ArrayList<java.util.concurrent.Future<Boolean>>();
      for (var pair : List.of(Map.entry(app, first), Map.entry(other, second))) {
        outcomes.add(
            executor.submit(
                () -> {
                  gate.await();
                  try {
                    pair.getKey().execute(op, pair.getValue());
                    return true;
                  } catch (IllegalArgumentException ex) {
                    return false;
                  }
                }));
      }
      check(
          outcomes.get(0).get() != outcomes.get(1).get(),
          "Une seule opération concurrente doit réussir : " + op);
    }
  }

  public static void main(String[] args) throws Exception {
    check(context.isReady(), context.getInitializationError());
    var testSettings = new Properties();
    try(var input=java.nio.file.Files.newInputStream(java.nio.file.Path.of(System.getProperty("dentalpro.config")))){
      testSettings.load(input);
    }
    if(!testSettings.getProperty("dataSource.url","").matches("jdbc:mysql://[^/]+/dentalsoft_evaluation(?:[?].*)?"))
      throw new IllegalArgumentException("Le scénario utilise uniquement la base dentalsoft_evaluation.");

    check(
        !auth.authenticate(new AuthRequest("amina.secretariat", "Incorrect@2026")).isSuccess(),
        "Mot de passe invalide");
    login("amina.secretariat", "Secretariat@2025");
    pages();
    javax.swing.SwingUtilities.invokeAndWait(
        () -> {
          try {
            new WorkspaceFrame(app, auth, () -> {}).dispose();
          } catch (Exception e) {
            throw new RuntimeException(e);
          }
        });
    refused(() -> page(Section.DOSSIERS, ""));
    var patient =
        id(
            app.execute(
                Operation.PATIENT, "Essai-" + run, "Démo", "1999-01-02", "0600000000", "", ""));
    String start = day.plusDays(3) + " 09:00", end = day.plusDays(3) + " 09:30";
    // Réserver un médecin dédié rend le scénario rejouable sans déplacer d’autres RDV.
    login("admin.omar", "Admin@2025");
    pages();
    refused(()->app.execute(Operation.ENABLE,"1"));
    refused(()->app.execute(Operation.ROLE_DEL,"1","ADMIN"));
    String rejected="rollback."+run;
    refused(()->app.execute(Operation.USER,rejected,"Test","Rollback",rejected+"@example.invalid","Pass-Test-2026","INCONNU"));
    check(page(Section.COMPTES,rejected).rows().isEmpty(),"Annulation de l'insertion après erreur de rôle");
    String account = "dr." + run;
    app.execute(
        Operation.USER,
        account,
        "Docteur",
        "Démo",
        run + "@example.invalid",
        "Test-Compte-2026",
        "MEDECIN");
    String doctor = page(Section.COMPTES, account).rows().getFirst().getFirst();
    refused(() -> page(Section.PATIENTS, ""));
    login("amina.secretariat", "Secretariat@2025");
    String rdv = id(app.execute(Operation.BOOK, patient, doctor, start, end));
    refused(
        () ->
            app.execute(
                Operation.BOOK,
                patient,
                doctor,
                day.plusDays(3) + " 09:15",
                day.plusDays(3) + " 09:45"));
    String[] concurrentSlot = {
      patient, doctor, day.plusDays(3) + " 14:00", day.plusDays(3) + " 15:00"
    };
    race(Operation.BOOK, concurrentSlot, concurrentSlot.clone());
    app.execute(Operation.ARCHIVE,patient);
    refused(()->app.execute(Operation.BOOK,patient,doctor,day.plusDays(4)+" 15:00",day.plusDays(4)+" 16:00"));
    app.execute(Operation.ARCHIVE,patient);
    app.execute(Operation.STATE, rdv, "ARRIVE");
    login(account, "Test-Compte-2026");
    pages();
    var dossier = page(Section.DOSSIERS, "Essai-" + run).rows().getFirst().getFirst();
    var visit = id(app.execute(Operation.VISIT, dossier, rdv, "Observation de démonstration"));
    app.execute(Operation.CARE, visit, "1", "1", "");
    app.execute(Operation.CARE, visit, "2", "1", "26");
    app.execute(Operation.DRUG, "Démo " + run);
    var drug = page(Section.MEDICAMENTS, run).rows().getFirst().getFirst();
    var order = id(app.execute(Operation.RX, visit));
    refused(() -> app.execute(Operation.RX_OK, order));
    app.execute(
        Operation.RX_LINE,
        order,
        drug,
        "Ligne de démonstration",
        "Fréquence fictive",
        "Durée fictive");
    app.execute(Operation.RX_OK, order);
    check(
        app.document(Section.ORDONNANCES, Long.parseLong(order)).rows().size() == 1, "Ordonnance");
    app.execute(Operation.CERT, visit, day.toString(), day.toString(), "Démonstration");
    var certificate =
        page(Section.CERTIFICATS, visit).rows().stream()
            .filter(r -> r.get(1).equals(visit))
            .findFirst()
            .orElseThrow()
            .getFirst();
    app.execute(Operation.CERT_OK, certificate);
    app.document(Section.CERTIFICATS, Long.parseLong(certificate));
    app.execute(Operation.EXPENSE, day.toString(), "Démonstration " + run, "200");
    app.dashboard(day, day);
    check(
        app.patientHistory(Long.parseLong(patient)).containsKey("Consultations"),
        "Historique médecin");
    app.execute(Operation.CLOSE, visit);
    refused(() -> app.execute(Operation.NOTE, visit, "Modification tardive"));
    login("amina.secretariat", "Secretariat@2025");
    app.execute(Operation.BILL, visit);
    String bill =
        page(Section.FACTURES, visit).rows().stream()
            .filter(r -> r.get(2).equals(visit))
            .findFirst()
            .orElseThrow()
            .getFirst();
    app.execute(Operation.VALIDATE, bill);
    app.execute(Operation.PAY, bill, "300", run + "-1");
    var doc = app.document(Section.FACTURES, Long.parseLong(bill));
    check(doc.rows().getFirst().get(3).equals("850.00"), "Total");
    check(doc.rows().getFirst().get(4).equals("550.00"), "Reste");
    race(
        Operation.PAY,
        new String[] {bill, "550", run + "-2a"},
        new String[] {bill, "550", run + "-2b"});
    refused(() -> app.execute(Operation.PAY, bill, "1", run + "-3"));
    check(
        !app.patientHistory(Long.parseLong(patient)).containsKey("Consultations"),
        "Historique secrétaire");
    app.dashboard(day, day);
    auth.logout();
    refused(() -> page(Section.PATIENTS, ""));
    System.out.println(
        "PASS : droits, dossier unique, agenda, consultation, 850 - 300 - 550 = 0, déconnexion.");
  }
}
