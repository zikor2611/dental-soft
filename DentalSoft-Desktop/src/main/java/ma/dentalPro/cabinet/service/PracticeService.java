package ma.dentalPro.cabinet.service;

import static ma.dentalPro.cabinet.repository.PracticeStatement.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import ma.dentalPro.cabinet.dto.*;
import ma.dentalPro.cabinet.repository.*;
import ma.dentalPro.service.security.authentication.api.AuthService;
import org.mindrot.jbcrypt.BCrypt;

public final class PracticeService implements CabinetService {
  private final CabinetRepository db;
  private final AuthService auth;

  public PracticeService(CabinetRepository db, AuthService auth) {
    this.db = db;
    this.auth = auth;
  }

  private long actor() {
    var p = auth.getCurrentPrincipal();
    require(p != null, "Session terminée.");
    return p.id();
  }

  static void require(boolean ok, String message) {
    if (!ok) throw new IllegalArgumentException(message);
  }

  public Set<String> roles() throws SQLException {
    var rows = db.query(ACTIVE_ROLES, actor()).rows();
    var result = new HashSet<String>();
    for (var r : rows) result.add(r.getFirst().substring(0, 1));
    return Set.copyOf(result);
  }

  private void allow(String rights) throws SQLException {
    require(roles().stream().anyMatch(rights::contains), "Action non autorisée.");
  }

  private List<String> one(PracticeStatement sql, Object... params) throws SQLException {
    var rows = db.query(sql, params).rows();
    require(rows.size() == 1, "Enregistrement introuvable ou état incompatible.");
    return rows.getFirst();
  }

  public TablePage page(
      Section s, String filter, int page, LocalDate from, LocalDate to, Long doctor)
      throws SQLException {
    allow(s.roles);
    require(page >= 0, "Page invalide.");
    require(!to.isBefore(from), "Période invalide.");
    if (s == Section.PILOTAGE) return dashboard(from, to);
    return db.page(s, filter, page, from, to, doctor);
  }

  public Map<String, TablePage> patientHistory(long patient) throws SQLException {
    allow("SM");
    var pages = new LinkedHashMap<String, TablePage>();
    pages.put("Rendez-vous", db.query(PATIENT_APPOINTMENTS, patient));
    pages.put("Situation financière", db.query(PATIENT_FINANCE, patient));
    if (roles().contains("M")) {
      pages.put("Consultations", db.query(PATIENT_CLINICAL, patient));
      pages.put("Antécédents", db.query(PATIENT_RISKS, patient));
      pages.put("Schéma dentaire", db.query(PATIENT_TEETH, patient));
    }
    return pages;
  }

  public TablePage dashboard(LocalDate from, LocalDate to) throws SQLException {
    allow("SM");
    require(!to.isBefore(from), "Période invalide.");
    var end = to.plusDays(1);
    var row = new ArrayList<>(one(ACTIVITY_TOTALS, from, end, from, end, from, end, from, end));
    var labels = new ArrayList<>(List.of("Rendez-vous", "Reçus", "Consultations", "Recettes MAD"));
    if (roles().contains("M")) {
      String expense = one(EXPENSE_TOTAL, from, to).getFirst();
      row.add(expense);
      row.add(new BigDecimal(row.get(3)).subtract(new BigDecimal(expense)).toPlainString());
      labels.add("Charges MAD");
      labels.add("Solde MAD");
    }
    return new TablePage(labels, List.of(row));
  }

  @Override
  public DashboardOverview dashboardOverview(LocalDate from, LocalDate to) throws SQLException {
    return db.transaction(() -> {
      var metrics = dashboard(from, to);
      var appointments = db.query(DASHBOARD_APPOINTMENTS, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
      var waiting = db.query(DASHBOARD_WAITING);
      return new DashboardOverview(metrics, appointments, waiting);
    });
  }

  public TablePage document(Section type, long id) throws SQLException {
    String key =
        switch (type) {
          case ENCAISSEMENTS -> {
            allow("S");
            yield "Reçu";
          }
          case FACTURES -> {
            allow("S");
            yield "Numéro";
          }
          case CERTIFICATS, ORDONNANCES -> {
            allow("M");
            yield "ID";
          }
          default -> throw new IllegalArgumentException("Document indisponible.");
        };
    var result = db.document(type, key, id);
    require(!result.rows().isEmpty(), "Aucun document validé.");
    return result;
  }

  private static LocalDateTime time(String s) {
    return LocalDateTime.parse(s.trim().replace(' ', 'T'));
  }

  private static BigDecimal amount(String s) {
    var n = new BigDecimal(s.replace(',', '.')).setScale(2, java.math.RoundingMode.UNNECESSARY);
    require(n.signum() > 0, "Montant positif requis.");
    return n;
  }

  private void changed(PracticeStatement sql, Object... args) throws SQLException {
    require(db.update(sql, args) == 1, "État incompatible ou enregistrement absent.");
  }

  public String execute(CabinetRequest request) throws SQLException {
    Operation op = request.operation();
    String[] a = request.fields().toArray(String[]::new);
    require(a.length == op.fields.size(), "Formulaire incomplet.");
    for (int i = 0; i < a.length; i++) {
      a[i] = a[i].trim();
      require(
          !a[i].isEmpty() || op.fields.get(i).contains("facultati"),
          "Champ requis : " + op.fields.get(i));
    }
    return db.transaction(
        () -> {
          allow(op.roles);
          return apply(op, a);
        });
  }

  private String apply(Operation op, String[] a) throws SQLException {
    switch (op) {
      case PATIENT, EDIT_PATIENT -> {
        int k = op == Operation.PATIENT ? 0 : 1;
        var birth = LocalDate.parse(a[k + 2]);
        require(!birth.isAfter(LocalDate.now()), "Naissance dans le futur.");
        var email = a[k + 4].isEmpty() ? null : a[k + 4];
        if (k == 1) changed(UPDATE_PATIENT, a[1], a[2], birth, a[4], email, a[6], a[0]);
        else {
          long id = db.insert(INSERT_PATIENT, a[0], a[1], birth, a[3], email, a[5]);
          db.update(CREATE_RECORD, "DM-" + String.format("%08d", id), id);
          return "Patient et dossier créés. Patient n° " + id;
        }
      }
      case ARCHIVE -> changed(TOGGLE_ARCHIVE, a[0]);
      case BOOK, MOVE, BLOCK -> {
        return schedule(op, a);
      }
      case STATE -> {
        require(
            Set.of("CONFIRME", "ANNULE", "ARRIVE", "ABSENT").contains(a[1]), "Statut invalide.");
        changed(SET_APPOINTMENT_STATE, a[1], a[1], a[0]);
      }
      case RISK -> db.update(SET_HISTORY, a[0], a[1], a[2], a[3], a[2], a[3]);
      case VISIT -> {
        var patient = one(LOCK_RECORD, a[0]).getFirst();
        if (!a[1].isBlank()) changed(BEGIN_APPOINTMENT, a[1], patient, actor());
        return "Consultation n° "
            + db.insert(CREATE_VISIT, a[0], actor(), a[1].isBlank() ? null : a[1], a[2]);
      }
      case NOTE -> changed(UPDATE_NOTE, a[1], a[0], actor());
      case CLOSE -> {
        changed(CLOSE_VISIT, a[0], actor());
        db.update(FINISH_APPOINTMENT, a[0]);
      }
      case ACT -> {
        require(Set.of("GLOBAL", "LOCAL").contains(a[2]), "Portée invalide.");
        db.update(CREATE_ACT, a[0], amount(a[1]), a[2].equals("GLOBAL"));
      }
      case PRICE -> changed(SET_PRICE, amount(a[1]), a[0]);
      case CARE -> {
        openVisit(a[0]);
        var act = one(LOCK_ACT, a[1]);
        require(!act.get(1).equals("0") || !a[3].isEmpty(), "Dent ou zone obligatoire.");
        int qty = Integer.parseInt(a[2]);
        require(qty > 0, "Quantité positive requise.");
        db.update(RECORD_INTERVENTION, a[0], a[1], qty, act.get(0), a[3]);
      }
      case DRUG -> db.update(CREATE_DRUG, a[0]);
      case DRUG_STATE -> changed(TOGGLE_DRUG, a[0]);
      case RX -> {
        openVisit(a[0]);
        return "Ordonnance n° " + db.insert(CREATE_ORDER, a[0]);
      }
      case RX_LINE, RX_EDIT, RX_OK -> {
        one(LOCK_ORDER, a[0], actor());
        if (op == Operation.RX_LINE) changed(ADD_PRESCRIPTION, a[0], a[2], a[3], a[4], a[1]);
        else if (op == Operation.RX_EDIT)
          changed(UPDATE_PRESCRIPTION, a[2], a[3], a[4], a[0], a[1]);
        else changed(VALIDATE_ORDER, a[0], a[0]);
      }
      case CERT, CERT_EDIT, CERT_OK -> {
        if (op == Operation.CERT) openVisit(a[0]);
        else one(LOCK_CERTIFICATE, a[0], actor());
        if (op == Operation.CERT_OK) changed(VALIDATE_CERTIFICATE, a[0]);
        else {
          var from = LocalDate.parse(a[1]);
          var to = LocalDate.parse(a[2]);
          require(!to.isBefore(from), "Période invalide.");
          if (op == Operation.CERT) db.update(CREATE_CERTIFICATE, a[0], from, to, a[3]);
          else changed(UPDATE_CERTIFICATE, from, to, a[3], a[0]);
        }
      }
      case BILL -> {
        one(LOCK_CLOSED_VISIT, a[0]);
        changed(GENERATE_INVOICE, a[0]);
      }
      case VALIDATE -> changed(VALIDATE_INVOICE, a[0]);
      case PAY, CANCEL -> {
        var bill = one(LOCK_INVOICE, a[0]);
        var payments = db.query(LOCK_PAYMENTS, a[0]).rows();
        if (op == Operation.CANCEL) {
          require(payments.isEmpty() && !bill.get(1).equals("ANNULEE"), "Annulation impossible.");
          changed(CANCEL_INVOICE, a[0]);
        } else {
          var balance = new BigDecimal(bill.get(0));
          for (var p : payments) balance = balance.subtract(new BigDecimal(p.getFirst()));
          var value = amount(a[1]);
          require(
              bill.get(1).equals("VALIDEE") && value.compareTo(balance) <= 0,
              "Facture non validée ou solde insuffisant.");
          db.update(INSERT_PAYMENT, a[0], actor(), value, a[2]);
        }
      }
      case EXPENSE -> db.update(INSERT_EXPENSE, actor(), LocalDate.parse(a[0]), a[1], amount(a[2]));
      case SETTINGS -> changed(UPDATE_PRACTICE, a[0], a[1]);
      case USER, USER_EDIT, ENABLE, ROLE_ADD, ROLE_DEL -> {
        manageAccount(op, a);
      }
    }
    return "Modification enregistrée.";
  }

  private void openVisit(String id) throws SQLException {
    one(LOCK_OPEN_VISIT, id, actor());
  }

  private String schedule(Operation op, String[] a) throws SQLException {
    String doctor, patient = null;
    int offset;
    if (op == Operation.BLOCK) {
      doctor = Long.toString(actor());
      offset = 0;
    } else if (op == Operation.BOOK) {
      patient = a[0];
      doctor = a[1];
      offset = 2;
    } else {
      var appointment = one(LOCK_MOVABLE_APPOINTMENT, a[0]);
      patient = appointment.get(0);
      doctor = appointment.get(1);
      offset = 1;
    }
    var start = time(a[offset]);
    var end = time(a[offset + 1]);
    require(end.isAfter(start), "La fin doit suivre le début.");
    one(LOCK_DOCTOR, doctor);
    var conflicts =
        db.query(FIND_OVERLAPS, doctor, end, start, op == Operation.MOVE ? a[0] : 0).rows();
    if (op == Operation.BLOCK) {
      db.update(BLOCK_SLOT, doctor, start, end);
      return "Indisponibilité enregistrée. RDV à déplacer : " + conflicts;
    }
    require(conflicts.isEmpty(), "Créneau déjà occupé.");
    one(LOCK_ACTIVE_PATIENT, patient);
    require(db.query(FIND_ABSENCES, doctor, end, start).rows().isEmpty(), "Médecin indisponible.");
    if (op == Operation.MOVE) changed(MOVE_APPOINTMENT, start, end, a[0]);
    else return "Rendez-vous n° " + db.insert(INSERT_APPOINTMENT, patient, doctor, start, end);
    return "Rendez-vous déplacé.";
  }

  private void manageAccount(Operation op, String[] a) throws SQLException {
    // Sérialise les changements de rôles pour protéger le dernier administrateur actif.
    one(LOCK_PRACTICE);
    if (op == Operation.USER) {
      var errors =
          new ma.dentalPro.service.security.authentication.impl.LoginFormValidatorImpl()
              .validate(new ma.dentalPro.dto.security.authentication.AuthRequest(a[0], a[4]));
      require(errors.isEmpty(), String.join(" ", errors.values()));
      long id =
          db.insert(CREATE_USER, a[0], a[1], a[2], a[3], BCrypt.hashpw(a[4], BCrypt.gensalt()));
      changed(ASSIGN_ROLE, id, a[5]);
    } else if (op == Operation.USER_EDIT) changed(UPDATE_USER, a[1], a[2], a[3], a[0]);
    else if (op == Operation.ENABLE) changed(TOGGLE_ACCOUNT, a[0]);
    else if (op == Operation.ROLE_ADD) changed(ASSIGN_ROLE, a[0], a[1]);
    else changed(REMOVE_ROLE, a[0], a[1]);
    require(
        !db.query(LOCK_ACTIVE_ADMINS).rows().isEmpty(),
        "Le dernier administrateur doit rester actif.");
  }
}
