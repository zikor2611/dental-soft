package ma.dentalPro.cabinet.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Set;
import ma.dentalPro.cabinet.dto.*;

public interface CabinetService {
  java.util.Map<String, TablePage> patientHistory(long patient) throws SQLException;

  Set<String> roles() throws SQLException;

  TablePage page(
      Section section, String filter, int page, LocalDate from, LocalDate to, Long doctor)
      throws SQLException;

  String execute(CabinetRequest request) throws SQLException;

  default String execute(Operation operation, String... fields) throws SQLException {
    return execute(new CabinetRequest(operation, java.util.List.of(fields)));
  }

  TablePage dashboard(LocalDate from, LocalDate to) throws SQLException;

  DashboardOverview dashboardOverview(LocalDate from, LocalDate to) throws SQLException;

  TablePage document(Section type, long id) throws SQLException;
}
