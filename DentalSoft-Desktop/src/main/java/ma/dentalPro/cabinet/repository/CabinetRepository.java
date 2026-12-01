package ma.dentalPro.cabinet.repository;

import java.sql.SQLException;
import ma.dentalPro.cabinet.dto.*;

public interface CabinetRepository {
  @FunctionalInterface
  interface Work<T> {
    T run() throws SQLException;
  }

  <T> T transaction(Work<T> work) throws SQLException;

  TablePage query(PracticeStatement statement, Object... parameters) throws SQLException;

  long insert(PracticeStatement statement, Object... parameters) throws SQLException;

  int update(PracticeStatement statement, Object... parameters) throws SQLException;

  TablePage page(
      Section s,
      String filter,
      int page,
      java.time.LocalDate from,
      java.time.LocalDate to,
      Long doctor)
      throws SQLException;

  TablePage document(Section type, String key, long id) throws SQLException;
}
