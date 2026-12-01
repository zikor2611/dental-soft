import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import ma.dentalPro.cabinet.dto.Section;
import ma.dentalPro.cabinet.repository.JdbcCabinetRepository;
import ma.dentalPro.cabinet.service.PracticeService;
import ma.dentalPro.config.*;
import ma.dentalPro.dto.security.authentication.AuthRequest;
import ma.dentalPro.service.security.authentication.api.AuthService;

/** Jeu synthétique transactionnel. Les lignes sont annulées après les trois mesures. */
public class Benchmark {
  public static void main(String[] args) throws Exception {
    var auth = ApplicationContext.getInstance().getBean(AuthService.class);
    if (!auth.authenticate(new AuthRequest("dr.amine", "Medecin@2025")).isSuccess())
      throw new IllegalStateException();
    var settings = new Properties();
    try (var stream = Files.newInputStream(Path.of(System.getProperty("dentalpro.config")))) {
      settings.load(stream);
    }
    try (var c = JdbcConnectionFactory.createConnection(settings);
        var sql = c.createStatement()) {
      if (!"dentalsoft_evaluation".equals(c.getCatalog()))
        throw new IllegalArgumentException("Base de recette requise.");
      c.setAutoCommit(false);
      try {
        sql.execute("SET SESSION cte_max_recursion_depth=11000");
        String seq =
            "WITH RECURSIVE nombres(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM nombres WHERE n<";
        sql.executeUpdate(
            "INSERT INTO patients(nom,prenom) "
                + seq
                + "1000) SELECT CONCAT('BENCH-',n),'Essai' FROM nombres");
        sql.executeUpdate(
            "INSERT INTO consultation(dossier,medecin,observations,cloturee) "
                + seq
                + "10000) SELECT (SELECT MIN(id_dossier) FROM dossiers_medicaux),2,'BENCH',1 FROM"
                + " nombres");
        sql.execute("SET @premiere=LAST_INSERT_ID()");
        sql.executeUpdate(
            "INSERT INTO facture(consultation,total,statut) SELECT id,850,'VALIDEE' FROM"
                + " consultation WHERE id>=@premiere AND observations='BENCH'");
        sql.executeUpdate(
            "INSERT INTO paiement(facture,auteur,montant,reference) SELECT"
                + " id,2,300,CONCAT('BENCH-',id) FROM facture WHERE consultation>=@premiere");
        var service = new PracticeService(new JdbcCabinetRepository(c), auth);
        var day = LocalDate.now();
        for (int i = 1; i <= 3; i++) {
          long begin = System.nanoTime();
          var patients = service.page(Section.PATIENTS, "BENCH-9", 0, day, day, null);
          long middle = System.nanoTime();
          var dashboard = service.dashboard(day, day);
          long end = System.nanoTime();
          if (patients.rows().isEmpty() || dashboard.rows().isEmpty()) throw new AssertionError();
          System.out.printf(
              Locale.ROOT,
              "Essai %d : recherche %.1f ms / tableau de bord %.1f ms%n",
              i,
              (middle - begin) / 1e6,
              (end - middle) / 1e6);
        }
      } finally {
        c.rollback();
      }
    }
  }
}
