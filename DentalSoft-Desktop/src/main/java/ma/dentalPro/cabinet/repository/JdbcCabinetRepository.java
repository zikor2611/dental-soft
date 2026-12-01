package ma.dentalPro.cabinet.repository;

import java.sql.*;
import java.util.*;
import ma.dentalPro.cabinet.dto.*;

public final class JdbcCabinetRepository implements CabinetRepository {
  private final Connection connection;

  public JdbcCabinetRepository(Connection connection) {
    this.connection = connection;
  }

  public synchronized <T> T transaction(Work<T> work) throws SQLException {
    connection.setAutoCommit(false);
    try {
      T result = work.run();
      connection.commit();
      return result;
    } catch (SQLException | RuntimeException ex) {
      connection.rollback();
      throw ex;
    } finally {
      connection.setAutoCommit(true);
    }
  }

  private void bind(PreparedStatement statement, Object[] args) throws SQLException {
    for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
  }

  private TablePage query(String sql, Object... args) throws SQLException {
    try (var s = connection.prepareStatement(sql)) {
      bind(s, args);
      try (var rs = s.executeQuery()) {
        var headers = new ArrayList<String>();
        var rows = new ArrayList<List<String>>();
        for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++)
          headers.add(rs.getMetaData().getColumnLabel(i));
        while (rs.next()) {
          var row = new ArrayList<String>();
          for (int i = 1; i <= headers.size(); i++) row.add(Objects.toString(rs.getString(i), ""));
          rows.add(List.copyOf(row));
        }
        return new TablePage(List.copyOf(headers), List.copyOf(rows));
      }
    }
  }

  public long insert(PracticeStatement statement, Object... args) throws SQLException {
    try (var s = connection.prepareStatement(statement.sql, Statement.RETURN_GENERATED_KEYS)) {
      bind(s, args);
      s.executeUpdate();
      try (var keys = s.getGeneratedKeys()) {
        if (keys.next()) return keys.getLong(1);
        throw new SQLException("Identifiant absent");
      }
    }
  }

  public int update(PracticeStatement statement, Object... args) throws SQLException {
    try (var s = connection.prepareStatement(statement.sql)) {
      bind(s, args);
      return s.executeUpdate();
    }
  }

  public TablePage query(PracticeStatement statement, Object... params) throws SQLException {
    return query(statement.sql, params);
  }

  public TablePage page(
      Section s,
      String filter,
      int page,
      java.time.LocalDate from,
      java.time.LocalDate to,
      Long doctor)
      throws SQLException {
    String base = Projections.forSection(s);
    var args = new ArrayList<Object>();
    if (s == Section.AGENDA) {

      base += " WHERE r.fin>? AND r.debut<?";
      args.add(from.atStartOfDay());
      args.add(to.plusDays(1).atStartOfDay());
      if (doctor != null) {
        base += " AND r.medecin=?";
        args.add(doctor);
      }
    }
    var header = query("SELECT * FROM (" + base + ") v LIMIT 0", args.toArray()).columns();
    String names = String.join(",", header.stream().map(n -> "`" + n + "`").toList());
    args.add(filter.trim());
    args.add((long) page * 25);
    return query(
        "SELECT * FROM ("
            + base
            + ") v WHERE LOCATE(?,CONCAT_WS(' ', "
            + names
            + "))>0 ORDER BY "
            + names
            + " LIMIT 25 OFFSET ?",
        args.toArray());
  }

  public TablePage document(Section type, String key, long id) throws SQLException {
    String valid =
        switch (type) {
          case CERTIFICATS -> " AND v.Validé=1";
          case ORDONNANCES -> " AND v.Validée=1";
          case FACTURES -> " AND v.Statut='VALIDEE'";
          default -> "";
        };
    String select =
        "SELECT v.*,p.nom AS Nom,p.prenom AS Prénom,b.nom AS Cabinet,b.adresse AS Adresse";
    String joins =
        " FROM ("
            + Projections.forSection(type)
            + ") v JOIN patients p ON p.id_patient=v.Patient JOIN cabinet b ON b.id=1";
    if (type == Section.FACTURES) {
      select += ",f.cree_le AS Émission,a.libelle AS Acte,i.quantite AS Quantité,i.prix AS Prix";
      joins +=
          " JOIN facture f ON f.id=v.Numéro JOIN intervention i ON i.consultation=v.Consultation"
              + " JOIN acte a ON a.id=i.acte";
    }
    if (type == Section.ORDONNANCES
        || type == Section.CERTIFICATS
        || type == Section.ENCAISSEMENTS) {
      select += ",CONCAT(u.prenom,' ',u.nom) AS Signataire";
      joins +=
          " JOIN utilisateurs u ON u.id_utilisateur=v."
              + (type == Section.ENCAISSEMENTS ? "Auteur" : "Médecin");
    }
    return query(select + joins + " WHERE v." + key + "=?" + valid, id);
  }
}
