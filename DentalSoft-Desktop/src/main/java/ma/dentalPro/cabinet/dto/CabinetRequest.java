package ma.dentalPro.cabinet.dto;

import java.util.List;
import java.util.Objects;

/** Saisie immuable envoyée par le contrôleur Swing à la couche de service. */
public record CabinetRequest(Operation operation, List<String> fields) {
  public CabinetRequest {
    Objects.requireNonNull(operation);
    fields = List.copyOf(fields);
  }
}
